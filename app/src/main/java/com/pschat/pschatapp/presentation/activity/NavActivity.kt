package com.pschat.pschatapp.presentation.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.presentation.navigation.JetchatNavHost
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * Main activity for the app.
 */

class NavActivity : ComponentActivity() {
    val TAG = "NavActivity"
    companion object {
        lateinit var currentUser: User
    }

    private val viewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 12+ splashscreen API
        installSplashScreen().apply {
            setKeepOnScreenCondition {
                // Keep splash visible until we know if user is logged in
                !viewModel.uiState.value.isAuthCheckDone
            }
        }


        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { _, insets -> insets }


        setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle()
            currentUser = uiState.value.currentUser ?: User()
            Log.d(TAG, "onCreate: currentUser $currentUser")

            JetchatNavHost(
                activityViewModel = viewModel,
            )

        }
    }

}

