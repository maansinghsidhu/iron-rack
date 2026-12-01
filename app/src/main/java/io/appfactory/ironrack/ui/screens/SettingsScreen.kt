package io.appfactory.ironrack.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.data.preferences.AppThemeMode
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.platform.AccountState
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.DistributionInfo
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularSmallStyle

@Composable
fun SettingsScreen(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text("SETTINGS & DATA", style = MaterialTheme.typography.headlineMedium) }
        item { TierPreviewSettingsCard(isPro = state.isPro, onAction = onAction) }
        item { TrainingPreferencesCard(state = state, onAction = onAction) }
        item { AppearanceSettingsCard(state = state, onAction = onAction) }
        item { DataExportSettingsCard(state = state, onAction = onAction) }
        item { AccountAndDistributionCard(accountState = state.accountState, activity = activity, onAction = onAction) }
    }
}

@Composable
private fun TierPreviewSettingsCard(
    isPro: Boolean,
    onAction: (IronRackAction) -> Unit,
) {
    SettingsCard(title = "TIER PREVIEW (ZERO-BILLING MODE)") {
        Text(
            text = "Test both Free Core and Pro features locally before Play Billing is enabled.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !isPro,
                onClick = { onAction(IronRackAction.SetTier(AppTier.FREE)) },
                label = { Text("Free Core", maxLines = 1) },
                modifier = Modifier.weight(1f).testTag("tier_switch_free"),
            )
            FilterChip(
                selected = isPro,
                onClick = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                label = { Text("Pro Preview", maxLines = 1) },
                modifier = Modifier.weight(1f).testTag("tier_switch_pro"),
            )
        }
    }
}

@Composable
private fun TrainingPreferencesCard(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
) {
    SettingsCard(title = "TRAINING PREFERENCES") {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WeightUnit.entries.forEach { u ->
                FilterChip(
                    selected = state.preferences.weightUnit == u,
                    onClick = { onAction(IronRackAction.SetWeightUnit(u)) },
                    label = { Text(u.shortLabel.uppercase(), maxLines = 1) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text("Default Rest Timer", style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(60, 90, 120, 180).forEach { sec ->
                FilterChip(
                    selected = state.preferences.defaultRestSeconds == sec,
                    onClick = { onAction(IronRackAction.SetDefaultRestSeconds(sec)) },
                    label = { Text("${sec}s", maxLines = 1) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AppearanceSettingsCard(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
) {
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
private fun DataExportSettingsCard(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
) {
    var backupPassphrase by rememberSaveable { mutableStateOf("") }

    SettingsCard(title = "OFFLINE EXPORT & ENCRYPTED BACKUP") {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = { onAction(IronRackAction.ExportJsonBackup) },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_export_json"),
            ) { Text("Export JSON", maxLines = 1) }
            OutlinedButton(
                onClick = { onAction(IronRackAction.ExportCsvHistory) },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_export_csv"),
            ) { Text("Export CSV", maxLines = 1) }
        }

        if (state.isPro) {
            Text(
                text = "AES-256-GCM Encrypted Backup (PRO)",
                style = MaterialTheme.typography.labelLarge,
                color = PlateGold,
            )
            OutlinedTextField(
                value = backupPassphrase,
                onValueChange = { backupPassphrase = it },
                label = { Text("Passphrase (min 6 chars)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_backup_passphrase"),
            )
            Button(
                enabled = backupPassphrase.length >= 6,
                onClick = { onAction(IronRackAction.ExportEncryptedBackup(backupPassphrase)) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_export_encrypted"),
            ) { Text("Encrypt Backup (AES-256-GCM)", maxLines = 1) }
        }

        if (!state.lastExportPreview.isNullOrBlank()) {
            val preview =
                state.lastExportPreview.take(180) +
                    if (state.lastExportPreview.length > 180) "..." else ""
            Text(
                text = preview,
                style = TabularSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("export_preview_text"),
            )
        }
    }
}

@Composable
private fun AccountAndDistributionCard(
    accountState: AccountState,
    activity: Activity?,
    onAction: (IronRackAction) -> Unit,
) {
    SettingsCard(title = "OPTIONAL ACCOUNT & DISTRIBUTION") {
        Text(
            text = "Channel: ${DistributionInfo.CHANNEL}",
            style = TabularSmallStyle,
            color = MaterialTheme.colorScheme.primary,
        )
        when (accountState) {
            AccountState.SignedOut -> {
                Text(
                    text = "Offline-first — sign-in is 100% optional.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { onAction(IronRackAction.SignInAccount(activity)) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text("Sign In (Optional)", maxLines = 1) }
            }
            is AccountState.SignedIn -> {
                Text(
                    text = "${accountState.displayName} (${accountState.provider})",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(
                    onClick = { onAction(IronRackAction.SignOutAccount) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text("Sign Out", maxLines = 1) }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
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
