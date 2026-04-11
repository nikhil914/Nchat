package com.example.nchat.presentation.main

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.nchat.R
import com.example.nchat.data.local.prefs.TokenManager
import com.example.nchat.data.remote.api.ContactApiService
import com.example.nchat.data.remote.dto.DeviceTokenRequest
import com.example.nchat.databinding.ActivityMainBinding
import com.example.nchat.presentation.auth.LoginActivity
import com.example.nchat.utils.Constants
import com.example.nchat.utils.PermissionManager
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Inject lateinit var tokenManager: TokenManager
    @Inject lateinit var contactApiService: ContactApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if logged in
        if (!tokenManager.isLoggedIn()) {
            navigateToLogin()
            return
        }

        // Register permission launcher BEFORE setContentView
        permissionLauncher = PermissionManager.registerLauncher(this) { results ->
            results.forEach { (permission, granted) ->
                Log.d("MainActivity", "Permission $permission: ${if (granted) "GRANTED" else "DENIED"}")
            }
        }

        // Edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        requestPermissions()
        syncFcmToken()

        // Start XMPP service only in production mode
        if (!Constants.DEMO_MODE) {
            startXmppService()
        }
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.toolbar.title = when (destination.id) {
                R.id.nav_chats -> getString(R.string.app_name)
                R.id.nav_calls -> getString(R.string.nav_calls)
                R.id.nav_settings -> getString(R.string.nav_settings)
                else -> getString(R.string.app_name)
            }
        }
    }

    /**
     * Get FCM token and sync to server on every app open.
     * Ensures push notifications work even if the token was rotated.
     */
    private fun syncFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("MainActivity", "FCM token fetch failed", task.exception)
                return@addOnCompleteListener
            }

            val token = task.result
            Log.d("MainActivity", "FCM token: ${token.take(20)}...")

            // Save locally
            tokenManager.saveFcmToken(token)

            // Send to server
            scope.launch {
                try {
                    val response = contactApiService.registerDeviceToken(
                        DeviceTokenRequest(token)
                    )
                    if (response.isSuccessful) {
                        Log.d("MainActivity", "FCM token synced to server")
                    } else {
                        Log.w("MainActivity", "FCM token sync failed: ${response.code()}")
                    }
                } catch (e: Exception) {
                    // Expected to fail in demo mode or when server is down
                    Log.w("MainActivity", "FCM token sync failed (server unreachable): ${e.message}")
                }
            }
        }
    }

    private fun requestPermissions() {
        val missing = PermissionManager.getMissingPermissions(
            this, PermissionManager.getRequiredPermissions()
        )
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
        }
    }

    private fun startXmppService() {
        val intent = Intent(this, com.example.nchat.service.XmppConnectionService::class.java)
        startForegroundService(intent)
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
