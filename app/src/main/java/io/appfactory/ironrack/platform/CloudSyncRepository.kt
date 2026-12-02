package io.appfactory.ironrack.platform

import kotlinx.coroutines.flow.StateFlow

enum class CloudSyncStatus {
    IDLE,
    SYNCING,
    SYNCED,
    PREVIEW_LOCAL,
    ERROR,
    OFFLINE_ONLY,
}

data class CloudSyncState(
    val status: CloudSyncStatus = CloudSyncStatus.IDLE,
    val lastSyncedAtEpochMs: Long? = null,
    val detail: String? = null,
)

/**
 * User-scoped Cloud Sync abstraction backed by the isolated Named Firestore Database
 * (`iron-rack`) in `play` flavor and strictly offline-only in `foss` flavor.
 */
interface CloudSyncRepository {
    val syncState: StateFlow<CloudSyncState>
    val isCloudSyncSupported: Boolean

    suspend fun syncNow(
        uid: String,
        isPreviewSession: Boolean,
        backupJson: String,
        itemCount: Int,
        preferencesMap: Map<String, Any>,
    ): Result<Long>

    suspend fun fetchLatestBackup(uid: String, isPreviewSession: Boolean): Result<String?>

    suspend fun deleteUserCloudData(uid: String, isPreviewSession: Boolean): Result<Unit>

    suspend fun resetLocalSyncState()
}
