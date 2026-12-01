package io.appfactory.ironrack.domain.engine

import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

@Serializable
data class IronRackBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val customExercises: List<Exercise> = emptyList(),
    val customRoutines: List<RoutineTemplate> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val activeMesocycle: MesocyclePlan? = null,
)

/**
 * Offline JSON + CSV export/import codec (Free tier) and AES-256-GCM encrypted backup engine (Pro tier).
 */
object WorkoutExportCodec {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun encodeJson(payload: IronRackBackupPayload): String = json.encodeToString(payload)

    fun decodeJson(raw: String): Result<IronRackBackupPayload> =
        runCatching {
            require(raw.isNotBlank()) { "Backup JSON is empty." }
            val parsed = json.decodeFromString<IronRackBackupPayload>(raw)
            require(parsed.schemaVersion >= 1) { "Unsupported schema version." }
            parsed
        }

    fun exportCsv(sessions: List<WorkoutSession>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "session_id,session_title,started_epoch_ms,exercise_id," +
                "exercise_name,set_num,weight_kg,reps,rpe,type,pr",
        )
        for (session in sessions.sortedByDescending { it.startedAtEpochMs }) {
            for (set in session.sets) {
                sb.appendLine(
                    listOf(
                        escapeCsv(session.id),
                        escapeCsv(session.title),
                        session.startedAtEpochMs.toString(),
                        escapeCsv(set.exerciseId),
                        escapeCsv(set.exerciseName),
                        set.setNumber.toString(),
                        set.weightKg.toString(),
                        set.reps.toString(),
                        set.rpe?.toString().orEmpty(),
                        set.setType.name,
                        set.isPr.toString(),
                    ).joinToString(","),
                )
            }
        }
        return sb.toString()
    }

    fun importCsv(csvText: String): Result<List<WorkoutSession>> =
        runCatching {
            val lines =
                csvText
                    .lineSequence()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .toList()
            require(lines.size >= 2) { "CSV has no data rows." }
            val grouped = linkedMapOf<String, Pair<Triple<String, String, Long>, MutableList<WorkoutSet>>>()
            for (line in lines.drop(1)) {
                val cols = parseCsvLine(line)
                require(cols.size >= 10) { "Malformed CSV row: expected at least 10 columns." }
                val sessionId = cols[0]
                val title = cols[1].ifBlank { "Imported Workout" }
                val startedMs = cols[2].toLongOrNull() ?: 0L
                val set =
                    WorkoutSet(
                        id = "${sessionId}_s${cols[5]}_${cols[3]}",
                        sessionId = sessionId,
                        exerciseId = cols[3],
                        exerciseName = cols[4],
                        setNumber = cols[5].toIntOrNull() ?: 1,
                        weightKg = cols[6].toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                        reps = cols[7].toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        rpe = cols[8].toDoubleOrNull(),
                        setType = runCatching { SetType.valueOf(cols[9]) }.getOrDefault(SetType.WORKING),
                        completed = true,
                        isPr = cols.getOrNull(10)?.toBooleanStrictOrNull() ?: false,
                        completedAtEpochMs = startedMs,
                    )
                val entry = grouped.getOrPut(sessionId) { Triple(sessionId, title, startedMs) to mutableListOf() }
                entry.second.add(set)
            }
            grouped.values.map { (meta, sets) ->
                WorkoutSession(
                    id = meta.first,
                    title = meta.second,
                    startedAtEpochMs = meta.third,
                    completedAtEpochMs = meta.third,
                    sets = sets,
                )
            }
        }

    private fun escapeCsv(raw: String): String =
        if (raw.contains(',') || raw.contains('"') || raw.contains('\n')) {
            "\"${raw.replace("\"", "\"\"")}\""
        } else {
            raw
        }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}

/**
 * Pro AES-256-GCM encrypted local backup engine using PBKDF2WithHmacSHA256.
 * Pure JDK crypto — zero native `.so` dependencies, 16 KB page-size safe.
 */
object EncryptedBackupEngine {
    private const val MAGIC_PREFIX = "IRONRACK_AES256GCM_V1:"
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128
    private const val PBKDF2_ITERATIONS = 65_536
    private const val KEY_BITS = 256

    fun encrypt(
        plaintext: String,
        passphrase: String,
    ): Result<String> =
        runCatching {
            require(passphrase.length >= 6) { "Passphrase must be at least 6 characters." }
            val random = SecureRandom()
            val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
            val iv = ByteArray(IV_BYTES).also { random.nextBytes(it) }
            val key = deriveKey(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(salt.size + iv.size + ciphertext.size)
            System.arraycopy(salt, 0, combined, 0, salt.size)
            System.arraycopy(iv, 0, combined, salt.size, iv.size)
            System.arraycopy(ciphertext, 0, combined, salt.size + iv.size, ciphertext.size)
            MAGIC_PREFIX + Base64.getEncoder().encodeToString(combined)
        }

    fun decrypt(
        encryptedBlob: String,
        passphrase: String,
    ): Result<String> =
        runCatching {
            require(encryptedBlob.startsWith(MAGIC_PREFIX)) { "Invalid IronRack encrypted backup header." }
            val raw = Base64.getDecoder().decode(encryptedBlob.removePrefix(MAGIC_PREFIX).trim())
            require(raw.size > SALT_BYTES + IV_BYTES) { "Corrupted encrypted backup payload." }
            val salt = raw.copyOfRange(0, SALT_BYTES)
            val iv = raw.copyOfRange(SALT_BYTES, SALT_BYTES + IV_BYTES)
            val ciphertext = raw.copyOfRange(SALT_BYTES + IV_BYTES, raw.size)
            val key = deriveKey(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }

    private fun deriveKey(
        passphrase: String,
        salt: ByteArray,
    ): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS)
        return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
    }
}
