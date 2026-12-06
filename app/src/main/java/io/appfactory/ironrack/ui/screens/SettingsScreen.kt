package io.appfactory.ironrack.ui.screens

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.BuildConfig
import io.appfactory.ironrack.R
import io.appfactory.ironrack.data.preferences.AppThemeMode
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.platform.AccountState
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.BackupShareHelper
import io.appfactory.ironrack.platform.CloudSyncState
import io.appfactory.ironrack.platform.CloudSyncStatus
import io.appfactory.ironrack.platform.DistributionInfo
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackOverlay
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.theme.CastIronGraphite
import io.appfactory.ironrack.ui.theme.PlateEmerald
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor
import io.appfactory.ironrack.ui.theme.accentSecondaryTextColor
import java.text.DateFormat
import java.util.Date

@Composable
fun SettingsScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity
    var activeDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var feedbackNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var devExpanded by rememberSaveable { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            onAction(IronRackAction.LoadBackupFileFromUri(uri))
        }
    }

    SettingsLazyList(
        state = state,
        context = context,
        feedbackNotice = feedbackNotice,
        devExpanded = devExpanded,
        onToggleDev = { devExpanded = !devExpanded },
        onOpenDialog = { dialog ->
            if (dialog == "import") onAction(IronRackAction.ClearImportDraft)
            activeDialog = dialog
        },
        onNotice = { feedbackNotice = it },
        onAction = onAction,
        modifier = modifier,
    )

    SettingsActiveDialogs(
        activeDialog = activeDialog,
        state = state,
        activity = activity,
        onDismiss = {
            if (activeDialog == "import") onAction(IronRackAction.ClearImportDraft)
            activeDialog = null
        },
        onPickImportFile = { filePicker.launch(arrayOf("application/json", "text/plain", "*/*")) },
        onAction = onAction,
    )
}

@Composable
private fun SettingsLazyList(
    state: IronRackUiState,
    context: Context,
    feedbackNotice: String?,
    devExpanded: Boolean,
    onToggleDev: () -> Unit,
    onOpenDialog: (String) -> Unit,
    onNotice: (String?) -> Unit,
    onAction: (IronRackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium) }
        item {
            AccountAndSyncSection(
                accountState = state.accountState,
                syncState = state.cloudSyncState,
                onOpenAuth = { onAction(IronRackAction.OpenOverlay(IronRackOverlay.AUTH)) },
                onSyncNow = { onAction(IronRackAction.SyncCloudNow) },
                onRestoreCloud = { onAction(IronRackAction.RestoreFromCloud) },
                onRequestLogout = { onOpenDialog("logout") },
                onRequestDelete = { onOpenDialog("delete") },
                onQuickExport = { onAction(IronRackAction.ExportJsonBackup) },
            )
        }
        item {
            SubscriptionSummaryCard(
                isPro = state.isPro,
                onOpenPlan = { onAction(IronRackAction.OpenOverlay(IronRackOverlay.SUBSCRIPTION)) },
            )
        }
        item { TrainingPreferencesCard(state = state, onAction = onAction) }
        item { AppearanceSettingsCard(state = state, onAction = onAction) }
        item { LanguageSectionCard(onOpenLanguagePicker = { onOpenDialog("language") }) }
        item {
            DataAndPrivacyCard(
                state = state,
                onAction = onAction,
                onOpenImport = { onOpenDialog("import") },
                onClearCache = { onOpenDialog("clear_cache") },
                onOpenPrivacy = { onOpenDialog("privacy") },
                onOpenTerms = { onOpenDialog("terms") },
            )
        }
        item {
            AboutAndGrowthCard(
                context = context,
                notice = feedbackNotice,
                onNotice = onNotice,
                onOpenLicenses = { onOpenDialog("licenses") },
            )
        }
        if (BuildConfig.DEBUG || BuildConfig.FLAVOR == "foss") {
            item {
                DeveloperPreviewSection(
                    expanded = devExpanded,
                    onToggleExpanded = onToggleDev,
                )
            }
            if (devExpanded) {
                item {
                    DeveloperPreviewChipsRow(
                        isPro = state.isPro,
                        onAction = onAction,
                    )
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(24.dp).testTag("settings_bottom_spacer"))
        }
    }
}

@Composable
private fun SettingsActiveDialogs(
    activeDialog: String?,
    state: IronRackUiState,
    activity: Activity?,
    onDismiss: () -> Unit,
    onPickImportFile: () -> Unit,
    onAction: (IronRackAction) -> Unit,
) {
    when (activeDialog) {
        "logout" ->
            LogoutConfirmDialog(
                onConfirm = {
                    onDismiss()
                    onAction(IronRackAction.SignOutAccount)
                },
                onDismiss = onDismiss,
            )
        "delete" ->
            DeleteAccountTwoStepDialog(
                email = (state.accountState as? AccountState.SignedIn)?.email.orEmpty(),
                onConfirmDelete = {
                    onDismiss()
                    onAction(IronRackAction.RequestDeleteAccount)
                },
                onDismiss = onDismiss,
            )
        "clear_cache" ->
            ClearCacheConfirmDialog(
                onConfirm = {
                    onDismiss()
                    onAction(IronRackAction.ClearExportCache)
                },
                onDismiss = onDismiss,
            )
        "import" ->
            ImportBackupDialog(
                rawText = state.importDraftText,
                errorMessage = state.importReadError,
                onRawTextChange = { onAction(IronRackAction.UpdateImportDraftText(it)) },
                onImportJson = { onAction(IronRackAction.ImportJsonBackup(it)) },
                onImportEncrypted = { blob, pass -> onAction(IronRackAction.ImportEncryptedBackup(blob, pass)) },
                onPickFile = onPickImportFile,
                onDismiss = onDismiss,
            )
        "privacy" ->
            LegalDocumentDialog(
                title = stringResource(R.string.privacy_policy_title),
                sections = IronRackLegalCopy.privacyPolicySections(LocalContext.current),
                externalLinks = IronRackLegalCopy.privacyPolicyLinks(LocalContext.current),
                onDismiss = onDismiss,
            )
        "terms" ->
            LegalDocumentDialog(
                title = stringResource(R.string.terms_of_service_title),
                sections = IronRackLegalCopy.termsOfServiceSections(LocalContext.current),
                onDismiss = onDismiss,
            )
        "licenses" ->
            LegalDocumentDialog(
                title = stringResource(R.string.open_licenses_title),
                sections = IronRackLegalCopy.openSourceLicenses(LocalContext.current),
                onDismiss = onDismiss,
            )
        "language" -> LanguagePickerDialog(onDismiss = onDismiss)
    }

    state.deleteReauthPrompt?.let { prompt ->
        DeleteReauthDialog(
            prompt = prompt,
            busy = state.authBusy,
            onGoogleReauth = { onAction(IronRackAction.ReauthenticateAndDeleteGoogle(activity)) },
            onPasswordReauth = { onAction(IronRackAction.ReauthenticateAndDeletePassword(it)) },
            onDismiss = { onAction(IronRackAction.DismissDeleteReauth) },
        )
    }
}

@Composable
private fun AccountAndSyncSection(
    accountState: AccountState,
    syncState: CloudSyncState,
    onOpenAuth: () -> Unit,
    onSyncNow: () -> Unit,
    onRestoreCloud: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDelete: () -> Unit,
    onQuickExport: () -> Unit,
) {
    if (DistributionInfo.IS_FOSS) {
        SettingsCard(title = stringResource(R.string.settings_foss_header)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = PlateEmerald)
                Text(
                    text = stringResource(R.string.settings_foss_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            FilledTonalButton(
                onClick = onQuickExport,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_foss_local_backup"),
            ) {
                Text(stringResource(R.string.settings_foss_backup_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    } else {
        val context = LocalContext.current
        val deletePortalUrl = stringResource(R.string.legal_delete_account_url)
        SettingsCard(title = stringResource(R.string.settings_account_header)) {
            when (accountState) {
                AccountState.SignedOut -> {
                    Text(
                        text = stringResource(R.string.settings_account_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onOpenAuth,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_open_auth"),
                    ) {
                        val label = stringResource(R.string.settings_account_signin_btn)
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                is AccountState.SignedIn -> {
                    SignedInAccountBody(
                        account = accountState,
                        syncState = syncState,
                        onSyncNow = onSyncNow,
                        onRestoreCloud = onRestoreCloud,
                        onRequestLogout = onRequestLogout,
                        onRequestDelete = onRequestDelete,
                    )
                }
            }
            TextButton(
                onClick = { IronRackLegalCopy.openExternalUrl(context, deletePortalUrl) },
                modifier = Modifier.fillMaxWidth().testTag("btn_account_deletion_portal"),
            ) {
                val label = stringResource(R.string.legal_delete_account_link_label)
                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun SignedInAccountBody(
    account: AccountState.SignedIn,
    syncState: CloudSyncState,
    onSyncNow: () -> Unit,
    onRestoreCloud: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    SignedInProfileHeader(account = account, syncState = syncState)
    syncState.lastSyncedAtEpochMs?.let { ts ->
        val formatted = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(ts))
        Text(
            text = stringResource(R.string.settings_last_synced, formatted),
            style = TabularSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    SignedInAccountActions(
        isSyncing = syncState.status == CloudSyncStatus.SYNCING,
        onSyncNow = onSyncNow,
        onRestoreCloud = onRestoreCloud,
        onRequestLogout = onRequestLogout,
        onRequestDelete = onRequestDelete,
    )
}

@Composable
private fun SignedInProfileHeader(account: AccountState.SignedIn, syncState: CloudSyncState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = account.initials,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = account.displayName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (account.email.isNotBlank()) {
                Text(
                    text = account.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "${account.provider} · ${syncBadgeLabel(syncState)}",
                style = TabularSmallStyle,
                color = accentSecondaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val synced = syncState.status == CloudSyncStatus.SYNCED
        Icon(
            imageVector = if (synced) Icons.Default.CloudDone else Icons.Default.CloudSync,
            contentDescription = null,
            tint = if (synced) PlateEmerald else accentPrimaryTextColor(),
        )
    }
}

@Composable
private fun SignedInAccountActions(
    isSyncing: Boolean,
    onSyncNow: () -> Unit,
    onRestoreCloud: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
            onClick = onSyncNow,
            enabled = !isSyncing,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_sync_now"),
        ) { Text(stringResource(R.string.settings_sync_now), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
            onClick = onRestoreCloud,
            enabled = !isSyncing,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_restore_cloud"),
        ) { Text(stringResource(R.string.settings_restore), maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onRequestLogout,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_logout"),
        ) { Text(stringResource(R.string.settings_logout), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        TextButton(
            onClick = onRequestDelete,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_delete_account"),
        ) {
            Text(
                text = stringResource(R.string.settings_delete_account),
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun syncBadgeLabel(state: CloudSyncState): String = when (state.status) {
    CloudSyncStatus.IDLE -> stringResource(R.string.sync_status_idle)
    CloudSyncStatus.SYNCING -> stringResource(R.string.sync_status_syncing)
    CloudSyncStatus.SYNCED -> stringResource(R.string.sync_status_synced)
    CloudSyncStatus.PREVIEW_LOCAL -> stringResource(R.string.sync_status_preview)
    CloudSyncStatus.ERROR -> stringResource(R.string.sync_status_error)
    CloudSyncStatus.OFFLINE_ONLY -> stringResource(R.string.sync_status_offline)
}

@Composable
private fun SubscriptionSummaryCard(isPro: Boolean, onOpenPlan: () -> Unit) {
    SettingsCard(title = stringResource(R.string.settings_sub_header)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text =
                    if (isPro) {
                        stringResource(R.string.sub_plan_pro_title)
                    } else {
                        stringResource(R.string.settings_sub_free_title)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isPro) {
                        stringResource(R.string.settings_sub_pro_desc)
                    } else {
                        stringResource(R.string.settings_sub_free_desc)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isPro) stringResource(R.string.badge_pro) else stringResource(R.string.badge_free),
                style = MaterialTheme.typography.labelSmall,
                color = if (isPro) CastIronGraphite else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier =
                Modifier
                    .background(
                        if (isPro) PlateGold else MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Button(
            onClick = onOpenPlan,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_open_subscription"),
        ) {
            Text(
                text =
                if (isPro) {
                    stringResource(R.string.settings_sub_manage)
                } else {
                    stringResource(R.string.settings_sub_compare)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrainingPreferencesCard(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    SettingsCard(title = stringResource(R.string.settings_training_header)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WeightUnit.entries.forEach { u ->
                FilterChip(
                    selected = state.preferences.weightUnit == u,
                    onClick = { onAction(IronRackAction.SetWeightUnit(u)) },
                    label = {
                        Text(
                            stringResource(u.shortLabelRes).uppercase(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("chip_settings_unit_${u.name.lowercase()}"),
                )
            }
        }
        Text(stringResource(R.string.settings_default_rest), style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(60, 90, 120, 180).forEach { sec ->
                FilterChip(
                    selected = state.preferences.defaultRestSeconds == sec,
                    onClick = { onAction(IronRackAction.SetDefaultRestSeconds(sec)) },
                    label = {
                        Text(
                            stringResource(R.string.workout_quick_rest_sec, sec),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("chip_settings_rest_${sec}s"),
                )
            }
        }
        Text(stringResource(R.string.settings_one_rm_formula), style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OneRepMaxFormula.entries.forEach { formula ->
                FilterChip(
                    selected = state.preferences.oneRmFormula == formula,
                    onClick = { onAction(IronRackAction.SetOneRmFormula(formula)) },
                    label = {
                        Text(
                            stringResource(formula.displayNameRes),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("chip_settings_formula_${formula.name.lowercase()}"),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.settings_haptics),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = state.preferences.hapticsEnabled,
                onCheckedChange = { onAction(IronRackAction.SetHapticsEnabled(it)) },
                modifier = Modifier.testTag("switch_haptics"),
            )
        }
    }
}

@Composable
private fun AppearanceSettingsCard(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    SettingsCard(title = stringResource(R.string.settings_appearance_header)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AppThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.preferences.themeMode == mode,
                    onClick = { onAction(IronRackAction.SetThemeMode(mode)) },
                    label = {
                        Text(stringResource(mode.labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    modifier = Modifier.weight(1f).testTag("chip_theme_${mode.name.lowercase()}"),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.settings_dynamic_color),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = state.preferences.dynamicColor,
                onCheckedChange = { onAction(IronRackAction.SetDynamicColor(it)) },
                modifier = Modifier.testTag("switch_dynamic_color"),
            )
        }
    }
}

@Composable
private fun DataAndPrivacyCard(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
    onOpenImport: () -> Unit,
    onClearCache: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    var backupPassphrase by rememberSaveable { mutableStateOf("") }

    SettingsCard(title = stringResource(R.string.settings_data_header)) {
        DataExportActionButtons(onAction = onAction, onOpenImport = onOpenImport, onClearCache = onClearCache)
        if (state.isPro) {
            EncryptedBackupSection(
                passphrase = backupPassphrase,
                onPassphraseChange = { backupPassphrase = it },
                onEncrypt = { onAction(IronRackAction.ExportEncryptedBackup(backupPassphrase)) },
            )
        }
        ExportPreviewSection(
            previewText = state.lastExportPreview,
            onShare = { onAction(IronRackAction.ShareLastExport) },
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onOpenPrivacy, modifier = Modifier.weight(1f).testTag("btn_privacy_policy")) {
                Text(stringResource(R.string.privacy_policy_title), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            TextButton(onClick = onOpenTerms, modifier = Modifier.weight(1f).testTag("btn_terms_of_service")) {
                Text(
                    stringResource(R.string.terms_of_service_title),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DataExportActionButtons(
    onAction: (IronRackAction) -> Unit,
    onOpenImport: () -> Unit,
    onClearCache: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
            onClick = { onAction(IronRackAction.ExportJsonBackup) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_export_json"),
        ) { Text(stringResource(R.string.settings_export_json), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
            onClick = { onAction(IronRackAction.ExportCsvHistory) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_export_csv"),
        ) { Text(stringResource(R.string.settings_export_csv), maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onOpenImport,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_import_backup"),
        ) { Text(stringResource(R.string.settings_import_backup), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
            onClick = onClearCache,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_clear_cache"),
        ) { Text(stringResource(R.string.settings_clear_cache), maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
}

@Composable
private fun EncryptedBackupSection(passphrase: String, onPassphraseChange: (String) -> Unit, onEncrypt: () -> Unit) {
    Text(
        text = stringResource(R.string.settings_encrypted_header),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.tertiary,
    )
    OutlinedTextField(
        value = passphrase,
        onValueChange = onPassphraseChange,
        label = { Text(stringResource(R.string.settings_passphrase_label)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_backup_passphrase"),
    )
    Button(
        enabled = passphrase.length >= 6,
        onClick = onEncrypt,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_export_encrypted"),
    ) { Text(stringResource(R.string.settings_encrypt_btn), maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
private fun ExportPreviewSection(previewText: String?, onShare: () -> Unit) {
    if (!previewText.isNullOrBlank()) {
        val preview = previewText.take(160) + if (previewText.length > 160) "..." else ""
        Text(
            text = preview,
            style = TabularSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("export_preview_text"),
        )
        OutlinedButton(
            onClick = onShare,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_share_last_export"),
        ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.settings_share_export_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AboutAndGrowthCard(
    context: Context,
    notice: String?,
    onNotice: (String?) -> Unit,
    onOpenLicenses: () -> Unit,
) {
    SettingsCard(title = stringResource(R.string.settings_about_header)) {
        Text(
            text = stringResource(R.string.settings_version_line, BuildConfig.VERSION_NAME, DistributionInfo.CHANNEL),
            style = TabularSmallStyle,
            color = accentPrimaryTextColor(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val res = BackupShareHelper.openExternalUrl(
                        context,
                        "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}",
                    )
                    if (res.isFailure) onNotice(context.getString(R.string.settings_no_store_client))
                },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_rate_app"),
            ) { Text(stringResource(R.string.settings_rate_app), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            OutlinedButton(
                onClick = {
                    if (BackupShareHelper.shareApp(context).isFailure) {
                        onNotice(context.getString(R.string.settings_no_share_sheet))
                    }
                },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_share_app"),
            ) { Text(stringResource(R.string.settings_share_app), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                onClick = {
                    if (BackupShareHelper.sendFeedbackEmail(context).isFailure) {
                        onNotice(context.getString(R.string.settings_no_email_app))
                    }
                },
                modifier = Modifier.weight(1f).testTag("btn_send_feedback"),
            ) { Text(stringResource(R.string.settings_send_feedback), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            TextButton(
                onClick = onOpenLicenses,
                modifier = Modifier.weight(1f).testTag("btn_open_licenses"),
            ) { Text(stringResource(R.string.settings_open_licenses), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        if (!notice.isNullOrBlank()) {
            Text(
                text = notice,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DeveloperPreviewSection(expanded: Boolean, onToggleExpanded: () -> Unit) {
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .heightIn(min = 48.dp)
            .clickable(onClick = onToggleExpanded)
            .testTag("developer_preview_toggle"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.settings_dev_preview),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription =
            if (expanded) {
                stringResource(R.string.action_collapse)
            } else {
                stringResource(R.string.action_expand)
            },
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DeveloperPreviewChipsRow(isPro: Boolean, onAction: (IronRackAction) -> Unit) {
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!isPro) {
            FilledTonalButton(
                onClick = { onAction(IronRackAction.SetTier(AppTier.FREE)) },
                modifier = Modifier.weight(1f).height(48.dp).semantics { selected = true }.testTag("tier_switch_free"),
            ) { Text(stringResource(R.string.settings_sub_free_title), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            OutlinedButton(
                onClick = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                modifier = Modifier.weight(1f).height(48.dp).semantics { selected = false }.testTag("tier_switch_pro"),
            ) { Text(stringResource(R.string.settings_tier_pro), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        } else {
            OutlinedButton(
                onClick = { onAction(IronRackAction.SetTier(AppTier.FREE)) },
                modifier = Modifier.weight(1f).height(48.dp).semantics { selected = false }.testTag("tier_switch_free"),
            ) { Text(stringResource(R.string.settings_sub_free_title), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            FilledTonalButton(
                onClick = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                modifier = Modifier.weight(1f).height(48.dp).semantics { selected = true }.testTag("tier_switch_pro"),
            ) { Text(stringResource(R.string.settings_tier_pro), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        content()
    }
}
