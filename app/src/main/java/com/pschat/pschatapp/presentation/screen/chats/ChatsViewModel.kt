package com.pschat.pschatapp.presentation.screen.chats

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.pschat.pschatapp.data.mappings.toDomain
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.repository.ChatsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatsViewModel(
    private val chatsRepository: ChatsRepository,
) : ViewModel() {
    val TAG = "ChatsViewModel"

    private val _uiState = MutableStateFlow(ChatsUiState())
    val uiState: StateFlow<ChatsUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ChatsEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        onEvent(ChatsEvent.LoadChats) // auto-load chats when VM starts
        initializeChats()
    }

    fun onEvent(event: ChatsEvent) {
        when (event) {
            is ChatsEvent.LoadChats -> loadChats()
            is ChatsEvent.RefreshChats -> refreshChats()
            is ChatsEvent.OnSearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
            }

            is ChatsEvent.OnNewChatClicked -> {
                viewModelScope.launch {
                    _effect.send(ChatsEffect.NavigateToFriendList)
                }
            }

            is ChatsEvent.OnProfileClicked -> {
                viewModelScope.launch {
                    _effect.send(ChatsEffect.NavigateToProfile(event.userId))
                }
            }

            is ChatsEvent.OnChatClicked -> {
                viewModelScope.launch {
                    _effect.send(ChatsEffect.NavigateToConversation(event.chat))
                }
            }

            is ChatsEvent.OnNavIconClicked -> {
                viewModelScope.launch {
                    _effect.send(ChatsEffect.OpenDrawer)
                }
            }

            is ChatsEvent.OnFriendListClicked -> {
                viewModelScope.launch {
                    _effect.send(ChatsEffect.NavigateToFriendList)
                }
            }
            is ChatsEvent.OnUserSearchClicked -> {
                viewModelScope.launch {
                    _effect.send(ChatsEffect.NavigateToUserSearch)
                }
            }
        }
    }

    private fun initializeChats() {
        Log.d(TAG, "initializeChats: CurrentUserId ${chatsRepository.currentUserId}")
        //chatsRepository.startChatObserverOnline(chatsRepository.currentUserId)
    }

    private fun loadChats() {
        // Create paged messages flow for this specific chat
        viewModelScope.launch {
            val chatsFlow = createPagedChatSummaryFlow()
            _uiState.update {
                it.copy(
                    chats = chatsFlow,
                    isLoading = false,
                    error = null,
                )
            }
        }
    }

    private fun refreshChats() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
//                chatRepository.refreshChats()
                delay(2000)
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }


    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun createPagedChatSummaryFlow(): Flow<PagingData<Chat>> {
        return _uiState
            .map { it.searchQuery }
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                Log.d(TAG, "createPagedChatSummaryFlow: query $query")
                chatsRepository.observeChats(pageSize = 20)
            }
            .map { pagingData -> pagingData.map { it.toDomain() } }
            .cachedIn(viewModelScope)
    }
}