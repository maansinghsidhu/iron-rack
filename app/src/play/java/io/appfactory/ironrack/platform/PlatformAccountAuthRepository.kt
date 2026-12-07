package io.appfactory.ironrack.platform

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import io.appfactory.ironrack.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Play-flavor Google OAuth (Credential Manager) + Email/Password Firebase Auth repository
 * strictly pinned to Identity Platform tenant [BuildConfig.FIREBASE_TENANT_ID].
 * Falls back cleanly to Local Preview mode when `google-services.json` is absent in CI.
 */
class PlatformAccountAuthRepository(private val context: Context) : AccountAuthRepository {
    private val isRobolectric: Boolean = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()

    override val isFirebaseConfigured: Boolean
        get() = !isRobolectric && runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun resolveWebClientId(): String {
        val fromConfig = BuildConfig.GOOGLE_WEB_CLIENT_ID
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return fromConfig.ifBlank { if (resId != 0) context.getString(resId) else "" }
    }

    private fun tenantAuth(): FirebaseAuth = FirebaseAuth.getInstance().apply {
        val configuredTenantId = BuildConfig.FIREBASE_TENANT_ID.trim()
        if (configuredTenantId.isNotEmpty() && tenantId != configuredTenantId) {
            setTenantId(configuredTenantId)
        }
    }

    init {
        if (!isRobolectric) {
            runCatching {
                if (FirebaseApp.getApps(context).isNotEmpty()) {
                    tenantAuth().currentUser?.let { user ->
                        _accountState.value = user.toSignedInState()
                    }
                }
            }
        }
    }

    override suspend fun signIn(activity: Activity?): Result<AccountState.SignedIn> {
        val webClientId = resolveWebClientId()
        return if (!isFirebaseConfigured && (BuildConfig.DEBUG || isRobolectric)) {
            val preview = AccountState.SignedIn(
                uid = "preview-google-user",
                displayName = "Google Preview Athlete",
                email = "athlete@ironrack.local",
                provider = "Google (Preview)",
                authProviderType = AuthProviderType.LOCAL_PREVIEW,
                isPreviewSession = true,
            )
            _accountState.value = preview
            Result.success(preview)
        } else if (!isFirebaseConfigured || activity == null || webClientId.isBlank()) {
            Result.failure(
                IllegalStateException(
                    "Google Sign-In is not configured for this build. Use Email & Password instead.",
                ),
            )
        } else {
            runCatching {
                val googleCred = requestGoogleIdCredential(activity, webClientId)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = tenantAuth().signInWithCredential(firebaseCred).await()
                val user = checkNotNull(authResult.user) { "Account sign-in did not return a user profile." }
                val signedIn = user.toSignedInState(
                    fallbackName = googleCred.displayName,
                    fallbackEmail = googleCred.id,
                )
                _accountState.value = signedIn
                signedIn
            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    Result.failure(IllegalStateException(mapAuthError(err), err))
                },
            )
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn> {
        val cleanEmail = email.trim()
        return if (!cleanEmail.contains("@") || password.length < MIN_PASSWORD_LEN) {
            Result.failure(IllegalArgumentException("Enter a valid email and a password of at least 6 characters."))
        } else if (!isFirebaseConfigured && (BuildConfig.DEBUG || isRobolectric)) {
            val preview = AccountState.SignedIn(
                uid = "preview-email-${cleanEmail.hashCode().toUInt()}",
                displayName = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = cleanEmail,
                provider = "Email & Password (Preview)",
                authProviderType = AuthProviderType.LOCAL_PREVIEW,
                isPreviewSession = true,
            )
            _accountState.value = preview
            Result.success(preview)
        } else if (!isFirebaseConfigured) {
            Result.failure(
                IllegalStateException("Cloud email sign-in is unavailable right now. Continue offline."),
            )
        } else {
            runCatching {
                val authResult = tenantAuth().signInWithEmailAndPassword(cleanEmail, password).await()
                val user = checkNotNull(authResult.user) { "Unable to load signed-in account." }
                val signedIn = user.toSignedInState(fallbackEmail = cleanEmail)
                _accountState.value = signedIn
                signedIn
            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    Result.failure(IllegalStateException(mapAuthError(err), err))
                },
            )
        }
    }

    override suspend fun signUpWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> {
        val cleanEmail = email.trim()
        val cleanName = displayName.trim().ifBlank { cleanEmail.substringBefore("@") }
        return if (!cleanEmail.contains("@") || password.length < MIN_PASSWORD_LEN) {
            Result.failure(IllegalArgumentException("Enter a valid email and a password of at least 6 characters."))
        } else if (!isFirebaseConfigured && (BuildConfig.DEBUG || isRobolectric)) {
            val preview = AccountState.SignedIn(
                uid = "preview-email-${cleanEmail.hashCode().toUInt()}",
                displayName = cleanName,
                email = cleanEmail,
                provider = "Email & Password (Preview)",
                authProviderType = AuthProviderType.LOCAL_PREVIEW,
                isPreviewSession = true,
            )
            _accountState.value = preview
            Result.success(preview)
        } else if (!isFirebaseConfigured) {
            Result.failure(
                IllegalStateException("Account creation is unavailable right now. Continue offline."),
            )
        } else {
            runCatching {
                val authResult = tenantAuth().createUserWithEmailAndPassword(cleanEmail, password).await()
                val user = checkNotNull(authResult.user) { "Account creation did not return a user profile." }
                if (cleanName.isNotBlank()) {
                    runCatching {
                        user.updateProfile(userProfileChangeRequest { this.displayName = cleanName }).await()
                    }
                }
                val signedIn = user.toSignedInState(fallbackName = cleanName, fallbackEmail = cleanEmail)
                _accountState.value = signedIn
                signedIn
            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    Result.failure(IllegalStateException(mapAuthError(err), err))
                },
            )
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        return if (!cleanEmail.contains("@")) {
            Result.failure(IllegalArgumentException("Enter the email address for your account."))
        } else if (!isFirebaseConfigured && (BuildConfig.DEBUG || isRobolectric)) {
            Result.success(Unit)
        } else if (!isFirebaseConfigured) {
            Result.failure(IllegalStateException("Unable to send reset email right now."))
        } else {
            runCatching {
                tenantAuth().sendPasswordResetEmail(cleanEmail).await()
                Unit
            }.fold(
                onSuccess = { Result.success(Unit) },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    Result.failure(IllegalStateException(mapAuthError(err), err))
                },
            )
        }
    }

    override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> {
        val webClientId = resolveWebClientId()
        return if (!isFirebaseConfigured && (BuildConfig.DEBUG || isRobolectric)) {
            Result.success(Unit)
        } else if (!isFirebaseConfigured || activity == null || webClientId.isBlank()) {
            Result.failure(IllegalStateException("Google Sign-In is unavailable on this screen."))
        } else {
            val user = tenantAuth().currentUser
            if (user == null) {
                Result.failure(IllegalStateException("No active account session found."))
            } else {
                runCatching {
                    val googleCred = requestGoogleIdCredential(activity, webClientId)
                    val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                    user.reauthenticate(firebaseCred).await()
                    Unit
                }.fold(
                    onSuccess = { Result.success(Unit) },
                    onFailure = { err ->
                        if (err is CancellationException) throw err
                        Result.failure(IllegalStateException(mapAuthError(err), err))
                    },
                )
            }
        }
    }

    override suspend fun reauthenticateWithPassword(password: String): Result<Unit> =
        if (!isFirebaseConfigured && (BuildConfig.DEBUG || isRobolectric)) {
            Result.success(Unit)
        } else if (!isFirebaseConfigured) {
            Result.failure(IllegalStateException("Unable to verify password right now."))
        } else {
            val user = tenantAuth().currentUser
            val email = user?.email.orEmpty()
            if (user == null || email.isBlank() || password.isBlank()) {
                Result.failure(IllegalArgumentException("Enter your current password to confirm deletion."))
            } else {
                runCatching {
                    val cred = EmailAuthProvider.getCredential(email, password)
                    user.reauthenticate(cred).await()
                    Unit
                }.fold(
                    onSuccess = { Result.success(Unit) },
                    onFailure = { err ->
                        if (err is CancellationException) throw err
                        Result.failure(IllegalStateException(mapAuthError(err), err))
                    },
                )
            }
        }

    override suspend fun deleteAccount(
        onBeforeDeleteAuthUser: suspend (uid: String) -> Result<Unit>,
    ): DeleteAccountOutcome {
        val currentState = _accountState.value as? AccountState.SignedIn
        return if (currentState == null) {
            DeleteAccountOutcome.Failure("No signed-in account to delete.")
        } else if ((!isFirebaseConfigured || currentState.isPreviewSession) && (BuildConfig.DEBUG || isRobolectric)) {
            val cleanup = onBeforeDeleteAuthUser(currentState.uid)
            if (cleanup.isFailure) {
                DeleteAccountOutcome.Failure(cleanup.exceptionOrNull()?.message ?: "Could not clear cloud backup.")
            } else {
                _accountState.value = AccountState.SignedOut
                DeleteAccountOutcome.Success
            }
        } else if (!isFirebaseConfigured || currentState.isPreviewSession) {
            DeleteAccountOutcome.Failure("Cloud account deletion is unavailable right now.")
        } else {
            val user = tenantAuth().currentUser
            if (user == null) {
                _accountState.value = AccountState.SignedOut
                DeleteAccountOutcome.Success
            } else {
                deleteFirebaseUserSafely(user, onBeforeDeleteAuthUser)
            }
        }
    }

    private suspend fun deleteFirebaseUserSafely(
        user: FirebaseUser,
        onBeforeDeleteAuthUser: suspend (uid: String) -> Result<Unit>,
    ): DeleteAccountOutcome {
        val providerType = user.resolveProviderType()
        val recentCheck = checkRecentLogin(user)
        return if (!recentCheck) {
            DeleteAccountOutcome.RequiresRecentLogin(providerType, user.email.orEmpty())
        } else {
            val cloudCleanup = onBeforeDeleteAuthUser(user.uid)
            if (cloudCleanup.isFailure) {
                val errMsg = cloudCleanup.exceptionOrNull()?.message
                val msg = errMsg ?: "Failed to erase cloud backup before account removal."
                DeleteAccountOutcome.Failure(msg)
            } else {
                runCatching { user.delete().await() }.fold(
                    onSuccess = {
                        clearCredentialsSafely()
                        _accountState.value = AccountState.SignedOut
                        DeleteAccountOutcome.Success
                    },
                    onFailure = { err ->
                        if (err is CancellationException) throw err
                        if (err is FirebaseAuthRecentLoginRequiredException) {
                            DeleteAccountOutcome.RequiresRecentLogin(providerType, user.email.orEmpty())
                        } else {
                            DeleteAccountOutcome.Failure(mapAuthError(err))
                        }
                    },
                )
            }
        }
    }

    private suspend fun checkRecentLogin(user: FirebaseUser): Boolean {
        val tokenAuthSec = runCatching { user.getIdToken(false).await().authTimestamp }.getOrNull()
        val authEpochSec = tokenAuthSec ?: (user.metadata?.lastSignInTimestamp?.div(1000L) ?: 0L)
        val nowSec = System.currentTimeMillis() / 1000L
        return authEpochSec > 0L && (nowSec - authEpochSec) <= RECENT_LOGIN_MAX_AGE_SEC
    }

    override suspend fun signOut() {
        if (isFirebaseConfigured) {
            runCatching { tenantAuth().signOut() }
        }
        clearCredentialsSafely()
        _accountState.value = AccountState.SignedOut
    }

    private suspend fun clearCredentialsSafely() {
        if (!isRobolectric) {
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }.onFailure { if (it is CancellationException) throw it }
        }
    }

    private suspend fun requestGoogleIdCredential(activity: Activity, webClientId: String): GoogleIdTokenCredential {
        val googleIdOption = GetGoogleIdOption
            .Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
        val response = CredentialManager.create(activity).getCredential(activity, request)
        return GoogleIdTokenCredential.createFrom(response.credential.data)
    }

    private fun FirebaseUser.toSignedInState(
        fallbackName: String? = null,
        fallbackEmail: String? = null,
    ): AccountState.SignedIn {
        val type = resolveProviderType()
        val providerLabel = when (type) {
            AuthProviderType.GOOGLE -> "Google"
            AuthProviderType.EMAIL_PASSWORD -> "Email & Password"
            AuthProviderType.LOCAL_PREVIEW -> "Preview"
        }
        val safeEmail = email ?: fallbackEmail ?: ""
        val safeName = displayName?.takeIf { it.isNotBlank() }
            ?: fallbackName?.takeIf { it.isNotBlank() }
            ?: safeEmail.substringBefore("@").ifBlank { "IronRack Lifter" }
        return AccountState.SignedIn(
            uid = uid,
            displayName = safeName,
            email = safeEmail,
            provider = providerLabel,
            authProviderType = type,
            isPreviewSession = false,
        )
    }

    private fun FirebaseUser.resolveProviderType(): AuthProviderType {
        val isGoogle = providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
        return if (isGoogle) AuthProviderType.GOOGLE else AuthProviderType.EMAIL_PASSWORD
    }

    private fun mapAuthError(err: Throwable): String = when (err) {
        is GetCredentialCancellationException -> "Google sign-in was cancelled."
        is NoCredentialException -> "No Google account found on this device. Try Email sign-in."
        is FirebaseAuthRecentLoginRequiredException ->
            "For your security, please sign in again before deleting your account."
        is FirebaseAuthWeakPasswordException -> "Choose a stronger password (at least 6 characters)."
        is FirebaseAuthInvalidCredentialsException -> "Incorrect email or password. Please check and try again."
        is FirebaseAuthInvalidUserException -> "No account matches this email address."
        is FirebaseAuthUserCollisionException -> "An account already exists with this email. Try signing in."
        is FirebaseNetworkException -> "You appear to be offline. Check your connection and try again."
        is FirebaseTooManyRequestsException -> "Too many attempts. Please wait a moment and try again."
        else -> err.message?.takeIf { !it.contains("Firebase", ignoreCase = true) }
            ?: "Unable to complete authentication. Please try again."
    }

    companion object {
        private const val MIN_PASSWORD_LEN = 6
        private const val RECENT_LOGIN_MAX_AGE_SEC = 240L
    }
}
