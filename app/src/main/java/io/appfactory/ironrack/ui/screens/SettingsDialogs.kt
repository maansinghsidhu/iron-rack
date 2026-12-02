package io.appfactory.ironrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.platform.AuthProviderType
import io.appfactory.ironrack.platform.DeleteAccountOutcome

@Composable
fun LegalDocumentDialog(
    title: String,
    sections: List<Pair<String, String>>,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                sections.forEach { (heading, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
fun LogoutConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Out?") },
        text = {
            Text(
                text =
                "Your workouts, exercises, and PRs saved on this device stay completely safe. " +
                    "Cloud backup sync will pause until you sign in again.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.testTag("btn_confirm_logout")) {
                Text("Log Out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun DeleteAccountTwoStepDialog(
    email: String,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var step by rememberSaveable { mutableStateOf(1) }
    var confirmPhrase by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (step == 1) "Delete Cloud Account?" else "Final Confirmation")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step == 1) {
                    Text(
                        text =
                        "This permanently deletes your cloud account ($email) and removes all synced " +
                            "backups from IronRack Cloud. Local logs on this device stay safe.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text(
                        text = "Type DELETE below to permanently erase your cloud account and synced backups.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    OutlinedTextField(
                        value = confirmPhrase,
                        onValueChange = { confirmPhrase = it },
                        label = { Text("Type DELETE") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_delete_confirm"),
                    )
                }
            }
        },
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = { step = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_delete_step_1"),
                ) {
                    Text("Continue")
                }
            } else {
                Button(
                    enabled = confirmPhrase.trim().equals("DELETE", ignoreCase = true),
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_delete_step_2"),
                ) {
                    Text("Delete Forever")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun DeleteReauthDialog(
    prompt: DeleteAccountOutcome.RequiresRecentLogin,
    busy: Boolean,
    onGoogleReauth: () -> Unit,
    onPasswordReauth: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Verify Identity to Delete") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text =
                    "For your security, verify your recent sign-in for ${prompt.email.ifBlank { "this account" }} " +
                        "before deleting cloud data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (prompt.providerType == AuthProviderType.EMAIL_PASSWORD) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Current password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("input_reauth_password"),
                    )
                }
            }
        },
        confirmButton = {
            if (prompt.providerType == AuthProviderType.GOOGLE) {
                Button(enabled = !busy, onClick = onGoogleReauth, modifier = Modifier.testTag("btn_reauth_google")) {
                    Text("Verify with Google")
                }
            } else {
                Button(
                    enabled = !busy && password.isNotBlank(),
                    onClick = { onPasswordReauth(password) },
                    modifier = Modifier.testTag("btn_reauth_password"),
                ) {
                    Text("Verify & Delete")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun ClearCacheConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Export Cache?") },
        text = {
            Text(
                text = "Removes temporary exported PDF, JSON, and CSV files. Saved workouts are never affected.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.testTag("btn_confirm_clear_cache")) {
                Text("Clear Cache")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun ImportBackupDialog(
    pickedContent: String?,
    onImportJson: (String) -> Unit,
    onImportEncrypted: (String, String) -> Unit,
    onPickFile: () -> Unit,
    onDismiss: () -> Unit,
) {
    var rawText by rememberSaveable { mutableStateOf("") }
    var passphrase by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(pickedContent) {
        if (!pickedContent.isNullOrBlank()) {
            rawText = pickedContent
        }
    }

    val trimmed = rawText.trim()
    val looksEncrypted =
        trimmed.startsWith("{") && trimmed.contains("\"salt\"") && trimmed.contains("\"cipher\"")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Workout Backup") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPickFile, modifier = Modifier.fillMaxWidth()) {
                    Text("Choose Backup File")
                }
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("Or paste JSON / encrypted backup") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("input_import_backup"),
                )
                if (looksEncrypted || passphrase.isNotBlank()) {
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text("Passphrase (if encrypted)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = rawText.isNotBlank() && (!looksEncrypted || passphrase.isNotBlank()),
                onClick = {
                    if (passphrase.isNotBlank() || looksEncrypted) {
                        onImportEncrypted(rawText, passphrase)
                    } else {
                        onImportJson(rawText)
                    }
                    onDismiss()
                },
            ) {
                Text("Import")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
