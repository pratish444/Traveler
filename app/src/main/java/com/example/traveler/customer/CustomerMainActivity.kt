package com.example.traveler.customer

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.traveler.core.ui.theme.TravelerTheme
import com.example.traveler.core.util.Constants
import com.example.traveler.core.util.Resource
import com.example.traveler.customer.data.repository.CustomerRepositoryImpl
import com.example.traveler.customer.presentation.navigation.CustomerNavGraph
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CustomerMainActivity : ComponentActivity() {

    @Inject
    lateinit var repository: CustomerRepositoryImpl

    @Inject
    lateinit var auth: FirebaseAuth

    private var isHandlingEmailLink = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Handle email link if present
        handleEmailLinkIfPresent(intent)

        setContent {
            TravelerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // âœ… Let CustomerNavGraph use its default startDestination
                    // Don't pass startDestination parameter
                    CustomerNavGraph(navController = navController)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleEmailLinkIfPresent(intent)
    }

    private fun handleEmailLinkIfPresent(intent: Intent?) {
        if (isHandlingEmailLink) {
            Log.d("EmailLink", "Already handling email link, skipping")
            return
        }

        val emailLink = intent?.data?.toString()
        Log.d("EmailLink", "Intent data: $emailLink")

        if (emailLink != null && auth.isSignInWithEmailLink(emailLink)) {
            Log.d("EmailLink", "Valid email sign-in link detected")
            isHandlingEmailLink = true

            val sharedPrefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
            val email = sharedPrefs.getString("pending_email", null)

            Log.d("EmailLink", "Retrieved email: $email")

            if (email != null) {
                lifecycleScope.launch {
                    try {
                        val result = repository.completeEmailLinkSignIn(email, emailLink)

                        when (result) {
                            is Resource.Success -> {
                                val (userId, userEmail) = result.data ?: Pair("", "")

                                Log.d("EmailLink", "Sign-in successful! User ID: $userId")

                                sharedPrefs.edit()
                                    .putString(Constants.KEY_USER_ID, userId)
                                    .putString(Constants.KEY_USER_EMAIL, userEmail)
                                    .putBoolean(Constants.KEY_IS_OWNER, false)
                                    .remove("pending_email")
                                    .apply()

                                Log.d("EmailLink", "User data saved, recreating activity")
                                recreate()
                            }

                            is Resource.Error -> {
                                Log.e("EmailLink", "Email link sign-in failed: ${result.message}")
                            }

                            is Resource.Loading -> {
                                Log.d("EmailLink", "Loading...")
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("EmailLink", "Exception during sign-in: ${e.message}", e)
                    } finally {
                        isHandlingEmailLink = false
                    }
                }
            } else {
                Log.e("EmailLink", "Email not found in SharedPreferences")
                isHandlingEmailLink = false
            }
        }
    }
}