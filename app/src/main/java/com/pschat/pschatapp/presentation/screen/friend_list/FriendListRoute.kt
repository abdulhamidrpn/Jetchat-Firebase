package com.pschat.pschatapp.presentation.screen.friend_list

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pschat.pschatapp.domain.model.Chat
import org.koin.androidx.compose.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendListRoute(
    viewModel: FriendListViewModel = koinViewModel(),
    onNavigateToConversation: (Chat) -> Unit,
    onBack: () -> Unit,
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is FriendListEffect.ShowToast -> {
                    // TODO: Show toast
                }

                is FriendListEffect.NavigateToConversation -> {
                    onNavigateToConversation(effect.chat)
                }

                is FriendListEffect.NavigateBack -> {
                    onBack()
                }
            }
        }
    }

    FriendListScreen(
        uiState,
        onEvent = viewModel::onEvent,
    )
}