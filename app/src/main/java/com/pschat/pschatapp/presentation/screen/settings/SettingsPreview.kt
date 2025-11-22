package com.pschat.pschatapp.presentation.screen.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pschat.pschatapp.theme.JetchatTheme

@Preview(name = "Light Theme - Standard Design")
@Composable
fun SettingsScreenPreviewLight() {
    JetchatTheme(isDarkTheme = false, isExpressiveDesign = false) {
        SettingsScreen(
            onBackClick = {},
            onThemeChange = {},
            onLanguageChange = {},
            onDeleteAccount = {},
            onLogout = {},
            isDarkTheme = false,
            isExpressiveDesign = false,
            language = "English"
        )
    }
}

@Preview(name = "Light Theme - Expressive Design")
@Composable
fun SettingsScreenPreviewLightExpressive() {
    JetchatTheme(isDarkTheme = false, isExpressiveDesign = true) {
        SettingsScreen(
            onBackClick = {},
            onThemeChange = {},
            onLanguageChange = {},
            onDeleteAccount = {},
            onLogout = {},
            isDarkTheme = false,
            isExpressiveDesign = true,
            language = "English"
        )
    }
}

@Preview(name = "Dark Theme - Standard Design")
@Composable
fun SettingsScreenPreviewDark() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = false) {
        SettingsScreen(
            onBackClick = {},
            onThemeChange = {},
            onLanguageChange = {},
            onDeleteAccount = {},
            onLogout = {},
            isDarkTheme = true,
            isExpressiveDesign = false,
            language = "English"
        )
    }
}

@Preview(name = "Dark Theme - Expressive Design")
@Composable
fun SettingsScreenPreviewDarkExpressive() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = true) {
        SettingsScreen(
            onBackClick = {},
            onThemeChange = {},
            onLanguageChange = {},
            onDeleteAccount = {},
            onLogout = {},
            isDarkTheme = true,
            isExpressiveDesign = true,
            language = "English"
        )
    }
}