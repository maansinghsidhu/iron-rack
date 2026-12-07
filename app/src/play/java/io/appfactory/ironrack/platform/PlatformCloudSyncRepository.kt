package io.appfactory.ironrack.platform

import android.content.Context
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import io.appfactory.ironrack.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Play-flavor Cloud Sync repository strictly targeting the isolated Named Firestore Database
 * (`BuildConfig.FIRESTORE_DATABASE_ID` = `"iron-rack"`), never `(default)`.
 * Matches the field allowlists and size bounds enforced in `firestore.rules`.
 */
class PlatformCloudSyncRepository(private val context: Context) : CloudSyncRepository {
    private val isRobolectric: Boolean = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    private val allowLocalPreviewFallback: Boolean = BuildConfig.DEBUG || isRobolectric

    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    override val isCloudSyncSupported: Boolean = true

    private fun isFirestoreReady(): Boolean =
        !isRobolectric && runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun firestoreDb(): FirebaseFirestore =
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)

    override suspend fun syncNow(
        uid: String,
        isPreviewSession: Boolean,
        backupJson: String,
        itemCount: Int,
        preferencesMap: Map<String, Any>,
    ): Result<Long> {
        val nowMs = System.currentTimeMillis()
        val byteSize = backupJson.toByteArray(Charsets.UTF_8).size
        return if (byteSize > MAX_BACKUP_BYTES) {
            val msg = "Backup exceeds 512 KB cloud limit ($byteSize bytes). Use local encrypted export."
            _syncState.value = CloudSyncState(CloudSyncStatus.ERROR, _syncState.value.lastSyncedAtEpochMs, msg)
            Result.failure(IllegalArgumentException(msg))
        } else if ((isPreviewSession || !isFirestoreReady()) && allowLocalPreviewFallback) {
            _syncState.value = CloudSyncState(
                status = CloudSyncStatus.PREVIEW_LOCAL,
                lastSyncedAtEpochMs = nowMs,
                detail = "Local preview snapshot ready",
            )
            Result.success(nowMs)
        } else if (isPreviewSession || !isFirestoreReady()) {
            val msg = "Cloud sync is unavailable right now. Your local workouts remain safe offline."
            _syncState.value = CloudSyncState(CloudSyncStatus.ERROR, _syncState.value.lastSyncedAtEpochMs, msg)
            Result.failure(IllegalStateException(msg))
        } else {
            _syncState.value = _syncState.value.copy(
                status = CloudSyncStatus.SYNCING,
                detail = "Syncing to IronRack Cloud...",
            )
            runCatching {
                val db = firestoreDb()
                val backupPayload = mapOf(
                    "updatedAtMs" to nowMs,
                    "payloadJson" to backupJson,
                    "itemCount" to itemCount.coerceIn(0, MAX_ITEM_COUNT),
                )
                val prefsPayload = preferencesMap.entries
                    .take(MAX_PREF_KEYS - 1)
                    .associate { it.key to it.value } + ("updatedAtMs" to nowMs)

                db.collection("users").document(uid).collection("backups").document(DOC_LATEST)
                    .set(backupPayload).await()
                db.collection("users").document(uid).collection("preferences").document(DOC_APP_PREFS)
                    .set(prefsPayload).await()
                nowMs
            }.fold(
                onSuccess = { syncedAt ->
                    _syncState.value = CloudSyncState(
                        status = CloudSyncStatus.SYNCED,
                        lastSyncedAtEpochMs = syncedAt,
                        detail = "Backed up to ${BuildConfig.FIRESTORE_DATABASE_ID}",
                    )
                    Result.success(syncedAt)
                },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    val msg = "Cloud sync paused: check network connection and try again."
                    _syncState.value = CloudSyncState(CloudSyncStatus.ERROR, _syncState.value.lastSyncedAtEpochMs, msg)
                    Result.failure(IllegalStateException(msg, err))
                },
            )
        }
    }

    override suspend fun fetchLatestBackup(uid: String, isPreviewSession: Boolean): Result<String?> =
        if ((isPreviewSession || !isFirestoreReady()) && allowLocalPreviewFallback) {
            Result.success(null)
        } else if (isPreviewSession || !isFirestoreReady()) {
            Result.failure(
                IllegalStateException("Cloud sync is unavailable right now. Your local workouts remain safe offline."),
            )
        } else {
            runCatching {
                val snapshot = firestoreDb()
                    .collection("users")
                    .document(uid)
                    .collection("backups")
                    .document(DOC_LATEST)
                    .get()
                    .await()
                snapshot.getString("payloadJson")
            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    Result.failure(IllegalStateException("Could not fetch cloud backup. Check connection.", err))
                },
            )
        }

    override suspend fun deleteUserCloudData(uid: String, isPreviewSession: Boolean): Result<Unit> =
        if ((isPreviewSession || !isFirestoreReady()) && allowLocalPreviewFallback) {
            resetLocalSyncState()
            Result.success(Unit)
        } else if (isPreviewSession || !isFirestoreReady()) {
            Result.failure(IllegalStateException("Cloud cleanup is unavailable right now. Please try again."))
        } else {
            runCatching {
                val db = firestoreDb()
                val userDoc = db.collection("users").document(uid)
                val backupDocs = userDoc.collection("backups").get().await()
                for (doc in backupDocs.documents) {
                    doc.reference.delete().await()
                }
                val prefDocs = userDoc.collection("preferences").get().await()
                for (doc in prefDocs.documents) {
                    doc.reference.delete().await()
                }
                Unit
            }.fold(
                onSuccess = {
                    resetLocalSyncState()
                    Result.success(Unit)
                },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    Result.failure(IllegalStateException("Could not remove cloud backups. Please try again.", err))
                },
            )
        }

    override suspend fun resetLocalSyncState() {
        _syncState.value = CloudSyncState(status = CloudSyncStatus.IDLE, lastSyncedAtEpochMs = null, detail = null)
    }

    companion object {
        private const val DOC_LATEST = "latest"
        private const val DOC_APP_PREFS = "app"
        private const val MAX_BACKUP_BYTES = 524_288
        private const val MAX_ITEM_COUNT = 100_000
        private const val MAX_PREF_KEYS = 32
    }
}
