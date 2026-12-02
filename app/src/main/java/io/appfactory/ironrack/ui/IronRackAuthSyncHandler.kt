package io.appfactory.ironrack.ui

import android.app.Activity
import android.content.Context
import io.appfactory.ironrack.AppContainer
import io.appfactory.ironrack.data.repository.exportJsonBackup
import io.appfactory.ironrack.data.repository.importJsonBackup
import io.appfactory.ironrack.platform.AccountState
import io.appfactory.ironrack.platform.BackupShareHelper
import io.appfactory.ironrack.platform.CloudSyncStatus
import io.appfactory.ironrack.platform.DeleteAccountOutcome
import io.appfactory.ironrack.platform.IronRackGlanceWidget
import io.appfactory.ironrack.platform.TrainingBlockPdfExporter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class IronRackAuthSyncHandler(
    private val appContext: Context,
    private val container: AppContainer,
    private val uiState: MutableStateFlow<IronRackUiState>,
    private val scope: CoroutineScope,
) {
    fun handle(action: IronRackAction): Boolean {
        val handled =
            when (action) {
                is IronRackAction.SignInAccount -> signInGoogle(action.activity)
                is IronRackAction.SignInWithEmail -> signInEmail(action.email, action.password)
                is IronRackAction.SignUpWithEmail -> signUpEmail(action.displayName, action.email, action.password)
                is IronRackAction.SendPasswordReset -> sendReset(action.email)
                IronRackAction.ClearAuthError -> uiState.update { it.copy(authError = null) }
                IronRackAction.SyncCloudNow -> syncNow()
                IronRackAction.RestoreFromCloud -> restoreFromCloud()
                IronRackAction.SignOutAccount -> signOut()
                IronRackAction.RequestDeleteAccount -> deleteAccount()
                is IronRackAction.ReauthenticateAndDeleteGoogle -> reauthGoogleAndDelete(action.activity)
                is IronRackAction.ReauthenticateAndDeletePassword -> reauthPasswordAndDelete(action.password)
                IronRackAction.DismissDeleteReauth -> uiState.update { it.copy(deleteReauthPrompt = null) }
                IronRackAction.ShareLastExport -> shareLastExport()
                IronRackAction.SharePdfReport -> sharePdfReport()
                IronRackAction.ClearExportCache -> clearExportCache()
                else -> return false
            }
        return handled.let { true }
    }

    private fun signInGoogle(activity: Activity?) {
        runAuthFlow {
            container.accountAuthRepository.signIn(activity).fold(
                onSuccess = { signedIn ->
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = null,
                            activeOverlay = IronRackOverlay.NONE,
                            statusMessage = "Signed in as ${signedIn.displayName}",
                        )
                    }
                },
                onFailure = { err ->
                    uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Google sign-in failed.")
                    }
                },
            )
        }
    }

    private fun signInEmail(email: String, password: String) {
        runAuthFlow {
            container.accountAuthRepository.signInWithEmail(email, password).fold(
                onSuccess = { signedIn ->
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = null,
                            activeOverlay = IronRackOverlay.NONE,
                            statusMessage = "Welcome back, ${signedIn.displayName}",
                        )
                    }
                },
                onFailure = { err ->
                    uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Could not sign in.")
                    }
                },
            )
        }
    }

    private fun signUpEmail(displayName: String, email: String, password: String) {
        runAuthFlow {
            container.accountAuthRepository.signUpWithEmail(displayName, email, password).fold(
                onSuccess = { signedIn ->
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = null,
                            activeOverlay = IronRackOverlay.NONE,
                            statusMessage = "Account created for ${signedIn.displayName}",
                        )
                    }
                },
                onFailure = { err ->
                    uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Could not create account.")
                    }
                },
            )
        }
    }

    private fun sendReset(email: String) {
        runAuthFlow {
            container.accountAuthRepository.sendPasswordReset(email).fold(
                onSuccess = {
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = null,
                            statusMessage = "Password reset link sent to ${email.trim()}",
                        )
                    }
                },
                onFailure = { err ->
                    uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Could not send reset email.")
                    }
                },
            )
        }
    }

    private fun syncNow() {
        val account = uiState.value.accountState as? AccountState.SignedIn ?: return
        if (uiState.value.cloudSyncState.status == CloudSyncStatus.SYNCING) return
        scope.launch(Dispatchers.IO) {
            val json = container.repository.exportJsonBackup()
            val prefs = uiState.value.preferences
            val prefsMap =
                mapOf<String, Any>(
                    "weightUnit" to prefs.weightUnit.name,
                    "oneRmFormula" to prefs.oneRmFormula.name,
                    "defaultRestSeconds" to prefs.defaultRestSeconds,
                    "themeMode" to prefs.themeMode.name,
                )
            val result =
                container.cloudSyncRepository.syncNow(
                    uid = account.uid,
                    isPreviewSession = account.isPreviewSession,
                    backupJson = json,
                    itemCount = uiState.value.sessions.size,
                    preferencesMap = prefsMap,
                )
            val msg =
                result.fold(
                    onSuccess = {
                        if (account.isPreviewSession) "Local sync preview updated." else "Cloud backup synced."
                    },
                    onFailure = { it.message ?: "Cloud sync failed." },
                )
            uiState.update { it.copy(statusMessage = msg) }
        }
    }

    private fun restoreFromCloud() {
        val account = uiState.value.accountState as? AccountState.SignedIn ?: return
        if (uiState.value.cloudSyncState.status == CloudSyncStatus.SYNCING) return
        scope.launch(Dispatchers.IO) {
            container.cloudSyncRepository.fetchLatestBackup(account.uid, account.isPreviewSession).fold(
                onSuccess = { payload ->
                    if (payload.isNullOrBlank()) {
                        uiState.update { it.copy(statusMessage = "No cloud backup found for this account yet.") }
                    } else {
                        val imported = container.repository.importJsonBackup(payload)
                        if (imported.isSuccess) IronRackGlanceWidget.refreshAll(appContext)
                        val msg =
                            imported.fold(
                                onSuccess = { "Restored $it sessions from cloud." },
                                onFailure = { "Cloud restore failed: ${it.message}" },
                            )
                        uiState.update { it.copy(statusMessage = msg) }
                    }
                },
                onFailure = { err ->
                    uiState.update { it.copy(statusMessage = err.message ?: "Cloud restore failed.") }
                },
            )
        }
    }

    private fun signOut() {
        scope.launch(Dispatchers.IO) {
            container.accountAuthRepository.signOut()
            container.cloudSyncRepository.resetLocalSyncState()
            uiState.update {
                it.copy(
                    authError = null,
                    deleteReauthPrompt = null,
                    statusMessage = "Signed out. Local workouts stay safe on device.",
                )
            }
        }
    }

    private fun deleteAccount() {
        val account = uiState.value.accountState as? AccountState.SignedIn ?: return
        runAuthFlow {
            val outcome =
                container.accountAuthRepository.deleteAccount { uid ->
                    container.cloudSyncRepository.deleteUserCloudData(uid, account.isPreviewSession)
                }
            applyDeleteOutcome(outcome)
        }
    }

    private fun reauthGoogleAndDelete(activity: Activity?) {
        runAuthFlow {
            val reauth = container.accountAuthRepository.reauthenticateWithGoogle(activity)
            if (reauth.isFailure) {
                uiState.update {
                    it.copy(
                        authBusy = false,
                        statusMessage = reauth.exceptionOrNull()?.message ?: "Re-authentication failed.",
                    )
                }
            } else {
                val account = uiState.value.accountState as? AccountState.SignedIn
                val outcome =
                    container.accountAuthRepository.deleteAccount { uid ->
                        container.cloudSyncRepository.deleteUserCloudData(uid, account?.isPreviewSession ?: true)
                    }
                applyDeleteOutcome(outcome)
            }
        }
    }

    private fun reauthPasswordAndDelete(password: String) {
        runAuthFlow {
            val reauth = container.accountAuthRepository.reauthenticateWithPassword(password)
            if (reauth.isFailure) {
                uiState.update {
                    it.copy(
                        authBusy = false,
                        statusMessage = reauth.exceptionOrNull()?.message ?: "Incorrect password.",
                    )
                }
            } else {
                val account = uiState.value.accountState as? AccountState.SignedIn
                val outcome =
                    container.accountAuthRepository.deleteAccount { uid ->
                        container.cloudSyncRepository.deleteUserCloudData(uid, account?.isPreviewSession ?: true)
                    }
                applyDeleteOutcome(outcome)
            }
        }
    }

    private suspend fun applyDeleteOutcome(outcome: DeleteAccountOutcome) {
        when (outcome) {
            DeleteAccountOutcome.Success -> {
                container.cloudSyncRepository.resetLocalSyncState()
                uiState.update {
                    it.copy(
                        authBusy = false,
                        authError = null,
                        deleteReauthPrompt = null,
                        statusMessage = "Cloud account and synced backups deleted. Returned to offline mode.",
                    )
                }
            }
            is DeleteAccountOutcome.RequiresRecentLogin -> {
                uiState.update {
                    it.copy(
                        authBusy = false,
                        deleteReauthPrompt = outcome,
                    )
                }
            }
            is DeleteAccountOutcome.Failure -> {
                uiState.update {
                    it.copy(
                        authBusy = false,
                        deleteReauthPrompt = null,
                        statusMessage = outcome.message,
                    )
                }
            }
        }
    }

    private fun shareLastExport() {
        val content = uiState.value.lastExportPreview ?: return
        val kind = uiState.value.lastExportKind ?: ExportKind.JSON
        scope.launch(Dispatchers.IO) {
            val result =
                BackupShareHelper.shareTextExport(
                    context = appContext,
                    fileName = kind.fileName,
                    mimeType = kind.mimeType,
                    content = content,
                    chooserTitle = "Share IronRack Export",
                )
            if (result.isFailure) {
                uiState.update { it.copy(statusMessage = "Unable to open share sheet.") }
            }
        }
    }

    private fun sharePdfReport() {
        scope.launch(Dispatchers.IO) {
            val s = uiState.value
            val pdfRes =
                TrainingBlockPdfExporter.exportReport(
                    appContext,
                    s.sessions,
                    s.activeMesocycle,
                    s.symmetryReport,
                    s.preferences.weightUnit,
                )
            pdfRes.fold(
                onSuccess = { file ->
                    val shareRes =
                        BackupShareHelper.shareFile(
                            appContext,
                            file,
                            "application/pdf",
                            "Share IronRack PDF Report",
                        )
                    if (shareRes.isFailure) {
                        uiState.update { it.copy(statusMessage = "PDF saved: ${file.name}") }
                    }
                },
                onFailure = { err ->
                    uiState.update { it.copy(statusMessage = "PDF export failed: ${err.message}") }
                },
            )
        }
    }

    private fun clearExportCache() {
        scope.launch(Dispatchers.IO) {
            val bytes = BackupShareHelper.clearExportCache(appContext)
            val kb = (bytes / 1024L).coerceAtLeast(0L)
            uiState.update {
                it.copy(
                    lastExportPreview = null,
                    lastExportKind = null,
                    statusMessage = "Cleared export cache ($kb KB freed).",
                )
            }
        }
    }

    private fun runAuthFlow(block: suspend () -> Unit) {
        uiState.update { it.copy(authBusy = true, authError = null) }
        scope.launch(Dispatchers.IO) { block() }
    }
}
