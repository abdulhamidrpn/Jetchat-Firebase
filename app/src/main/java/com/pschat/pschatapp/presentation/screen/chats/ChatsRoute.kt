package com.pschat.pschatapp.presentation.screen.chats

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.presentation.activity.MainUIState
import org.koin.androidx.compose.koinViewModel

@Composable
fun ChatsRoute(
    viewModel: ChatsViewModel = koinViewModel(),
    onNavigateToConversation: (Chat) -> Unit,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToFriendList: () -> Unit,
    onNavigateToUserSearch: () -> Unit,
    openDrawer: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Listen for effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ChatsEffect.OpenDrawer -> openDrawer()
                is ChatsEffect.NavigateToProfile -> onNavigateToProfile(effect.userId)
                is ChatsEffect.NavigateToFriendList -> onNavigateToFriendList()
                is ChatsEffect.NavigateToUserSearch -> onNavigateToUserSearch()
                is ChatsEffect.NavigateToConversation -> onNavigateToConversation(effect.chatSummary)
                is ChatsEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    ChatsScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}