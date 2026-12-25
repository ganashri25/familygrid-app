package com.familygrid.app.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest

/**
 * Wrapper around Firebase Authentication that safely checks whether Firebase
 * has been initialized (i.e. `app/google-services.json` is present) and syncs
 * authentication state with [AuthPreferences].
 */
class FirebaseAuthManager(
    context: Context,
    private val authPreferences: AuthPreferences = AuthPreferences(context)
) {
    private val appContext = context.applicationContext

    /**
     * True once `app/google-services.json` has been added and Firebase initializes.
     */
    fun isFirebaseConfigured(): Boolean {
        return try {
            FirebaseApp.getApps(appContext).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    private fun firebaseAuthOrNull(): FirebaseAuth? {
        return if (isFirebaseConfigured()) {
            try {
                FirebaseAuth.getInstance()
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    fun isSignedIn(): Boolean {
        val firebaseUser = firebaseAuthOrNull()?.currentUser
        return firebaseUser != null || (!isFirebaseConfigured() && authPreferences.isLoggedIn())
    }

    fun currentUserEmail(): String? = firebaseAuthOrNull()?.currentUser?.email

    fun currentDisplayName(): String {
        val fbName = firebaseAuthOrNull()?.currentUser?.displayName
        return if (!fbName.isNullOrBlank()) fbName else authPreferences.getLocalDisplayName()
    }

    fun updateDisplayName(
        newName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) {
            onError("Name cannot be empty.")
            return
        }
        val user = firebaseAuthOrNull()?.currentUser
        if (user == null) {
            authPreferences.setLocalDisplayName(trimmed)
            onSuccess()
            return
        }

        val updates = UserProfileChangeRequest.Builder()
            .setDisplayName(trimmed)
            .build()
        user.updateProfile(updates).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                authPreferences.setLocalDisplayName(trimmed)
                onSuccess()
            } else {
                onError(mapFirebaseError(task.exception))
            }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = firebaseAuthOrNull()?.currentUser
        val email = user?.email
        if (user == null || email.isNullOrBlank()) {
            onError("No active Firebase account is signed in. Add google-services.json and sign in to change your password.")
            return
        }

        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        user.reauthenticate(credential).addOnCompleteListener { reauthTask ->
            if (!reauthTask.isSuccessful) {
                onError("Current password is incorrect. Please try again.")
                return@addOnCompleteListener
            }
            user.updatePassword(newPassword).addOnCompleteListener { updateTask ->
                if (updateTask.isSuccessful) {
                    onSuccess()
                } else {
                    onError(mapFirebaseError(updateTask.exception))
                }
            }
        }
    }

    fun deleteAccountWithReauth(
        currentPassword: String,
        onAccountDeleted: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = firebaseAuthOrNull()?.currentUser
        val email = user?.email
        if (user == null || email.isNullOrBlank()) {
            if (!isFirebaseConfigured()) {
                authPreferences.clearAll()
                onAccountDeleted()
            } else {
                onError("No active Firebase account found to delete.")
            }
            return
        }

        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        user.reauthenticate(credential).addOnCompleteListener { reauthTask ->
            if (!reauthTask.isSuccessful) {
                onError("Re-authentication failed. Please check your current password.")
                return@addOnCompleteListener
            }
            user.delete().addOnCompleteListener { deleteTask ->
                if (deleteTask.isSuccessful) {
                    authPreferences.clearAll()
                    onAccountDeleted()
                } else {
                    onError(mapFirebaseError(deleteTask.exception))
                }
            }
        }
    }

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val auth = firebaseAuthOrNull()
        if (auth == null) {
            onError(
                "Firebase is not configured yet. Add google-services.json to Familygrid/app/ " +
                    "and rebuild to enable real sign-in."
            )
            return
        }

        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    authPreferences.setLoggedIn(true)
                    onSuccess()
                } else {
                    onError(mapFirebaseError(task.exception))
                }
            }
    }

    fun signUp(
        fullName: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val auth = firebaseAuthOrNull()
        if (auth == null) {
            onError(
                "Firebase is not configured yet. Add google-services.json to Familygrid/app/ " +
                    "and rebuild to register accounts."
            )
            return
        }

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName.trim())
                        .build()

                    if (user != null) {
                        user.updateProfile(profileUpdates).addOnCompleteListener {
                            authPreferences.setLoggedIn(true)
                            onSuccess()
                        }
                    } else {
                        authPreferences.setLoggedIn(true)
                        onSuccess()
                    }
                } else {
                    onError(mapFirebaseError(task.exception))
                }
            }
    }

    fun sendPasswordReset(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val auth = firebaseAuthOrNull()
        if (auth == null) {
            onError(
                "Firebase is not configured yet. Add google-services.json to Familygrid/app/ " +
                    "to send password reset emails."
            )
            return
        }

        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onError(mapFirebaseError(task.exception))
                }
            }
    }

    fun signOut() {
        firebaseAuthOrNull()?.signOut()
        authPreferences.setLoggedIn(false)
    }

    private fun mapFirebaseError(exception: Exception?): String {
        return when (exception) {
            is FirebaseAuthInvalidUserException ->
                "No account was found with this email address."
            is FirebaseAuthUserCollisionException ->
                "An account already exists with this email address."
            is FirebaseAuthWeakPasswordException ->
                "Password is too weak. Please choose a stronger password (at least 6 characters)."
            is FirebaseAuthInvalidCredentialsException ->
                "Incorrect email or password. Please try again."
            is FirebaseNetworkException ->
                "Network error. Please check your internet connection and try again."
            is FirebaseAuthException -> when (exception.errorCode) {
                "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
                "ERROR_USER_DISABLED" -> "This account has been disabled."
                "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please wait a moment and try again."
                else -> exception.localizedMessage ?: "Authentication failed. Please try again."
            }
            else -> exception?.localizedMessage ?: "Something went wrong. Please try again."
        }
    }
}
