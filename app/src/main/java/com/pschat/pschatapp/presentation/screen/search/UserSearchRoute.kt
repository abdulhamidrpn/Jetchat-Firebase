package com.pschat.pschatapp.presentation.screen.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import org.koin.androidx.compose.koinViewModel

@Composable
fun UserSearchRoute(
    onBack: () -> Unit,
    onNavigateToProfile: (String) -> Unit,
    viewModel: UserSearchViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Show error dialog if there's an error
    state.error?.let { error ->
        ErrorDialog(
            message = error,
            onDismiss = { 
                viewModel.clearError()
            }
        )
    }
    
    UserSearchScreen(
        state = state,
        onBack = onBack,
        onUserClick = onNavigateToProfile,
        onSearch = viewModel::searchUsers
    )
}