package io.appfactory.ironrack.domain.engine

import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.domain.model.parseLocaleDecimal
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

private const val CURRENT_SCHEMA_VERSION = 1
private const val MAX_ID_LENGTH = 128
private const val MAX_NAME_LENGTH = 200
private const val MAX_TEXT_LENGTH = 2000
private const val MAX_COLLECTION_SIZE = 5000
private const val MAX_SETS_PER_SESSION = 500
private const val MAX_WEIGHT_KG = 2000.0
private const val MAX_REPS = 500
private const val MAX_RPE = 10.0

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

    fun decodeJson(raw: String): Result<IronRackBackupPayload> = runCatching {
        require(raw.isNotBlank()) { "Backup JSON is empty." }
        val parsed = json.decodeFromString<IronRackBackupPayload>(raw)
        validateBackupPayload(parsed)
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

    fun importCsv(csvText: String): Result<List<WorkoutSession>> = runCatching {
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
                    weightKg = parseLocaleDecimal(cols[6])?.coerceIn(0.0, MAX_WEIGHT_KG) ?: 0.0,
                    reps = cols[7].toIntOrNull()?.coerceIn(0, MAX_REPS) ?: 0,
                    rpe = parseLocaleDecimal(cols[8])?.coerceIn(0.0, MAX_RPE),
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

    private fun escapeCsv(raw: String): String = if (raw.contains(',') || raw.contains('"') || raw.contains('\n')) {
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
    const val MAGIC_PREFIX = "IRONRACK_AES256GCM_V1:"
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128
    private const val PBKDF2_ITERATIONS = 65_536
    private const val KEY_BITS = 256

    fun encrypt(plaintext: String, passphrase: String): Result<String> = runCatching {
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

    fun decrypt(encryptedBlob: String, passphrase: String): Result<String> = runCatching {
        val normalized = encryptedBlob.trim()
        require(normalized.startsWith(MAGIC_PREFIX)) { "Invalid IronRack encrypted backup header." }
        val raw = Base64.getDecoder().decode(normalized.removePrefix(MAGIC_PREFIX).trim())
        require(raw.size > SALT_BYTES + IV_BYTES) { "Corrupted encrypted backup payload." }
        val salt = raw.copyOfRange(0, SALT_BYTES)
        val iv = raw.copyOfRange(SALT_BYTES, SALT_BYTES + IV_BYTES)
        val ciphertext = raw.copyOfRange(SALT_BYTES + IV_BYTES, raw.size)
        val key = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    private fun deriveKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS)
        return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
    }
}

private fun validateBackupPayload(payload: IronRackBackupPayload) {
    require(payload.schemaVersion in 1..CURRENT_SCHEMA_VERSION) {
        "Unsupported schema version: ${payload.schemaVersion}"
    }
    require(payload.exportedAtEpochMs >= 0L) { "Invalid export timestamp." }
    require(payload.customExercises.size <= MAX_COLLECTION_SIZE) { "Too many custom exercises." }
    require(payload.customRoutines.size <= MAX_COLLECTION_SIZE) { "Too many custom routines." }
    require(payload.sessions.size <= MAX_COLLECTION_SIZE) { "Too many workout sessions." }
    payload.customExercises.forEach(::validateExercise)
    payload.customRoutines.forEach(::validateRoutine)
    payload.sessions.forEach(::validateSession)
    payload.activeMesocycle?.let(::validateMesocycle)
}

private fun validateExercise(ex: Exercise) {
    require(ex.id.isNotBlank() && ex.id.length <= MAX_ID_LENGTH) { "Invalid exercise ID." }
    require(ex.name.isNotBlank() && ex.name.length <= MAX_NAME_LENGTH) { "Invalid exercise name." }
    require(ex.cues.length <= MAX_TEXT_LENGTH) { "Exercise cues exceed max length." }
}

private fun validateRoutine(routine: RoutineTemplate) {
    require(routine.id.isNotBlank() && routine.id.length <= MAX_ID_LENGTH) { "Invalid routine ID." }
    require(routine.name.isNotBlank() && routine.name.length <= MAX_NAME_LENGTH) { "Invalid routine name." }
    require(routine.programGroup.length <= MAX_NAME_LENGTH) { "Routine group exceeds max length." }
    require(routine.description.length <= MAX_TEXT_LENGTH) { "Routine description exceeds max length." }
    require(routine.exerciseIds.size <= MAX_SETS_PER_SESSION) { "Too many exercises in routine." }
    require(routine.exerciseIds.all { it.isNotBlank() && it.length <= MAX_ID_LENGTH }) {
        "Invalid exercise ID in routine."
    }
    require(routine.defaultSets in 1..20) { "Routine default sets out of bounds." }
    require(routine.defaultReps in 1..MAX_REPS) { "Routine default reps out of bounds." }
    require(routine.restSeconds in 0..3600) { "Routine rest seconds out of bounds." }
}

private fun validateSession(session: WorkoutSession) {
    require(session.id.isNotBlank() && session.id.length <= MAX_ID_LENGTH) { "Invalid session ID." }
    require(session.title.isNotBlank() && session.title.length <= MAX_NAME_LENGTH) { "Invalid session title." }
    require(session.routineId == null || session.routineId.length <= MAX_ID_LENGTH) {
        "Invalid session routine ID."
    }
    require(session.startedAtEpochMs >= 0L) { "Invalid session start timestamp." }
    require(session.completedAtEpochMs == null || session.completedAtEpochMs >= 0L) {
        "Invalid session completion timestamp."
    }
    require(session.notes.length <= MAX_TEXT_LENGTH) { "Session notes exceed max length." }
    require(session.sets.size <= MAX_SETS_PER_SESSION) { "Too many sets in session." }
    session.sets.forEach { set -> validateSet(set, session.id) }
}

private fun validateSet(set: WorkoutSet, expectedSessionId: String) {
    require(set.id.isNotBlank() && set.id.length <= MAX_ID_LENGTH) { "Invalid set ID." }
    require(set.sessionId == expectedSessionId) { "Set sessionId does not match parent session." }
    require(set.exerciseId.isNotBlank() && set.exerciseId.length <= MAX_ID_LENGTH) { "Invalid set exerciseId." }
    require(set.exerciseName.length <= MAX_NAME_LENGTH) { "Set exercise name exceeds max length." }
    require(set.setNumber in 1..MAX_SETS_PER_SESSION) { "Set number out of bounds." }
    require(set.weightKg.isFinite() && set.weightKg in 0.0..MAX_WEIGHT_KG) { "Set weight out of bounds." }
    require(set.reps in 0..MAX_REPS) { "Set reps out of bounds." }
    require(set.rpe == null || (set.rpe.isFinite() && set.rpe in 0.0..MAX_RPE)) { "Set RPE out of bounds." }
    require(set.supersetGroup == null || set.supersetGroup.length <= 32) { "Superset group exceeds max length." }
    require(set.completedAtEpochMs >= 0L) { "Invalid set completion timestamp." }
}

private fun validateMesocycle(plan: MesocyclePlan) {
    require(plan.id.isNotBlank() && plan.id.length <= MAX_ID_LENGTH) { "Invalid mesocycle ID." }
    require(plan.name.isNotBlank() && plan.name.length <= MAX_NAME_LENGTH) { "Invalid mesocycle name." }
    require(plan.focusGoal.length <= MAX_TEXT_LENGTH) { "Mesocycle goal exceeds max length." }
    require(plan.weeksCount in 1..52) { "Mesocycle weeks out of bounds." }
    require(plan.currentWeek in 1..plan.weeksCount) { "Mesocycle current week out of bounds." }
    require(plan.progressionIncrementKg.isFinite() && plan.progressionIncrementKg in 0.0..100.0) {
        "Mesocycle progression increment out of bounds."
    }
    require(plan.targetRpeStart.isFinite() && plan.targetRpeStart in 0.0..MAX_RPE) {
        "Mesocycle start RPE out of bounds."
    }
    require(plan.targetRpeEnd.isFinite() && plan.targetRpeEnd in 0.0..MAX_RPE) {
        "Mesocycle end RPE out of bounds."
    }
    require(plan.startedAtEpochMs >= 0L) { "Invalid mesocycle start timestamp." }
}
