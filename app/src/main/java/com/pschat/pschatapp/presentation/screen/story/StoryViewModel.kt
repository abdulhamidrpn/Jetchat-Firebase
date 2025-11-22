package com.pschat.pschatapp.presentation.screen.story


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pschat.pschatapp.domain.model.Story
import com.pschat.pschatapp.domain.model.StoryType
import com.pschat.pschatapp.domain.repository.SettingsRepository
import com.pschat.pschatapp.domain.repository.StoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class StoryDraft(
    val mediaUrl: String? = null,
    val caption: String? = null,
    val type: StoryType = StoryType.Image,
)

data class StoryUiState(
    val myStories: List<Story> = emptyList(),
    val friendsStories: List<Story> = emptyList(),
)

class StoryViewModel(
    private val storyRepository: StoryRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoryUiState())
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    init {
        val userId = settingsRepository.getUserId()
        // Observe current user's stories
        viewModelScope.launch {
            storyRepository.observeStories(userId).collect { list ->
                _uiState.update { it.copy(myStories = list) }
            }
        }
        
        // Observe friends' stories with privacy controls
        viewModelScope.launch {
            storyRepository.observeFriendsStories().collect { list ->
                _uiState.update { it.copy(friendsStories = list) }
            }
        }
    }

    fun onPublish(draft: StoryDraft) {
        val userId = settingsRepository.getUserId()
        val story = Story(
            storyId = UUID.randomUUID().toString(),
            ownerUserId = userId,
            mediaUrl = draft.mediaUrl ?: "",
            type = draft.type,
            caption = draft.caption,
            createdAtEpochMs = System.currentTimeMillis(),
            expiresAtEpochMs = System.currentTimeMillis() + 24 * 60 * 60 * 1000,
        )
        viewModelScope.launch {
            storyRepository.publishStory(story)
        }
    }
    
    fun onReactToStory(storyId: String, reaction: String) {
        viewModelScope.launch {
            storyRepository.reactToStory(storyId, reaction)
        }
    }
}


