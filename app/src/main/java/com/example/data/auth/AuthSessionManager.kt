package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.AuthSession
import com.example.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AuthSessionManager(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun restoreSession(): AuthSession? {
        val savedProvider = prefs.getString(KEY_PROVIDER, null)
        val savedUserId = prefs.getString(KEY_USER_ID, null)
        val savedName = prefs.getString(KEY_DISPLAY_NAME, null)
        val savedIdentifier = prefs.getString(KEY_IDENTIFIER, null)
        val savedRole = prefs.getString(KEY_ROLE, null)

        if (savedProvider == PROVIDER_REGISTERED && !savedUserId.isNullOrBlank()) {
            return AuthSession(
                userId = savedUserId,
                displayName = savedName.orEmpty().ifBlank { "Usuario" },
                identifier = savedIdentifier.orEmpty(),
                role = UserRole.fromWire(savedRole),
                authProvider = PROVIDER_REGISTERED
            )
        }

        val firebaseUser = try {
            Firebase.auth.currentUser
        } catch (_: Exception) {
            null
        }
        if (firebaseUser != null) {
            val session = AuthSession(
                userId = firebaseUser.uid,
                displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "Conductor",
                identifier = firebaseUser.email?.takeIf { it.isNotBlank() } ?: "Google",
                // Google Sign-In always enters with standard user privileges
                role = UserRole.USER,
                authProvider = PROVIDER_GOOGLE
            )
            persistSession(session)
            return session
        }

        if (savedProvider == PROVIDER_GOOGLE && !savedUserId.isNullOrBlank()) {
            // Clear stale Google cache if Firebase session is gone
            clearPersistedSession()
        }
        return null
    }

    fun persistSession(session: AuthSession) {
        prefs.edit()
            .putString(KEY_PROVIDER, session.authProvider)
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_DISPLAY_NAME, session.displayName)
            .putString(KEY_IDENTIFIER, session.identifier)
            .putString(KEY_ROLE, session.role.wireValue)
            .apply()
    }

    fun clearPersistedSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "sos_mecanico_session"
        private const val KEY_PROVIDER = "auth_provider"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_IDENTIFIER = "identifier"
        private const val KEY_ROLE = "role"
        const val PROVIDER_GOOGLE = "google"
        const val PROVIDER_REGISTERED = "registered"
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (AuthSession) -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val existingUser = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }
    if (existingUser != null) {
        onAuthSuccess(
            AuthSession(
                userId = existingUser.uid,
                displayName = existingUser.displayName?.takeIf { it.isNotBlank() } ?: "Conductor",
                identifier = existingUser.email?.takeIf { it.isNotBlank() } ?: "Google",
                role = UserRole.USER,
                authProvider = AuthSessionManager.PROVIDER_GOOGLE
            )
        )
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(googleCred.idToken, null))
                    .await()
                val user = authResult.user
                if (user != null) {
                    onAuthSuccess(
                        AuthSession(
                            userId = user.uid,
                            displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Conductor",
                            identifier = user.email?.takeIf { it.isNotBlank() } ?: "Google",
                            role = UserRole.USER,
                            authProvider = AuthSessionManager.PROVIDER_GOOGLE
                        )
                    )
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (AuthSession) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("No se pudo iniciar Google Sign-In sin una actividad activa.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Falta la configuración de Google Sign-In (default_web_client_id).")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(googleCred.idToken, null))
                    .await()
                val user = authResult.user
                if (user != null) {
                    onAuthSuccess(
                        AuthSession(
                            userId = user.uid,
                            displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Conductor",
                            identifier = user.email?.takeIf { it.isNotBlank() } ?: "Google",
                            role = UserRole.USER,
                            authProvider = AuthSessionManager.PROVIDER_GOOGLE
                        )
                    )
                } else {
                    onAuthError("No se pudo completar el inicio de sesión con Google.")
                }
            } else {
                onAuthError("Tipo de credencial inesperado al iniciar sesión con Google.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google account available on device: ${e.message}", e)
            onAuthError("No hay una cuenta de Google configurada en este dispositivo. Agrega una en Ajustes o ingresa con cuenta registrada.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "No se pudo iniciar sesión con Google.")
        }
    }
}

fun signOutSession(
    credentialManager: CredentialManager,
    sessionManager: AuthSessionManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    Firebase.auth.signOut()
                } catch (_: Exception) {
                }
                sessionManager.clearPersistedSession()
                onSignOutComplete()
            }
        }
    }
}
