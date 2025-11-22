package com.pschat.pschatapp.domain.repository

import com.pschat.pschatapp.domain.model.Story
import kotlinx.coroutines.flow.Flow

interface StoryRepository {
    /**
     * Observe stories for a specific user
     * @param userId The user ID whose stories to observe
     * @return Flow of stories
     */
    fun observeStories(userId: String): Flow<List<Story>>
    
    /**
     * Observe stories from friends only
     * @return Flow of stories from friends
     */
    fun observeFriendsStories(): Flow<List<Story>>
    
    /**
     * Publish a new story
     * @param story The story to publish
     * @return Result indicating success or failure
     */
    suspend fun publishStory(story: Story): Result<Unit>
    
    /**
     * React to a story
     * @param storyId The ID of the story to react to
     * @param reaction The reaction to add
     * @return Result indicating success or failure
     */
    suspend fun reactToStory(storyId: String, reaction: String): Result<Unit>
}