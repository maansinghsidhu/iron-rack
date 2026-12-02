package io.appfactory.ironrack

import android.app.Activity
import io.appfactory.ironrack.platform.AccountAuthRepository
import io.appfactory.ironrack.platform.AccountState
import io.appfactory.ironrack.platform.AuthProviderType
import io.appfactory.ironrack.platform.CloudSyncRepository
import io.appfactory.ironrack.platform.CloudSyncState
import io.appfactory.ironrack.platform.CloudSyncStatus
import io.appfactory.ironrack.platform.DeleteAccountOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakeAccountAuthRepository(
    initialState: AccountState = AccountState.SignedOut,
    private val events: MutableList<String> = mutableListOf(),
) : AccountAuthRepository {
    private val _accountState = MutableStateFlow(initialState)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()
    override val isFirebaseConfigured: Boolean = true

    var requiresRecentLogin: Boolean = false
    var reauthPasswordShouldSucceed: Boolean = true
    var signOutCalls: Int = 0

    override suspend fun signIn(activity: Activity?): Result<AccountState.SignedIn> {
        val signedIn =
            AccountState.SignedIn(
                uid = "google-u1",
                displayName = "Google Lifter",
                email = "google@ironrack.test",
                provider = "Google",
                authProviderType = AuthProviderType.GOOGLE,
            )
        _accountState.value = signedIn
        return Result.success(signedIn)
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn> {
        val signedIn =
            AccountState.SignedIn(
                uid = "email-u1",
                displayName = email.substringBefore("@"),
                email = email,
                provider = "Email & Password",
                authProviderType = AuthProviderType.EMAIL_PASSWORD,
            )
        _accountState.value = signedIn
        return Result.success(signedIn)
    }

    override suspend fun signUpWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> = signInWithEmail(email, password)

    override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)

    override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> {
        requiresRecentLogin = false
        events.add("reauth_google")
        return Result.success(Unit)
    }

    override suspend fun reauthenticateWithPassword(password: String): Result<Unit> =
        if (reauthPasswordShouldSucceed && password.isNotBlank()) {
            requiresRecentLogin = false
            events.add("reauth_password")
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Incorrect password."))
        }

    override suspend fun deleteAccount(
        onBeforeDeleteAuthUser: suspend (uid: String) -> Result<Unit>,
    ): DeleteAccountOutcome {
        val current = _accountState.value as? AccountState.SignedIn
        return when {
            current == null -> DeleteAccountOutcome.Failure("Not signed in")
            requiresRecentLogin ->
                DeleteAccountOutcome.RequiresRecentLogin(current.authProviderType, current.email)
            else -> {
                val cloudDelete = onBeforeDeleteAuthUser(current.uid)
                if (cloudDelete.isFailure) {
                    DeleteAccountOutcome.Failure(
                        cloudDelete.exceptionOrNull()?.message ?: "Cloud delete failed",
                    )
                } else {
                    events.add("delete_auth_user:${current.uid}")
                    _accountState.value = AccountState.SignedOut
                    DeleteAccountOutcome.Success
                }
            }
        }
    }

    override suspend fun signOut() {
        signOutCalls += 1
        events.add("sign_out")
        _accountState.value = AccountState.SignedOut
    }
}

internal class FakeCloudSyncRepository(
    initialState: CloudSyncState = CloudSyncState(),
    private val events: MutableList<String> = mutableListOf(),
) : CloudSyncRepository {
    private val _syncState = MutableStateFlow(initialState)
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()
    override val isCloudSyncSupported: Boolean = true

    var lastUid: String? = null
    var lastIsPreviewSession: Boolean? = null
    var lastBackupJson: String? = null
    var lastItemCount: Int? = null
    var lastPreferencesMap: Map<String, Any>? = null
    var deleteCloudDataCalls: Int = 0
    var resetCalls: Int = 0

    override suspend fun syncNow(
        uid: String,
        isPreviewSession: Boolean,
        backupJson: String,
        itemCount: Int,
        preferencesMap: Map<String, Any>,
    ): Result<Long> {
        lastUid = uid
        lastIsPreviewSession = isPreviewSession
        lastBackupJson = backupJson
        lastItemCount = itemCount
        lastPreferencesMap = preferencesMap
        val syncedAt = 1_700_000_000_000L
        _syncState.value =
            CloudSyncState(
                status = CloudSyncStatus.SYNCED,
                lastSyncedAtEpochMs = syncedAt,
                detail = "Synced to fake cloud",
            )
        return Result.success(syncedAt)
    }

    override suspend fun fetchLatestBackup(uid: String, isPreviewSession: Boolean): Result<String?> =
        Result.success(null)

    override suspend fun deleteUserCloudData(uid: String, isPreviewSession: Boolean): Result<Unit> {
        deleteCloudDataCalls += 1
        events.add("delete_cloud_data:$uid")
        return Result.success(Unit)
    }

    override suspend fun resetLocalSyncState() {
        resetCalls += 1
        _syncState.value = CloudSyncState(status = CloudSyncStatus.IDLE)
    }
}
