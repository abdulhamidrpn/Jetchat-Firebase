package com.pschat.pschatapp.presentation.screen.friend_list

import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.User

sealed class FriendListEffect {
    data class ShowToast(val message: String) : FriendListEffect()
    data class NavigateToConversation(val chat: Chat) : FriendListEffect()
    data object NavigateBack : FriendListEffect()
}

data class FriendListUiState(
    val isLoading: Boolean = false,
    val friends: List<User> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<User> = emptyList(),
    val requestStatus: String? = null,
    val error: String? = null,
)

sealed class FriendListEvent {
    object OnBack : FriendListEvent()
    object LoadFriends : FriendListEvent()
    data class OnSearchQueryChanged(val query: String) : FriendListEvent()
    data class OnFriendClicked(val friend: User) : FriendListEvent()
    data class SendFriendRequest(val toUserId: String) : FriendListEvent()
    data class AcceptFriendRequest(val fromUserId: String) : FriendListEvent()
    data class SearchFriends(val query: String) : FriendListEvent()
    object RefreshFriends : FriendListEvent()
}