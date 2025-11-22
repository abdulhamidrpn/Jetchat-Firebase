package com.pschat.pschatapp.presentation.screen.settings

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

fun NavGraphBuilder.settingsRoute(
    navController: NavController
) {
    composable("settings") {
        SettingsScreen(
            onLogout = {},
            onBackClick = { navController.popBackStack() })
    }
}
