package com.pschat.pschatapp.presentation.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onLogout: () -> Unit,
    onBackClick: () -> Unit,
    onThemeChange: () -> Unit = {},
    onLanguageChange: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    isDarkTheme: Boolean = false,
    isExpressiveDesign: Boolean = true,
    language: String = "English",
) {
    val state by viewModel.settingsState.collectAsState(initial = null)
    val snackBarHostState = remember { SnackbarHostState() }

    var showDialog by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }

    LaunchedEffect(key1 = true) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsContract.Effect.ShowSnackBar -> {
                    snackBarHostState.showSnackbar(effect.message)
                }

                is SettingsContract.Effect.ShowDialog -> {
                    dialogTitle = effect.title
                    dialogMessage = effect.message
                    showDialog = true
                }

                SettingsContract.Effect.NavigateToAuth -> {
                    // TODO: Implement navigation to auth screen
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Settings",
                        style = if (isExpressiveDesign)
                            MaterialTheme.typography.titleLarge.copy(
                                letterSpacing = 0.5.sp,
                            )
                        else
                            MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            "Back",
                            modifier = Modifier.size(if (isExpressiveDesign) 28.dp else 24.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isExpressiveDesign)
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                    else
                        MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { paddingValues ->
        state?.let { settings ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .background(
                        if (isExpressiveDesign)
                            MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                        else
                            MaterialTheme.colorScheme.background,
                    ),
            ) {
                SettingsGroup(
                    title = "Appearance",
                    isExpressiveDesign = isExpressiveDesign,
                    content = {
                        SwitchSettingItem(
                            title = "Dark Theme",
                            description = "Enable dark theme",
                            checked = isDarkTheme,
                            onCheckedChange = { onThemeChange() },
                            isExpressiveDesign = isExpressiveDesign,
                        )
                        SwitchSettingItem(
                            title = "Expressive Design",
                            description = "Enable Material 3 expressive design",
                            checked = isExpressiveDesign,
                            onCheckedChange = { viewModel.toggleExpressiveDesign() },
                            isExpressiveDesign = isExpressiveDesign,
                        )
                    },
                )
                SettingsGroup(
                    title = "Language",
                    isExpressiveDesign = isExpressiveDesign,
                    content = {
                        SettingItem(
                            title = "Language",
                            description = language,
                            onClick = { onLanguageChange() },
                            isExpressiveDesign = isExpressiveDesign,
                        )
                    },
                )
                SettingsGroup(
                    title = "Notifications",
                    isExpressiveDesign = isExpressiveDesign,
                    content = {
                        SwitchSettingItem(
                            title = "Messages",
                            description = "Receive notifications for new messages",
                            checked = settings.notifMessages,
                            onCheckedChange = { viewModel.onEvent(SettingsContract.Event.SetMessageNotifications(it)) },
                            isExpressiveDesign = isExpressiveDesign,
                        )
                        SwitchSettingItem(
                            title = "Mentions",
                            description = "Receive notifications when you are mentioned",
                            checked = settings.notifMentions,
                            onCheckedChange = { viewModel.onEvent(SettingsContract.Event.SetMentionNotifications(it)) },
                            isExpressiveDesign = isExpressiveDesign,
                        )
                    },
                )
                SettingsGroup(
                    title = "Account",
                    isExpressiveDesign = isExpressiveDesign,
                    content = {
                        SettingActionItem(
                            title = "Logout",
                            onClick = { onLogout() },
                            isExpressiveDesign = isExpressiveDesign,
                        )
                        SettingActionItem(
                            title = "Delete Account",
                            onClick = { onDeleteAccount() },
                            isExpressiveDesign = isExpressiveDesign,
                        )
                    },
                )
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(dialogTitle) },
                text = { Text(dialogMessage) },
                confirmButton = {
                    Button(onClick = { showDialog = false }) {
                        Text("OK")
                    }
                },
            )
        }
    }
}

@Composable
fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
    isExpressiveDesign: Boolean = false,
) {
    Column(
        modifier = Modifier
            .padding(vertical = if (isExpressiveDesign) 12.dp else 8.dp)
            .background(
                if (isExpressiveDesign)
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                else
                    MaterialTheme.colorScheme.background,
            ),
    ) {
        Text(
            text = title,
            style = if (isExpressiveDesign)
                MaterialTheme.typography.titleLarge.copy(
                    letterSpacing = 0.5.sp,
                )
            else
                MaterialTheme.typography.titleLarge,
            color = if (isExpressiveDesign)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = if (isExpressiveDesign) 20.dp else 16.dp,
            ),
        )
        Divider(
            color = if (isExpressiveDesign)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else
                MaterialTheme.colorScheme.outlineVariant,
        )
        content()
    }
}

@Composable
fun SwitchSettingItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isExpressiveDesign: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(
                horizontal = 16.dp,
                vertical = if (isExpressiveDesign) 18.dp else 16.dp,
            )
            .background(
                if (isExpressiveDesign && checked)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                else
                    androidx.compose.ui.graphics.Color.Transparent,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = if (isExpressiveDesign)
                    MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 0.25.sp,
                    )
                else
                    MaterialTheme.typography.titleMedium,
                color = if (isExpressiveDesign && checked)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = if (isExpressiveDesign)
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
fun SettingActionItem(
    title: String,
    onClick: () -> Unit,
    isExpressiveDesign: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = 16.dp,
                vertical = if (isExpressiveDesign) 18.dp else 16.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = if (isExpressiveDesign)
                MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 0.25.sp,
                )
            else
                MaterialTheme.typography.titleMedium,
            color = if (title.contains("Delete", ignoreCase = true) && isExpressiveDesign)
                MaterialTheme.colorScheme.error
            else if (isExpressiveDesign)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun SettingItem(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isExpressiveDesign: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = 16.dp,
                vertical = if (isExpressiveDesign) 18.dp else 16.dp,
            )
            .background(
                if (isExpressiveDesign)
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
                else
                    androidx.compose.ui.graphics.Color.Transparent,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = if (isExpressiveDesign)
                    MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 0.25.sp,
                    )
                else
                    MaterialTheme.typography.titleMedium,
                color = if (isExpressiveDesign)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = if (isExpressiveDesign)
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}