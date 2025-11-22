package com.pschat.pschatapp.presentation.screen.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pschat.pschatapp.domain.model.FriendRequest
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.FriendshipRepository
import com.pschat.pschatapp.domain.repository.SettingsRepository
import com.pschat.pschatapp.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FriendRequestViewModel(
    private val friendshipRepository: FriendshipRepository,
    private val userProfileRepository: UserProfileRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FriendRequestState())
    val state: StateFlow<FriendRequestState> = _state.asStateFlow()

    init {
        loadFriendRequests()
    }

    private fun loadFriendRequests() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }
                val currentUserId = settingsRepository.getUserId()
                
                friendshipRepository.getPendingFriendRequests().collectLatest { requests ->
                    val requestsWithUsers = mutableListOf<FriendRequestWithUser>()
                    
                    for (request in requests) {
                        val senderId = request.senderId
                        val user = userProfileRepository.getLocalUserOnce(senderId)
                        if (user != null) {
                            requestsWithUsers.add(FriendRequestWithUser(request, user))
                        }
                    }
                    
                    _state.update { 
                        it.copy(
                            requests = requestsWithUsers,
                            isLoading = false,
                            error = null
                        ) 
                    }
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to load friend requests: ${e.message}"
                    ) 
                }
            }
        }
    }

    fun acceptRequest(requestId: String) {
        viewModelScope.launch {
            try {
                val request = state.value.requests.find { it.request.requestId == requestId }?.request
                if (request != null) {
                    val currentUserId = settingsRepository.getUserId()
                    friendshipRepository.respondToFriendRequest(request.senderId,  true)
                    
                    // Update the UI by removing the accepted request
                    _state.update { 
                        it.copy(
                            requests = it.requests.filter { req -> req.request.requestId != requestId }
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = "Failed to accept request: ${e.message}") }
            }
        }
    }

    fun declineRequest(requestId: String) {
        viewModelScope.launch {
            try {
                val request = state.value.requests.find { it.request.requestId == requestId }?.request
                if (request != null) {
                    val currentUserId = settingsRepository.getUserId()
                    friendshipRepository.respondToFriendRequest(request.senderId,  false)
                    
                    // Update the UI by removing the declined request
                    _state.update { 
                        it.copy(
                            requests = it.requests.filter { req -> req.request.requestId != requestId }
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = "Failed to decline request: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}

data class FriendRequestState(
    val requests: List<FriendRequestWithUser> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class FriendRequestWithUser(
    val request: FriendRequest,
    val user: User
)