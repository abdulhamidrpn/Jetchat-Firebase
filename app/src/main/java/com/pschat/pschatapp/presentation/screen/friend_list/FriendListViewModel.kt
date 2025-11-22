package com.pschat.pschatapp.presentation.screen.friend_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.repository.ChatsRepository
import com.pschat.pschatapp.domain.repository.MainRepository
import com.pschat.pschatapp.presentation.activity.MainViewModel
import com.pschat.pschatapp.presentation.activity.NavActivity
import com.pschat.pschatapp.presentation.screen.friend_list.FriendListEffect.NavigateBack
import com.pschat.pschatapp.presentation.screen.friend_list.FriendListEffect.NavigateToConversation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FriendListViewModel(
    private val mainRepository: MainRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendListUiState())
    val uiState: StateFlow<FriendListUiState> = _uiState.asStateFlow()

    private val _effect = Channel<FriendListEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        onEvent(FriendListEvent.LoadFriends)
    }

    fun onEvent(event: FriendListEvent) {
        when (event) {
            is FriendListEvent.LoadFriends -> loadFriends()
            is FriendListEvent.RefreshFriends -> refreshFriends()
            is FriendListEvent.OnSearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                filterFriends(event.query)
            }
            is FriendListEvent.SearchFriends -> searchFriendsRemote(event.query)
            is FriendListEvent.SendFriendRequest -> sendFriendRequest(event.toUserId)
            is FriendListEvent.AcceptFriendRequest -> acceptFriendRequest(event.fromUserId)

            is FriendListEvent.OnFriendClicked -> {
                val friend = event.friend
                val newChat = Chat(
                    chatId = "chat_${friend.userId}",
                    members = listOf(
                        NavActivity.currentUser,
                        event.friend,
                    )
                )

                viewModelScope.launch {
                    _effect.send(NavigateToConversation(newChat))
                }
            }

            FriendListEvent.OnBack ->
                viewModelScope.launch {
                    _effect.send(NavigateBack)
                }
        }
    }

    private fun loadFriends() {
        viewModelScope.launch {
            mainRepository.getFriendList()
                .onStart { _uiState.update { it.copy(isLoading = true) } }
                .catch { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
                .collect { friends ->
                    _uiState.update { it.copy(friends = friends, isLoading = false, error = null) }
                }
        }
    }

    private fun refreshFriends() {
        // Implement refresh logic if needed, e.g., force fetch from remote
        loadFriends()
    }

    private fun filterFriends(query: String) {
        val allFriends = _uiState.value.friends
        if (query.isBlank()) {
            _uiState.update { it.copy(friends = allFriends) }
        } else {
            _uiState.update { state ->
                state.copy(
                    friends = allFriends.filter {
                        it.displayName.contains(query, ignoreCase = true) ||
                                it.userId.contains(query, ignoreCase = true) // Assuming userId can be email
                    },
                )
            }
        }
    }

    private fun searchFriendsRemote(query: String) {
        viewModelScope.launch {
            try {
                val repo = mainRepository as? com.pschat.pschatapp.data.repository.MainRepositoryImpl
                val result = repo?.searchUsers(query).orEmpty()
                _uiState.update { it.copy(searchResults = result, error = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun sendFriendRequest(toUserId: String) {
        viewModelScope.launch {
            try {
                val me = NavActivity.currentUser.userId
                val repo = mainRepository as? com.pschat.pschatapp.data.repository.MainRepositoryImpl
                repo?.sendFriendRequest(me, toUserId)
                _uiState.update { it.copy(requestStatus = "Request sent") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun acceptFriendRequest(fromUserId: String) {
        viewModelScope.launch {
            try {
                val me = NavActivity.currentUser.userId
                val repo = mainRepository as? com.pschat.pschatapp.data.repository.MainRepositoryImpl
                repo?.acceptFriendRequest(fromUserId, me)
                _uiState.update { it.copy(requestStatus = "Request accepted") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
