package io.appfactory.ironrack.ui

import android.content.Context
import io.appfactory.ironrack.AppContainer
import io.appfactory.ironrack.R
import io.appfactory.ironrack.data.repository.exportJsonBackup
import io.appfactory.ironrack.data.repository.importJsonBackup
import io.appfactory.ironrack.platform.AccountState
import io.appfactory.ironrack.platform.AppLocaleManager
import io.appfactory.ironrack.platform.BackupShareHelper
import io.appfactory.ironrack.platform.CloudSyncStatus
import io.appfactory.ironrack.platform.DeleteAccountOutcome
import io.appfactory.ironrack.platform.IronRackGlanceWidget
import io.appfactory.ironrack.platform.TrainingBlockPdfExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private fun launchSafeIo(
    scope: CoroutineScope,
    uiState: MutableStateFlow<IronRackUiState>,
    block: suspend () -> Unit,
) {
    val handler =
        CoroutineExceptionHandler { _, throwable ->
            if (throwable is CancellationException) throw throwable
            uiState.update {
                it.copy(
                    authBusy = false,
                    statusMessage = throwable.message?.takeIf { m -> m.isNotBlank() } ?: "Operation failed.",
                )
            }
        }
    scope.launch(Dispatchers.IO + handler) {
        runCatching { block() }.onFailure { throwable ->
            if (throwable is CancellationException) throw throwable
            uiState.update {
                it.copy(
                    authBusy = false,
                    statusMessage = throwable.message?.takeIf { m -> m.isNotBlank() } ?: "Operation failed.",
                )
            }
        }
    }
}

internal class IronRackAuthSyncHandler(
    private val appContext: Context,
    private val container: AppContainer,
    private val uiState: MutableStateFlow<IronRackUiState>,
    private val scope: CoroutineScope,
) {
    private val locContext: Context
        get() = AppLocaleManager.wrapContext(appContext)

    fun handle(action: IronRackAction): Boolean = handleAuthAction(action) ||
        handleSyncAction(action) ||
        handleShareCacheAction(appContext, uiState, scope, action)

    private fun handleAuthAction(action: IronRackAction): Boolean {
        val handled = when (action) {
            is IronRackAction.SignInAccount ->
                signInWith { container.accountAuthRepository.signIn(action.activity) }
            is IronRackAction.SignInWithEmail ->
                signInWith { container.accountAuthRepository.signInWithEmail(action.email, action.password) }
            is IronRackAction.SignUpWithEmail ->
                signInWith {
                    container.accountAuthRepository.signUpWithEmail(
                        action.displayName,
                        action.email,
                        action.password,
                    )
                }
            is IronRackAction.SendPasswordReset -> sendReset(action.email)
            IronRackAction.ClearAuthError -> uiState.update { it.copy(authError = null) }
            else -> return false
        }
        return handled.let { true }
    }

    private fun handleSyncAction(action: IronRackAction): Boolean {
        val handled = when (action) {
            IronRackAction.SyncCloudNow -> syncNow(container, uiState, scope)
            IronRackAction.RestoreFromCloud -> restoreFromCloud(appContext, container, uiState, scope)
            IronRackAction.SignOutAccount -> signOut()
            IronRackAction.RequestDeleteAccount -> deleteWith { uid, isPreview ->
                container.accountAuthRepository.deleteAccount {
                    container.cloudSyncRepository.deleteUserCloudData(uid, isPreview)
                }
            }
            is IronRackAction.ReauthenticateAndDeleteGoogle -> reauthAndDelete {
                container.accountAuthRepository.reauthenticateWithGoogle(action.activity)
            }
            is IronRackAction.ReauthenticateAndDeletePassword -> reauthAndDelete {
                container.accountAuthRepository.reauthenticateWithPassword(action.password)
            }
            IronRackAction.DismissDeleteReauth -> uiState.update { it.copy(deleteReauthPrompt = null) }
            else -> return false
        }
        return handled.let { true }
    }

    private fun signInWith(call: suspend () -> Result<AccountState.SignedIn>) {
        uiState.update { it.copy(authBusy = true, authError = null) }
        launchSafeIo(scope, uiState) {
            call().fold(
                onSuccess = { signedIn ->
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = null,
                            activeOverlay = IronRackOverlay.NONE,
                            statusMessage = locContext.getString(R.string.status_signed_in_as, signedIn.displayName),
                        )
                    }
                },
                onFailure = { err ->
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = err.message ?: locContext.getString(R.string.status_auth_failed),
                        )
                    }
                },
            )
        }
    }

    private fun sendReset(email: String) {
        uiState.update { it.copy(authBusy = true, authError = null) }
        launchSafeIo(scope, uiState) {
            container.accountAuthRepository.sendPasswordReset(email).fold(
                onSuccess = {
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = null,
                            statusMessage = locContext.getString(R.string.status_reset_sent, email.trim()),
                        )
                    }
                },
                onFailure = { err ->
                    uiState.update {
                        it.copy(
                            authBusy = false,
                            authError = err.message ?: locContext.getString(R.string.status_reset_failed),
                        )
                    }
                },
            )
        }
    }

    private fun signOut() {
        launchSafeIo(scope, uiState) {
            container.accountAuthRepository.signOut()
            container.cloudSyncRepository.resetLocalSyncState()
            uiState.update {
                it.copy(
                    authError = null,
                    deleteReauthPrompt = null,
                    statusMessage = locContext.getString(R.string.status_signed_out),
                )
            }
        }
    }

    private fun deleteWith(call: suspend (String, Boolean) -> DeleteAccountOutcome) {
        val account = uiState.value.accountState as? AccountState.SignedIn ?: return
        uiState.update { it.copy(authBusy = true, authError = null) }
        launchSafeIo(scope, uiState) {
            val outcome = call(account.uid, account.isPreviewSession)
            applyDeleteOutcome(locContext, container, uiState, outcome)
        }
    }

    private fun reauthAndDelete(reauthCall: suspend () -> Result<Unit>) {
        uiState.update { it.copy(authBusy = true, authError = null) }
        launchSafeIo(scope, uiState) {
            val reauth = reauthCall()
            if (reauth.isFailure) {
                uiState.update {
                    it.copy(
                        authBusy = false,
                        statusMessage =
                        reauth.exceptionOrNull()?.message ?: locContext.getString(R.string.status_reauth_failed),
                    )
                }
            } else {
                val account = uiState.value.accountState as? AccountState.SignedIn
                val isPreview = account?.isPreviewSession ?: true
                val outcome = container.accountAuthRepository.deleteAccount { uid ->
                    container.cloudSyncRepository.deleteUserCloudData(uid, isPreview)
                }
                applyDeleteOutcome(locContext, container, uiState, outcome)
            }
        }
    }
}

private fun syncNow(container: AppContainer, uiState: MutableStateFlow<IronRackUiState>, scope: CoroutineScope) {
    val account = uiState.value.accountState as? AccountState.SignedIn ?: return
    if (uiState.value.cloudSyncState.status == CloudSyncStatus.SYNCING) return
    val loc = AppLocaleManager.wrapContext(container.appContextForWidget())
    scope.launch(Dispatchers.IO) {
        val json = container.repository.exportJsonBackup()
        val prefs = uiState.value.preferences
        val prefsMap = mapOf<String, Any>(
            "weightUnit" to prefs.weightUnit.name,
            "oneRmFormula" to prefs.oneRmFormula.name,
            "defaultRestSeconds" to prefs.defaultRestSeconds,
            "themeMode" to prefs.themeMode.name,
        )
        val result = container.cloudSyncRepository.syncNow(
            uid = account.uid,
            isPreviewSession = account.isPreviewSession,
            backupJson = json,
            itemCount = uiState.value.sessions.size,
            preferencesMap = prefsMap,
        )
        val msg = result.fold(
            onSuccess = {
                if (account.isPreviewSession) {
                    loc.getString(R.string.status_preview_sync_updated)
                } else {
                    loc.getString(R.string.status_cloud_synced)
                }
            },
            onFailure = { it.message ?: loc.getString(R.string.status_cloud_sync_failed) },
        )
        uiState.update { it.copy(statusMessage = msg) }
    }
}

private fun restoreFromCloud(
    appContext: Context,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    scope: CoroutineScope,
) {
    val account = uiState.value.accountState as? AccountState.SignedIn ?: return
    if (uiState.value.cloudSyncState.status == CloudSyncStatus.SYNCING) return
    val loc = AppLocaleManager.wrapContext(appContext)
    scope.launch(Dispatchers.IO) {
        container.cloudSyncRepository.fetchLatestBackup(account.uid, account.isPreviewSession).fold(
            onSuccess = { payload ->
                if (payload.isNullOrBlank()) {
                    uiState.update { it.copy(statusMessage = loc.getString(R.string.status_no_cloud_backup)) }
                } else {
                    val imported = container.repository.importJsonBackup(payload)
                    if (imported.isSuccess) IronRackGlanceWidget.refreshAll(appContext)
                    val msg = imported.fold(
                        onSuccess = { loc.getString(R.string.status_cloud_restored, it) },
                        onFailure = {
                            loc.getString(R.string.status_cloud_restore_failed, it.message.orEmpty())
                        },
                    )
                    uiState.update { it.copy(statusMessage = msg) }
                }
            },
            onFailure = { err ->
                uiState.update {
                    it.copy(statusMessage = err.message ?: loc.getString(R.string.status_cloud_restore_error))
                }
            },
        )
    }
}

private suspend fun applyDeleteOutcome(
    locContext: Context,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    outcome: DeleteAccountOutcome,
) {
    when (outcome) {
        DeleteAccountOutcome.Success -> {
            container.cloudSyncRepository.resetLocalSyncState()
            uiState.update {
                it.copy(
                    authBusy = false,
                    authError = null,
                    deleteReauthPrompt = null,
                    statusMessage = locContext.getString(R.string.status_cloud_deleted),
                )
            }
        }
        is DeleteAccountOutcome.RequiresRecentLogin -> {
            uiState.update { it.copy(authBusy = false, deleteReauthPrompt = outcome) }
        }
        is DeleteAccountOutcome.Failure -> {
            uiState.update {
                it.copy(authBusy = false, deleteReauthPrompt = null, statusMessage = outcome.message)
            }
        }
    }
}

private fun handleShareCacheAction(
    appContext: Context,
    uiState: MutableStateFlow<IronRackUiState>,
    scope: CoroutineScope,
    action: IronRackAction,
): Boolean {
    val handled = when (action) {
        IronRackAction.ShareLastExport -> shareLastExport(appContext, uiState, scope)
        IronRackAction.SharePdfReport -> sharePdfReport(appContext, uiState, scope)
        IronRackAction.ClearExportCache -> clearExportCache(appContext, uiState, scope)
        else -> return false
    }
    return handled.let { true }
}

private fun shareLastExport(appContext: Context, uiState: MutableStateFlow<IronRackUiState>, scope: CoroutineScope) {
    val content = uiState.value.lastExportPreview ?: return
    val kind = uiState.value.lastExportKind ?: ExportKind.JSON
    val loc = AppLocaleManager.wrapContext(appContext)
    scope.launch(Dispatchers.IO) {
        val result = BackupShareHelper.shareTextExport(
            context = appContext,
            fileName = kind.fileName,
            mimeType = kind.mimeType,
            content = content,
            chooserTitle = loc.getString(R.string.share_export_chooser),
        )
        if (result.isFailure) {
            uiState.update { it.copy(statusMessage = loc.getString(R.string.status_share_sheet_failed)) }
        }
    }
}

private fun sharePdfReport(appContext: Context, uiState: MutableStateFlow<IronRackUiState>, scope: CoroutineScope) {
    val loc = AppLocaleManager.wrapContext(appContext)
    scope.launch(Dispatchers.IO) {
        val s = uiState.value
        val pdfRes = TrainingBlockPdfExporter.exportReport(
            loc,
            s.sessions,
            s.activeMesocycle,
            s.symmetryReport,
            s.preferences.weightUnit,
        )
        pdfRes.fold(
            onSuccess = { file ->
                val shareRes = BackupShareHelper.shareFile(
                    appContext,
                    file,
                    "application/pdf",
                    loc.getString(R.string.share_pdf_chooser),
                )
                if (shareRes.isFailure) {
                    uiState.update { it.copy(statusMessage = loc.getString(R.string.status_pdf_saved, file.name)) }
                }
            },
            onFailure = { err ->
                uiState.update {
                    it.copy(statusMessage = loc.getString(R.string.status_pdf_failed, err.message.orEmpty()))
                }
            },
        )
    }
}

private fun clearExportCache(appContext: Context, uiState: MutableStateFlow<IronRackUiState>, scope: CoroutineScope) {
    val loc = AppLocaleManager.wrapContext(appContext)
    scope.launch(Dispatchers.IO) {
        val bytes = BackupShareHelper.clearExportCache(appContext)
        val kb = (bytes / 1024L).coerceAtLeast(0L)
        uiState.update {
            it.copy(
                lastExportPreview = null,
                lastExportKind = null,
                statusMessage = loc.getString(R.string.status_cache_cleared, kb),
            )
        }
    }
}
