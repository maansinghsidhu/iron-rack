package io.appfactory.ironrack.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.findActivity
import io.appfactory.ironrack.ui.theme.PlateCobalt
import io.appfactory.ironrack.ui.theme.PlateCrimson
import io.appfactory.ironrack.ui.theme.PlateGold

@Composable
fun AuthScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context.findActivity()
    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showForgotDialog by rememberSaveable { mutableStateOf(false) }
    var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler { onAction(IronRackAction.CloseOverlay) }

    Surface(
        modifier = modifier.fillMaxSize().testTag("auth_screen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        AuthScreenBody(
            isSignUpMode = isSignUpMode,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            busy = state.authBusy,
            errorText = localValidationError ?: state.authError,
            onBack = { onAction(IronRackAction.CloseOverlay) },
            onGoogleSignIn = { onAction(IronRackAction.SignInAccount(activity)) },
            onSelectMode = { signUp ->
                isSignUpMode = signUp
                localValidationError = null
                onAction(IronRackAction.ClearAuthError)
            },
            onDisplayNameChange = { displayName = it },
            onEmailChange = {
                email = it
                localValidationError = null
            },
            onPasswordChange = {
                password = it
                localValidationError = null
            },
            onTogglePasswordVisible = { passwordVisible = !passwordVisible },
            onForgotPassword = { showForgotDialog = true },
            onSubmit = {
                val trimmedEmail = email.trim()
                if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
                    localValidationError = context.getString(R.string.auth_error_email)
                } else if (password.length < 6) {
                    localValidationError = context.getString(R.string.auth_error_password)
                } else if (isSignUpMode) {
                    onAction(IronRackAction.SignUpWithEmail(displayName, trimmedEmail, password))
                } else {
                    onAction(IronRackAction.SignInWithEmail(trimmedEmail, password))
                }
            },
        )
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            onConfirm = { targetEmail ->
                onAction(IronRackAction.SendPasswordReset(targetEmail))
                showForgotDialog = false
            },
            onDismiss = { showForgotDialog = false },
        )
    }
}

@Composable
private fun AuthScreenBody(
    isSignUpMode: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    busy: Boolean,
    errorText: String?,
    onBack: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSelectMode: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AuthTopBar(onBack = onBack)
        AuthHeroCard()
        Button(
            onClick = onGoogleSignIn,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_google_sign_in"),
        ) {
            Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.auth_google_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OrDividerRow()
        AuthModeSelector(isSignUpMode = isSignUpMode, onSelectMode = onSelectMode)
        AuthEmailPasswordForm(
            isSignUpMode = isSignUpMode,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            busy = busy,
            errorText = errorText,
            onDisplayNameChange = onDisplayNameChange,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onTogglePasswordVisible = onTogglePasswordVisible,
            onForgotPassword = onForgotPassword,
            onSubmit = onSubmit,
        )
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_continue_offline"),
        ) {
            Text(stringResource(R.string.auth_continue_offline), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AuthTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("btn_auth_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.auth_title),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.auth_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AuthHeroCard() {
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ForgedBarbellCrestCanvas(modifier = Modifier.size(64.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.auth_hero_title),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.auth_hero_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ForgedBarbellCrestCanvas(modifier: Modifier = Modifier) {
    val ringBase = MaterialTheme.colorScheme.surfaceContainerHigh
    val steelColor = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = ringBase, radius = radius, center = center)
        drawArc(
            color = PlateCrimson,
            startAngle = -140f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(6f, 6f),
            size = Size(size.width - 12f, size.height - 12f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )
        drawArc(
            color = PlateCobalt,
            startAngle = -10f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(6f, 6f),
            size = Size(size.width - 12f, size.height - 12f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )
        drawArc(
            color = PlateGold,
            startAngle = 120f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(6f, 6f),
            size = Size(size.width - 12f, size.height - 12f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )
        drawLine(
            color = steelColor,
            start = Offset(center.x - radius * 0.55f, center.y),
            end = Offset(center.x + radius * 0.55f, center.y),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = radius * 0.16f, center = center)
    }
}

@Composable
private fun OrDividerRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.auth_or_email),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AuthModeSelector(isSignUpMode: Boolean, onSelectMode: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !isSignUpMode,
            onClick = { onSelectMode(false) },
            label = {
                Text(stringResource(R.string.auth_mode_signin), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.weight(1f).testTag("auth_mode_signin"),
        )
        FilterChip(
            selected = isSignUpMode,
            onClick = { onSelectMode(true) },
            label = {
                Text(stringResource(R.string.auth_mode_signup), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.weight(1f).testTag("auth_mode_signup"),
        )
    }
}

@Composable
private fun AuthEmailPasswordForm(
    isSignUpMode: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    busy: Boolean,
    errorText: String?,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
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
        AuthCredentialInputs(
            isSignUpMode = isSignUpMode,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            onDisplayNameChange = onDisplayNameChange,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onTogglePasswordVisible = onTogglePasswordVisible,
            onSubmit = onSubmit,
        )
        AuthFormFooter(
            isSignUpMode = isSignUpMode,
            busy = busy,
            errorText = errorText,
            onForgotPassword = onForgotPassword,
            onSubmit = onSubmit,
        )
    }
}

@Composable
private fun AuthCredentialInputs(
    isSignUpMode: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onSubmit: () -> Unit,
) {
    if (isSignUpMode) {
        OutlinedTextField(
            value = displayName,
            onValueChange = onDisplayNameChange,
            label = { Text(stringResource(R.string.auth_field_name)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("input_auth_name"),
        )
    }
    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text(stringResource(R.string.auth_field_email)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth().testTag("input_auth_email"),
    )
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text(stringResource(R.string.auth_field_password)) },
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        trailingIcon = {
            IconButton(
                onClick = onTogglePasswordVisible,
                modifier = Modifier.testTag("btn_toggle_password"),
            ) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription =
                    if (passwordVisible) {
                        stringResource(R.string.auth_hide_password)
                    } else {
                        stringResource(R.string.auth_show_password)
                    },
                )
            }
        },
        modifier = Modifier.fillMaxWidth().testTag("input_auth_password"),
    )
}

@Composable
private fun AuthFormFooter(
    isSignUpMode: Boolean,
    busy: Boolean,
    errorText: String?,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
) {
    if (!errorText.isNullOrBlank()) {
        Text(
            text = errorText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("auth_error_banner"),
        )
    }
    if (!isSignUpMode) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
                onClick = onForgotPassword,
                modifier = Modifier.testTag("btn_forgot_password"),
            ) {
                Text(stringResource(R.string.auth_forgot_password), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    Button(
        onClick = onSubmit,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_auth_submit"),
    ) {
        if (busy) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            Text(
                text =
                if (isSignUpMode) {
                    stringResource(R.string.auth_mode_signup)
                } else {
                    stringResource(R.string.auth_submit_signin)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ForgotPasswordDialog(initialEmail: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var resetEmail by rememberSaveable { mutableStateOf(initialEmail) }
    val valid = resetEmail.trim().let { it.contains("@") && it.contains(".") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.auth_forgot_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.auth_forgot_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { resetEmail = it },
                    label = { Text(stringResource(R.string.auth_field_email)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("input_forgot_email"),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = { onConfirm(resetEmail.trim()) },
                modifier = Modifier.testTag("btn_send_reset"),
            ) {
                Text(stringResource(R.string.auth_forgot_send))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
