package com.pschat.pschatapp.presentation.screen.conversation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.presentation.activity.MainUIState
import com.pschat.pschatapp.theme.JetchatTheme

@Composable
fun ConversationRoute(
    chat: Chat,
    conversationViewModel: ConversationViewModel,
    mainUIState: MainUIState,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToBack: () -> Unit,
) {
    val uiState by conversationViewModel.uiState.collectAsStateWithLifecycle()

    // Initialize conversation when chatModel changes
    LaunchedEffect(chat) {
        conversationViewModel.onEvent(
            ConversationUiEvent.InitializeConversation(
                chat = chat,
                currentUser = mainUIState.currentUser ?: User(),
            ),
        )
    }

    // Handle effects
    LaunchedEffect(Unit) {
        conversationViewModel.effect.collect { effect ->
            when (effect) {
                is ConversationUiEffect.ShowToast -> {
                    // Show toast
                }

                is ConversationUiEffect.NavigateToProfile -> {
                    onNavigateToProfile(effect.userId)
                }

                is ConversationUiEffect.NavigateBack -> {
                    onNavigateToBack()
                }

                else -> {}
                // Handle other effects...
            }
        }
    }
    JetchatTheme {
        ConversationContent(
            uiState = uiState,
            onEvent = conversationViewModel::onEvent,
        )
    }
}
