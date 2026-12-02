package io.appfactory.ironrack.platform

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

enum class AuthProviderType {
    GOOGLE,
    EMAIL_PASSWORD,
    LOCAL_PREVIEW,
}

sealed interface AccountState {
    data object SignedOut : AccountState

    data class SignedIn(
        val uid: String,
        val displayName: String,
        val email: String,
        val provider: String,
        val authProviderType: AuthProviderType = AuthProviderType.GOOGLE,
        val isPreviewSession: Boolean = false,
    ) : AccountState {
        val initials: String
            get() {
                val source = displayName.ifBlank { email }.trim()
                val parts = source.split(" ", "@", ".").filter { it.isNotBlank() }
                return when {
                    parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
                    parts.size == 1 -> parts[0].take(2).uppercase()
                    else -> "IR"
                }
            }
    }
}

sealed interface DeleteAccountOutcome {
    data object Success : DeleteAccountOutcome

    data class RequiresRecentLogin(
        val providerType: AuthProviderType,
        val email: String,
    ) : DeleteAccountOutcome

    data class Failure(val message: String) : DeleteAccountOutcome
}

/**
 * Optional Google OAuth + Email/Password Firebase Auth abstraction.
 * Never blocks offline-first launch; `foss` uses local-only state and
 * `play` uses Credential Manager + isolated Firebase Auth tenant (with preview fallback until configured).
 */
interface AccountAuthRepository {
    val accountState: StateFlow<AccountState>
    val isFirebaseConfigured: Boolean

    suspend fun signIn(activity: Activity? = null): Result<AccountState.SignedIn>

    suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn>

    suspend fun signUpWithEmail(displayName: String, email: String, password: String): Result<AccountState.SignedIn>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit>

    suspend fun reauthenticateWithPassword(password: String): Result<Unit>

    suspend fun deleteAccount(onBeforeDeleteAuthUser: suspend (uid: String) -> Result<Unit>): DeleteAccountOutcome

    suspend fun signOut()
}
