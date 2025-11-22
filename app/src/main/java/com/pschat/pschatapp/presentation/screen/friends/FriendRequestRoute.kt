package com.pschat.pschatapp.presentation.screen.friends

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.koin.androidx.compose.koinViewModel

@Composable
fun FriendRequestRoute(
    onNavigateBack: () -> Unit,
    viewModel: FriendRequestViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    // Show error toast if needed
    state.error?.let { error ->
        LaunchedEffect(error) {
            // Show toast or snackbar with error
            viewModel.clearError()
        }
    }
    
    FriendRequestScreen(
        viewModel = viewModel,
        onNavigateBack = onNavigateBack
    )
}