package com.pschat.pschatapp.presentation.screen.conversation


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.pschat.pschatapp.data.mappings.toDomain
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.MessageRepository
import com.pschat.pschatapp.domain.repository.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class ConversationViewModel(
    private val messageRepository: MessageRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val TAG = "ConversationViewModel"
    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ConversationUiEffect>()
    val effect = _effect.receiveAsFlow()
    private var messageJob: Job? = null


    fun onEvent(event: ConversationUiEvent) {
        when (event) {
            is ConversationUiEvent.SendMessage -> {
                val textMessage = event.text?.trim()
                if (textMessage.isNullOrEmpty()) {
                    Log.w(TAG, "onEvent: Cannot send empty message")
                    return
                }
                val message = Message(
                    chatId = _uiState.value.chatRoomId,
                    senderId = _uiState.value.currentUser?.userId ?: "",
                    text = textMessage,
                    createdAt = System.currentTimeMillis(),
                )
                sendMessage(message)
            }

            is ConversationUiEvent.InitializeConversation -> {
                initializeConversation(event.chat, event.currentUser)
            }

            is ConversationUiEvent.Refresh -> {
                refreshConversation()
            }

            is ConversationUiEvent.ShowSnackBar -> viewModelScope.launch {
                _effect.send(ConversationUiEffect.ShowToast(event.message))
            }

            is ConversationUiEvent.ClearError -> {
                _uiState.update { it.copy(error = null) }
            }

            is ConversationUiEvent.NavigateBack -> {
                viewModelScope.launch {
                    _effect.send(ConversationUiEffect.NavigateBack)
                }
            }

            else -> {
                Log.d(TAG, "onEvent: Unhandled event: $event")
            }
        }
    }

    private fun initializeConversation(
        chat: Chat,
        currentUser: User,
    ) {
        val opponentUser = chat.otherUser
        val currentUser = chat.currentUser
        val chatModel = chat.copy(
            chatName = opponentUser?.displayName ?: "",
            chatImageUrl = opponentUser?.avatarUrl
        )

        // Create paged messages flow for this specific chat
        val messagesFlow = createPagedMessagesFlow(chatModel.chatId)

        _uiState.update {
            it.copy(
                chatModel = chatModel,
                opponentUser = opponentUser,
                currentUser = currentUser,
                chatRoomId = chat.chatId,
                chatName = opponentUser?.displayName ?: chat.chatName,
                chatStatus = opponentUser?.presence?.state?.name ?: "offline",
                chatDisplayImage = opponentUser?.avatarUrl ?: chat.chatImageUrl ?: "",
                messages = messagesFlow,
                isLoading = false,
            )
        }

        // Load messages and start listeners
        //loadMessagesFromFirebase(chatModel.chatId)
        //onChatOpened(chatModel.chatId, currentUser.userId)

        Log.d(
            TAG,
            "initializeConversation: Initialized chat " +
                    "\nChat : $chat" +
                    "\ncurrentUser $currentUser" +
                    "\nOpponentUser $opponentUser",
        )
    }

    private fun createPagedMessagesFlow(chatId: String): Flow<PagingData<Message>> {
        return messageRepository.observePagedMessages(chatId, pageSize = 10)
            .map { pagingData ->
                pagingData.map { entity ->
                    entity.toDomain()
                }
            }
            .cachedIn(viewModelScope)
    }

    private fun sendMessage(message: Message) {
        val currentState = _uiState.value

        if (!currentState.canSendMessages) {
            Log.w(TAG, "sendMessage: Cannot send message - chat not initialized")
            return
        }

        viewModelScope.launch {
            try {
                val chat = currentState.chatModel?.copy(lastMessage = message)

                Log.d(TAG, "sendMessage: Sending message: $chat")

                // Send message - this will automatically update the paged data source
                chat?.let { messageRepository.sendMessage(chat = it) }

                // Optional: Update UI state to show sending indicator
                _uiState.update { it.copy(hasNewMessages = true) }

            } catch (e: Exception) {
                Log.e(TAG, "sendMessage: Error sending message", e)
                _effect.send(ConversationUiEffect.ShowToast("Failed to send message: ${e.message}"))
            }
        }
    }

    private fun loadMessagesFromFirebase(chatId: String) {
        if (chatId.isEmpty()) {
            Log.w(TAG, "loadMessagesFromFirebase: chatId is empty")
            return
        }

        messageJob?.cancel() // cancel old observer if switching chats
        messageJob = viewModelScope.launch {
            try {
                // Start real-time listener for new messages
                messageRepository.startChatListenerOnline(chatId)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null,
                    )
                }

                Log.d(TAG, "loadMessagesFromFirebase: Started listening for chat $chatId")

                // Observe opponent typing status
                val currentUserId = _uiState.value.currentUser?.userId ?: return@launch
                val opponentId = _uiState.value.chatModel?.otherUser?.userId ?: return@launch
                messageRepository.startChatListenerOnline(chatId)
                // Observe opponent typing
                messageRepository.observeTyping(chatId, opponentId).collect {
                    Log.d(TAG, "loadMessagesFromFirebase: Typing opponent")
                }
                viewModelScope.launch {
                    messageRepository.observeTyping(chatId, opponentId).collect { isTyping ->
                        _uiState.update { it.copy(isTyping = isTyping) }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "loadMessagesFromFirebase: Error loading messages", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message,
                    )
                }
            }
        }
    }

    private fun refreshConversation() {
        val currentState = _uiState.value
        if (currentState.chatRoomId.isNotEmpty()) {
            _uiState.update { it.copy(isLoading = true) }
            loadMessagesFromFirebase(currentState.chatRoomId)
        }
    }

    fun loadOpponentProfileFromFirebase(userId: String) {
        viewModelScope.launch {
            try {
                // TODO: Implement profile loading
                Log.d(TAG, "loadOpponentProfileFromFirebase: Load Profile for $userId")

                // Example: Update opponent's online status
                // val profile = profileRepository.getUserProfile(userId)
                // _uiState.update { it.copy(isOpponentOnline = profile.isOnline) }

            } catch (e: Exception) {
                Log.e(TAG, "loadOpponentProfileFromFirebase: Error loading profile", e)
            }
        }
    }

    fun updateOpponentOnlineStatus(isOnline: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isOpponentOnline = isOnline,
                chatStatus = if (isOnline) "online" else "offline",
            )
        }
    }

    fun updateTypingStatus(isTyping: Boolean) {
        _uiState.update { it.copy(isTyping = isTyping) }

        // TODO: Send typing indicator to server
        viewModelScope.launch {
            try {
                // typingRepository.updateTypingStatus(chatId, isTyping)
                Log.d(TAG, "updateTypingStatus: $isTyping")
                val chatId = _uiState.value.chatRoomId
                val userId = _uiState.value.currentUser?.userId ?: return@launch
                messageRepository.setTyping(chatId, userId, isTyping)
            } catch (e: Exception) {
                Log.e(TAG, "updateTypingStatus: Error updating typing status", e)
                _effect.send(ConversationUiEffect.ShowToast("Failed to update typing status"))
            }
        }
    }

    fun blockFriendToFirebase(userId: String) {
        viewModelScope.launch {
            try {
                // TODO: Implement user blocking
                Log.d(TAG, "blockFriendToFirebase: Block user $userId")
                _effect.send(ConversationUiEffect.ShowToast("User blocked"))

            } catch (e: Exception) {
                Log.e(TAG, "blockFriendToFirebase: Error blocking user", e)
                _effect.send(ConversationUiEffect.ShowToast("Failed to block user"))
            }
        }
    }

    fun retryFailedMessage(messageId: String) {
        viewModelScope.launch {
            try {
                // TODO: Implement message retry logic
                Log.d(TAG, "retryFailedMessage: Retrying message $messageId")

            } catch (e: Exception) {
                Log.e(TAG, "retryFailedMessage: Error retrying message", e)
            }
        }
    }

    fun clearToast() {
        // Toast clearing is handled by the effect channel
        Log.d(TAG, "clearToast: Toast cleared")
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                Log.d("TAG", "observeSettings: CurrentUserId ${settings.userId}")
                _uiState.value = _uiState.value.copy(
                    currentUser = User(
                        userId = settings.userId,
                        displayName = settings.displayName,
                    ),
                )
            }
        }
    }

    fun onChatOpened(chatId: String, currentUserId: String) {
        viewModelScope.launch {
            messageRepository.markChatMessagesAsRead(chatId, currentUserId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        messageJob?.cancel()
        val chatId = _uiState.value.chatRoomId
        Log.d(TAG, "onCleared: Stopped listeners for chat $chatId")
    }

}