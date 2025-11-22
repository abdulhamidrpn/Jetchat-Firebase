package com.pschat.pschatapp.presentation.screen.profile


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.repository.FriendshipRepository
import com.pschat.pschatapp.domain.repository.FriendshipStatus
import com.pschat.pschatapp.domain.repository.SettingsRepository
import com.pschat.pschatapp.domain.repository.UserProfileRepository
import com.pschat.pschatapp.presentation.activity.NavActivity
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userProfileRepository: UserProfileRepository,
    private val friendshipRepository: FriendshipRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val TAG = "ProfileViewModel"
    private val _uiState = MutableStateFlow(ProfileScreenState())
    val uiState: StateFlow<ProfileScreenState> = _uiState.asStateFlow()

    private val _effect = Channel<ProfileScreenEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        loadPendingRequestsCount()
    }


    private fun loadUserProfile() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val user = userProfileRepository.getCurrentUser()
                if (user != null) {
                    _uiState.update {
                        it.copy(
                            user = user,
                            displayName = user.displayName,
                            status = user.statusMessage ?: "",
                            photo = user.avatarUrl,
                            isLoading = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                    _effect.send(ProfileScreenEffect.ShowToast("Failed to load user profile"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading user profile", e)
                _uiState.update { it.copy(isLoading = false) }
                _effect.send(ProfileScreenEffect.ShowToast("Failed to load user profile: ${e.message}"))
            }
        }
    }

    private fun loadPendingRequestsCount() {
        viewModelScope.launch {
            try {
                friendshipRepository.getPendingFriendRequests().collectLatest { requests ->
                    _uiState.update { it.copy(pendingRequestsCount = requests.size) }
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun setUserId(newUserId: String?) {
        if (newUserId.isNullOrEmpty()) return
        _uiState.update { it.copy(userId = newUserId) }

        viewModelScope.launch {
            if (_uiState.value.isMe()) {
                /*Load my Profile*/
                loadUserProfile()
            } else {
                userProfileRepository.observeRemoteUser(newUserId).collect { newUser ->
                    _uiState.update {
                        it.copy(
                            user = newUser,
                            displayName = newUser?.displayName ?: "Unknown",
                            status = newUser?.statusMessage ?: "Hi i'm chilling",
                            twitter = "update soon",
                            photo = newUser?.avatarUrl,
                            isLoading = false,
                        )
                    }
                }
                checkFriendshipStatus(newUserId)
            }
        }


    }

    private fun checkFriendshipStatus(otherUserId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFriendship = true) }
            try {
                val currentUserId = settingsRepository.getUserId()
                val status = friendshipRepository.getFriendshipStatus(otherUserId) ?: FriendshipStatus.NOT_FRIENDS
                _uiState.update { it.copy(friendshipStatus = status, isLoadingFriendship = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingFriendship = false) }
                // Handle error
            }
        }
    }

    fun onEvent(event: ProfileScreenEvent) {
        when (event) {
            is ProfileScreenEvent.LoadProfile -> {

            }

            is ProfileScreenEvent.EditProfile -> {
                viewModelScope.launch {
                    _effect.send(ProfileScreenEffect.NavigateToEditProfile)
                }
            }

            is ProfileScreenEvent.RefreshFriends -> {
                val otherUserId = _uiState.value.userId
                if (otherUserId.isNotEmpty() && otherUserId != NavActivity.currentUser.userId) {
                    checkFriendshipStatus(otherUserId)
                }
            }

            is ProfileScreenEvent.OnSearchQueryChanged -> {
                // Handle search
            }

            is ProfileScreenEvent.OnFriendClicked -> {
                val friend = event.friend
                val newChat = Chat(
                    chatId = "chat_${friend.userId}",
                    members = listOf(
                        NavActivity.currentUser,
                        event.friend,
                    ),
                )

                viewModelScope.launch {
                    _effect.send(ProfileScreenEffect.NavigateToConversation(newChat))
                }
            }

            ProfileScreenEvent.OnBack ->
                viewModelScope.launch {
                    _effect.send(ProfileScreenEffect.NavigateBack)
                }

            ProfileScreenEvent.SendFriendRequest -> sendFriendRequest()
            ProfileScreenEvent.AcceptFriendRequest -> acceptFriendRequest()
            ProfileScreenEvent.DeclineFriendRequest -> declineFriendRequest()
            ProfileScreenEvent.CancelFriendRequest -> cancelFriendRequest()
            ProfileScreenEvent.RemoveFriend -> removeFriend()
            ProfileScreenEvent.ViewFriendRequests -> viewFriendRequests()
            ProfileScreenEvent.ViewFriendList -> viewFriendList()
        }
    }

    private fun sendFriendRequest() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoadingFriendship = true) }
                val otherUserId = _uiState.value.userId
                friendshipRepository.sendFriendRequest(otherUserId)
                _uiState.update {
                    it.copy(
                        friendshipStatus = FriendshipStatus.REQUEST_SENT,
                        isLoadingFriendship = false,
                    )
                }
                _effect.send(ProfileScreenEffect.ShowToast("Friend request sent"))
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingFriendship = false) }
                _effect.send(ProfileScreenEffect.ShowToast("Failed to send friend request"))
            }
        }
    }

    private fun acceptFriendRequest() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoadingFriendship = true) }
                val otherUserId = _uiState.value.userId
                friendshipRepository.respondToFriendRequest(otherUserId, true)
                _uiState.update {
                    it.copy(
                        friendshipStatus = FriendshipStatus.FRIENDS,
                        isLoadingFriendship = false,
                    )
                }
                _effect.send(ProfileScreenEffect.ShowToast("Friend request accepted"))
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingFriendship = false) }
                _effect.send(ProfileScreenEffect.ShowToast("Failed to accept friend request"))
            }
        }
    }

    private fun declineFriendRequest() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoadingFriendship = true) }
                val otherUserId = _uiState.value.userId
                friendshipRepository.respondToFriendRequest(otherUserId, false)
                _uiState.update {
                    it.copy(
                        friendshipStatus = FriendshipStatus.NOT_FRIENDS,
                        isLoadingFriendship = false,
                    )
                }
                _effect.send(ProfileScreenEffect.ShowToast("Friend request declined"))
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingFriendship = false) }
                _effect.send(ProfileScreenEffect.ShowToast("Failed to decline friend request"))
            }
        }
    }

    private fun cancelFriendRequest() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoadingFriendship = true) }
                val currentUserId = settingsRepository.getUserId()
                val otherUserId = _uiState.value.userId
                //friendshipRepository.cancelFriendRequest(currentUserId, otherUserId)
                _uiState.update {
                    it.copy(
                        friendshipStatus = FriendshipStatus.NOT_FRIENDS,
                        isLoadingFriendship = false,
                    )
                }
                _effect.send(ProfileScreenEffect.ShowToast("Friend request canceled"))
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingFriendship = false) }
                _effect.send(ProfileScreenEffect.ShowToast("Failed to cancel friend request"))
            }
        }
    }

    private fun removeFriend() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoadingFriendship = true) }
                val otherUserId = _uiState.value.userId
                friendshipRepository.removeFriend(otherUserId)
                _uiState.update {
                    it.copy(
                        friendshipStatus = FriendshipStatus.NOT_FRIENDS,
                        isLoadingFriendship = false,
                    )
                }
                _effect.send(ProfileScreenEffect.ShowToast("Friend removed"))
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingFriendship = false) }
                _effect.send(ProfileScreenEffect.ShowToast("Failed to remove friend"))
            }
        }
    }

    private fun viewFriendList() {
        viewModelScope.launch {
            _effect.send(ProfileScreenEffect.NavigateToFriendList)
        }
    }

    private fun viewFriendRequests() {
        viewModelScope.launch {
            _effect.send(ProfileScreenEffect.NavigateToFriendRequests)
        }
    }
}

