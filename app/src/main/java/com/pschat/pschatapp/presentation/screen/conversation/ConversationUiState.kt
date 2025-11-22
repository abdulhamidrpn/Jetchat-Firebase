package com.pschat.pschatapp.presentation.screen.conversation

import androidx.paging.PagingData
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.User
import kotlinx.coroutines.flow.Flow

sealed class ConversationUiEffect {
    data class ShowToast(val message: String) : ConversationUiEffect()
    data class NavigateToProfile(val userId: String) : ConversationUiEffect()
    data object NavigateBack : ConversationUiEffect()
    data object ShowImagePicker : ConversationUiEffect()
    data class ShowConfirmDialog(val title: String, val message: String) : ConversationUiEffect()
    object ScrollToBottom : ConversationUiEffect()
    object HideKeyboard : ConversationUiEffect()
}

sealed class ConversationUiEvent {

    data class InitializeConversation(
        val chat: Chat,
        val currentUser: User,
    ) : ConversationUiEvent()

    data class SendMessage(val text: String?) : ConversationUiEvent()
    data class FetchMessage(val chatRoomId: String) : ConversationUiEvent()
    data class UpdateOpponentChat(val chatId: String, val user: User) : ConversationUiEvent() // Backward compatibility
    data class UpdateTypingStatus(val isTyping: Boolean) : ConversationUiEvent()
    data object MarkMessagesAsRead : ConversationUiEvent()
    data class RetryFailedMessage(val messageId: String) : ConversationUiEvent()
    data class BlockUser(val userId: String) : ConversationUiEvent()
    data class ShowSnackBar(val message: String) : ConversationUiEvent()
    object Refresh : ConversationUiEvent()
    object ClearError : ConversationUiEvent()
    object ClearToast : ConversationUiEvent()
    data object NavigateBack : ConversationUiEvent()

    // Profile related events
    object EditUserProfile : ConversationUiEvent()
    object UploadPicture : ConversationUiEvent()
    object SetUserStatusAndSignOut : ConversationUiEvent()
}

// Updated ConversationUiState to include messages
data class ConversationUiState(
    val chatName: String = "Chat Title",
    val chatStatus: String = "2 members",
    val chatDisplayImage: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val chatRoomId: String = "",
    val currentUser: User? = null,
    val opponentUser: User? = null,
    val messages: Flow<PagingData<Message>>? = null,
    val chatModel: Chat? = null,
    val isOpponentOnline: Boolean = false,
    val isTyping: Boolean = false,
    val opponentTyping: Boolean = false,
    val hasNewMessages: Boolean = false,
    val unreadCount: Int = 0,
) {
    // Helper properties for UI
    val showOnlineIndicator = isOpponentOnline
    val conversationTitle = opponentUser?.displayName ?: chatName
    val isInitialized = chatRoomId.isNotEmpty() && currentUser != null
    val canSendMessages = isInitialized && !isLoading
}