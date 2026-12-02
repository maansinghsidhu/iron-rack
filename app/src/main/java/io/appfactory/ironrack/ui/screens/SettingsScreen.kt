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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.BuildConfig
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
    var pickedImportText by rememberSaveable { mutableStateOf<String?>(null) }
    var feedbackNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var devExpanded by rememberSaveable { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            BackupShareHelper.readTextFromUri(context, uri).fold(
                onSuccess = { raw -> pickedImportText = raw },
                onFailure = { feedbackNotice = "Could not read selected backup file." },
            )
        }
    }

    SettingsLazyList(
        state = state,
        context = context,
        feedbackNotice = feedbackNotice,
        devExpanded = devExpanded,
        onToggleDev = { devExpanded = !devExpanded },
        onOpenDialog = { dialog ->
            if (dialog == "import") pickedImportText = null
            activeDialog = dialog
        },
        onNotice = { feedbackNotice = it },
        onAction = onAction,
        modifier = modifier,
    )

    SettingsActiveDialogs(
        activeDialog = activeDialog,
        pickedImportText = pickedImportText,
        state = state,
        activity = activity,
        onDismiss = { activeDialog = null },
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
        item { Text("SETTINGS & VAULT", style = MaterialTheme.typography.headlineMedium) }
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
        item {
            Spacer(modifier = Modifier.height(24.dp).testTag("settings_bottom_spacer"))
        }
    }
}

@Composable
private fun SettingsActiveDialogs(
    activeDialog: String?,
    pickedImportText: String?,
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
                pickedContent = pickedImportText,
                onImportJson = { onAction(IronRackAction.ImportJsonBackup(it)) },
                onImportEncrypted = { blob, pass -> onAction(IronRackAction.ImportEncryptedBackup(blob, pass)) },
                onPickFile = onPickImportFile,
                onDismiss = onDismiss,
            )
        "privacy" ->
            LegalDocumentDialog(
                title = "Privacy Policy",
                sections = IronRackLegalCopy.privacyPolicySections,
                onDismiss = onDismiss,
            )
        "terms" ->
            LegalDocumentDialog(
                title = "Terms of Service",
                sections = IronRackLegalCopy.termsOfServiceSections,
                onDismiss = onDismiss,
            )
        "licenses" ->
            LegalDocumentDialog(
                title = "Open-Source Licenses",
                sections = IronRackLegalCopy.openSourceLicenses,
                onDismiss = onDismiss,
            )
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
        SettingsCard(title = "100% OFFLINE & LOCAL PRIVACY") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = PlateEmerald)
                Text(
                    text = "FOSS Edition: Zero network permissions, zero telemetry, zero cloud lock-in.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            FilledTonalButton(
                onClick = onQuickExport,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_foss_local_backup"),
            ) {
                Text("Create Local JSON Backup", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    } else {
        SettingsCard(title = "ACCOUNT & CLOUD SYNC") {
            when (accountState) {
                AccountState.SignedOut -> {
                    Text(
                        text =
                        "Optional free cloud backup keeps your logs, custom lifts, and mesocycles " +
                            "synced across devices. Everything also works 100% offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onOpenAuth,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_open_auth"),
                    ) {
                        Text("Sign In / Create Account", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            text = "Last synced: $formatted",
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
        ) { Text("Sync Now", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
            onClick = onRestoreCloud,
            enabled = !isSyncing,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_restore_cloud"),
        ) { Text("Restore", maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onRequestLogout,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_logout"),
        ) { Text("Log Out", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        TextButton(
            onClick = onRequestDelete,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_delete_account"),
        ) {
            Text(
                text = "Delete Account",
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun syncBadgeLabel(state: CloudSyncState): String = when (state.status) {
    CloudSyncStatus.IDLE -> "Ready to sync"
    CloudSyncStatus.SYNCING -> "Syncing..."
    CloudSyncStatus.SYNCED -> "Synced"
    CloudSyncStatus.PREVIEW_LOCAL -> "Preview Synced"
    CloudSyncStatus.ERROR -> "Sync paused"
    CloudSyncStatus.OFFLINE_ONLY -> "Offline only"
}

@Composable
private fun SubscriptionSummaryCard(isPro: Boolean, onOpenPlan: () -> Unit) {
    SettingsCard(title = "SUBSCRIPTION & PLAN") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isPro) "IronRack Pro" else "Free Core",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isPro) {
                        "Mesocycle planner, symmetry heatmap, AI coach & PDF reports active."
                    } else {
                        "Compare Free Core vs Pro periodization, AI coach & encrypted backups."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isPro) "PRO" else "FREE",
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
                text = if (isPro) "Manage Plan & Features" else "Compare Plans & Upgrade",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrainingPreferencesCard(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    SettingsCard(title = "TRAINING PREFERENCES") {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WeightUnit.entries.forEach { u ->
                FilterChip(
                    selected = state.preferences.weightUnit == u,
                    onClick = { onAction(IronRackAction.SetWeightUnit(u)) },
                    label = { Text(u.shortLabel.uppercase(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text("Default Rest Timer", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(60, 90, 120, 180).forEach { sec ->
                FilterChip(
                    selected = state.preferences.defaultRestSeconds == sec,
                    onClick = { onAction(IronRackAction.SetDefaultRestSeconds(sec)) },
                    label = { Text("${sec}s", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
        Text("1RM Estimation Formula", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OneRepMaxFormula.entries.forEach { formula ->
                FilterChip(
                    selected = state.preferences.oneRmFormula == formula,
                    onClick = { onAction(IronRackAction.SetOneRmFormula(formula)) },
                    label = { Text(formula.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Tactile Haptic Feedback",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = state.preferences.hapticsEnabled,
                onCheckedChange = { onAction(IronRackAction.SetHapticsEnabled(it)) },
            )
        }
    }
}

@Composable
private fun AppearanceSettingsCard(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    SettingsCard(title = "APPEARANCE") {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AppThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.preferences.themeMode == mode,
                    onClick = { onAction(IronRackAction.SetThemeMode(mode)) },
                    label = { Text(mode.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Material You Dynamic Color",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = state.preferences.dynamicColor,
                onCheckedChange = { onAction(IronRackAction.SetDynamicColor(it)) },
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

    SettingsCard(title = "DATA, BACKUP & PRIVACY") {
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
                Text("Privacy Policy", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            TextButton(onClick = onOpenTerms, modifier = Modifier.weight(1f).testTag("btn_terms_of_service")) {
                Text("Terms of Service", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        ) { Text("Export JSON", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
            onClick = { onAction(IronRackAction.ExportCsvHistory) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_export_csv"),
        ) { Text("Export CSV", maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onOpenImport,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_import_backup"),
        ) { Text("Import Backup", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
            onClick = onClearCache,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_clear_cache"),
        ) { Text("Clear Cache", maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
}

@Composable
private fun EncryptedBackupSection(passphrase: String, onPassphraseChange: (String) -> Unit, onEncrypt: () -> Unit) {
    Text(
        text = "AES-256-GCM Encrypted Backup (PRO)",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.tertiary,
    )
    OutlinedTextField(
        value = passphrase,
        onValueChange = onPassphraseChange,
        label = { Text("Passphrase (min 6 chars)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_backup_passphrase"),
    )
    Button(
        enabled = passphrase.length >= 6,
        onClick = onEncrypt,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_export_encrypted"),
    ) { Text("Encrypt Backup (AES-256-GCM)", maxLines = 1, overflow = TextOverflow.Ellipsis) }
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
            Text("Share Export File", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    SettingsCard(title = "ABOUT & SUPPORT") {
        Text(
            text = "IronRack v${BuildConfig.VERSION_NAME} · ${DistributionInfo.CHANNEL}",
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
                    if (res.isFailure) onNotice("No app store client found on this device.")
                },
                modifier = Modifier.weight(1f).height(48.dp),
            ) { Text("Rate App", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            OutlinedButton(
                onClick = {
                    if (BackupShareHelper.shareApp(context).isFailure) {
                        onNotice("No share sheet available on this device.")
                    }
                },
                modifier = Modifier.weight(1f).height(48.dp),
            ) { Text("Share App", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                onClick = {
                    if (BackupShareHelper.sendFeedbackEmail(context).isFailure) {
                        onNotice("No email app configured. Reach us via GitHub Issues.")
                    }
                },
                modifier = Modifier.weight(1f),
            ) { Text("Send Feedback", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            TextButton(
                onClick = onOpenLicenses,
                modifier = Modifier.weight(1f).testTag("btn_open_licenses"),
            ) { Text("Open Licenses", maxLines = 1, overflow = TextOverflow.Ellipsis) }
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
            text = "Developer / Tier Preview",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expanded) "Collapse" else "Expand",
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
            ) { Text("Free Core", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            OutlinedButton(
                onClick = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                modifier = Modifier.weight(1f).height(48.dp).semantics { selected = false }.testTag("tier_switch_pro"),
            ) { Text("Pro Tier", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        } else {
            OutlinedButton(
                onClick = { onAction(IronRackAction.SetTier(AppTier.FREE)) },
                modifier = Modifier.weight(1f).height(48.dp).semantics { selected = false }.testTag("tier_switch_free"),
            ) { Text("Free Core", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            FilledTonalButton(
                onClick = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                modifier = Modifier.weight(1f).height(48.dp).semantics { selected = true }.testTag("tier_switch_pro"),
            ) { Text("Pro Tier", maxLines = 1, overflow = TextOverflow.Ellipsis) }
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
