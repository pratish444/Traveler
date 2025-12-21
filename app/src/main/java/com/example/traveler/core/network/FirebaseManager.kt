package com.example.traveler.core.network

import android.util.Log
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseManager @Inject constructor(
    private val auth: FirebaseAuth,
    val firestore: FirebaseFirestore,
    val messaging: FirebaseMessaging
) {

    suspend fun sendEmailLink(email: String): Result<Unit> {
        return try {
            Log.d("FirebaseManager", "Preparing to send email link to: $email")

            val actionCodeSettings = ActionCodeSettings.newBuilder()
                .setHandleCodeInApp(true)
                // Use base URL without any paths - Firebase will add auth parameters
                .setUrl("https://traveler-1de2e.firebaseapp.com")
                .setAndroidPackageName(
                    "com.example.traveler",
                    true,  // installIfNotAvailable
                    null   // minimumVersion
                )
                .build()

            Log.d("FirebaseManager", "Sending sign-in link to email...")
            auth.sendSignInLinkToEmail(email, actionCodeSettings).await()

            Log.d("FirebaseManager", "âœ… Email link sent successfully!")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e("FirebaseManager", "âŒ Failed to send email link: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithEmailLink(
        email: String,
        emailLink: String
    ): Result<Pair<String, String>> {
        return try {
            Log.d("FirebaseManager", "Verifying and signing in with email link")
            Log.d("FirebaseManager", "Email: $email")
            Log.d("FirebaseManager", "Link: $emailLink")

            // Verify this is a valid sign-in link
            if (!auth.isSignInWithEmailLink(emailLink)) {
                Log.e("FirebaseManager", "Invalid sign-in link format")
                return Result.failure(Exception("Invalid sign-in link"))
            }

            Log.d("FirebaseManager", "Link is valid, proceeding with sign-in...")
            val result = auth.signInWithEmailLink(email, emailLink).await()
            val user = result.user

            if (user == null) {
                Log.e("FirebaseManager", "User is null after sign-in")
                return Result.failure(Exception("Authentication failed: User not found"))
            }

            Log.d("FirebaseManager", "âœ… Sign-in successful!")
            Log.d("FirebaseManager", "User ID: ${user.uid}")
            Log.d("FirebaseManager", "Email: ${user.email}")

            Result.success(user.uid to (user.email ?: email))

        }    catch (e: Exception) {
            Log.e("FirebaseManager", "âŒ Sign-in failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getFCMToken(): String? {
        return try {
            messaging.token.await()
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Failed to get FCM token: ${e.message}")
            null
        }
    }
}