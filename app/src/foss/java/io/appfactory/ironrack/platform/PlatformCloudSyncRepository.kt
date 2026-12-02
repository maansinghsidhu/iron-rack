package io.appfactory.ironrack.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-network offline-only CloudSyncRepository implementation for FOSS builds.
 */
class PlatformCloudSyncRepository : CloudSyncRepository {
    private val _syncState =
        MutableStateFlow(
            CloudSyncState(
                status = CloudSyncStatus.OFFLINE_ONLY,
                detail = "100% offline local storage",
            ),
        )
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()
    override val isCloudSyncSupported: Boolean = false

    override suspend fun syncNow(
        uid: String,
        isPreviewSession: Boolean,
        backupJson: String,
        itemCount: Int,
        preferencesMap: Map<String, Any>,
    ): Result<Long> = Result.failure(UnsupportedOperationException("Offline FOSS edition stores data locally."))

    override suspend fun fetchLatestBackup(uid: String, isPreviewSession: Boolean): Result<String?> =
        Result.success(null)

    override suspend fun deleteUserCloudData(uid: String, isPreviewSession: Boolean): Result<Unit> =
        Result.success(Unit)

    override suspend fun resetLocalSyncState() {
        _syncState.value =
            CloudSyncState(
                status = CloudSyncStatus.OFFLINE_ONLY,
                detail = "100% offline local storage",
            )
    }
}
