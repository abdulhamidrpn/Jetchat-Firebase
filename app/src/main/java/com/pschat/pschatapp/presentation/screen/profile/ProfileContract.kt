package com.pschat.pschatapp.presentation.screen.profile

import androidx.compose.runtime.Immutable
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.FriendshipStatus
import com.pschat.pschatapp.presentation.activity.NavActivity

sealed class ProfileScreenEffect {
    data class ShowToast(val message: String) : ProfileScreenEffect()
    data class NavigateToConversation(val chat: Chat) : ProfileScreenEffect()
    data object NavigateBack : ProfileScreenEffect()
    data object NavigateToFriendList : ProfileScreenEffect()
    data object NavigateToFriendRequests : ProfileScreenEffect()
    data object NavigateToEditProfile : ProfileScreenEffect()
}


@Immutable
data class ProfileScreenState(
    val userId: String = "",
    val user: User? = null,
    val photo: String? = null,
    val status: String = "",
    val displayName: String = "",
    val position: String = "",
    val twitter: String = "",
    val timeZone: String? = null, // Null if me
    val commonChannels: String? = null, // Null if me
    val friendshipStatus: FriendshipStatus = FriendshipStatus.NOT_FRIENDS,
    val pendingRequestsCount: Int = 0,
    val isLoadingFriendship: Boolean = false,
    val isLoading: Boolean = false,
) {
    fun isMe() = userId == NavActivity.currentUser.userId
}


sealed class ProfileScreenEvent {
    object OnBack : ProfileScreenEvent()
    object LoadProfile : ProfileScreenEvent()
    object EditProfile : ProfileScreenEvent()
    data class OnSearchQueryChanged(val query: String) : ProfileScreenEvent()
    data class OnFriendClicked(val friend: User) : ProfileScreenEvent()
    object RefreshFriends : ProfileScreenEvent()
    object SendFriendRequest : ProfileScreenEvent()
    object AcceptFriendRequest : ProfileScreenEvent()
    object DeclineFriendRequest : ProfileScreenEvent()
    object CancelFriendRequest : ProfileScreenEvent()
    object RemoveFriend : ProfileScreenEvent()
    object ViewFriendRequests : ProfileScreenEvent()
    object ViewFriendList : ProfileScreenEvent()
}