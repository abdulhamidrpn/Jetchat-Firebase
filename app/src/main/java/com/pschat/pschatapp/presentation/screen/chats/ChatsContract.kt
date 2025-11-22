package com.pschat.pschatapp.presentation.screen.chats

import androidx.paging.PagingData
import com.pschat.pschatapp.domain.model.Chat
import kotlinx.coroutines.flow.Flow

// --------------------
// STATE
// --------------------
data class ChatsUiState(
    val searchQuery: String = "",
    val searchChats: List<Chat> = emptyList(),
    val chats: Flow<PagingData<Chat>>? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

// --------------------
// EVENT (User Intents)
// --------------------
sealed class ChatsEvent {
    object LoadChats : ChatsEvent()
    object OnNewChatClicked : ChatsEvent()
    data class OnSearchQueryChanged(val query: String) : ChatsEvent()
    data class OnChatClicked(val chat: Chat) : ChatsEvent()

    data class OnProfileClicked(val userId: String) : ChatsEvent()

    object OnNavIconClicked : ChatsEvent()
    object RefreshChats : ChatsEvent()
    object OnFriendListClicked : ChatsEvent()
    object OnUserSearchClicked : ChatsEvent()
}

// ...

sealed class ChatsEffect {
    data object OpenDrawer : ChatsEffect()
    data object NavigateToFriendList : ChatsEffect()
    data object NavigateToUserSearch : ChatsEffect()
    data class NavigateToProfile(val userId: String) : ChatsEffect()
    data class NavigateToConversation(val chatSummary: Chat) : ChatsEffect()
    data class ShowToast(val message: String) : ChatsEffect()
}
