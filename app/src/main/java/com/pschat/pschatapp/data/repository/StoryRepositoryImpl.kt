package com.pschat.pschatapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pschat.pschatapp.data.remote.dto.StoryDto
import com.pschat.pschatapp.domain.model.Story
import com.pschat.pschatapp.domain.model.StoryType
import com.pschat.pschatapp.domain.repository.FriendshipRepository
import com.pschat.pschatapp.domain.repository.SettingsRepository
import com.pschat.pschatapp.domain.repository.StoryRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StoryRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val friendshipRepository: FriendshipRepository,
    private val settingsRepository: SettingsRepository
) : StoryRepository {

    private fun userStoriesCollection(userId: String) =
        firestore.collection("users").document(userId).collection("stories")

    override fun observeStories(userId: String): Flow<List<Story>> = callbackFlow {
        val reg = userStoriesCollection(userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    doc.toObject(StoryDto::class.java)?.let { dto ->
                        Story(
                            storyId = dto.storyId,
                            ownerUserId = userId,
                            mediaUrl = dto.mediaUrl,
                            type = when (dto.type.lowercase()) {
                                "video" -> StoryType.Video
                                "text" -> StoryType.Text
                                else -> StoryType.Image
                            },
                            caption = dto.caption,
                            createdAtEpochMs = dto.createdAt,
                            expiresAtEpochMs = dto.expiresAt,
                            reactionsByUserId = emptyMap(),
                            views = dto.views,
                        )
                    }
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }
    
    override suspend fun publishStory(story: Story): Result<Unit> = runCatching {
        val dto = StoryDto(
            storyId = story.storyId,
            mediaUrl = story.mediaUrl,
            type = when (story.type) {
                StoryType.Video -> "video"
                StoryType.Text -> "text"
                else -> "image"
            },
            caption = story.caption,
            createdAt = story.createdAtEpochMs,
            expiresAt = story.expiresAtEpochMs,
            views = story.views,
        )
        userStoriesCollection(story.ownerUserId).document(story.storyId)
            .set(dto.toMap()).await()
    }
    
    override suspend fun reactToStory(storyId: String, reaction: String): Result<Unit> = runCatching {
        // First, we need to find which user owns this story
        val currentUserId = getCurrentUserId() 
        
        // Find the story document
        val storyQuery = firestore.collectionGroup("stories")
            .whereEqualTo("storyId", storyId)
            .get()
            .await()
        
        if (storyQuery.documents.isEmpty()) {
            throw Exception("Story not found")
        }
        
        val storyDoc = storyQuery.documents.first()
        val ownerUserId = storyDoc.reference.parent.parent?.id
            ?: throw Exception("Could not determine story owner")
        
        // Update the reactions map
        userStoriesCollection(ownerUserId)
            .document(storyId)
            .update("reactions.$currentUserId", reaction)
            .await()
    }
    
    private fun getCurrentUserId(): String {
        return settingsRepository.getUserId()
    }
    
    override fun observeFriendsStories(): Flow<List<Story>> = callbackFlow {
        val currentUserId = getCurrentUserId()
        
        // Get friends list
        friendshipRepository.getFriends().collect { friends ->
            val allStories = mutableListOf<Story>()
            
            // For each friend, get their stories
            friends.forEach { friend ->
                try {
                    val friendStories = userStoriesCollection(friend.userId)
                        .whereGreaterThan("expiresAt", System.currentTimeMillis())
                        .orderBy("expiresAt", Query.Direction.ASCENDING)
                        .get()
                        .await()
                        
                    val stories = friendStories.documents.mapNotNull { doc ->
                        doc.toObject(StoryDto::class.java)?.let { dto ->
                            Story(
                                storyId = dto.storyId,
                                ownerUserId = friend.userId,
                                mediaUrl = dto.mediaUrl,
                                type = when (dto.type.lowercase()) {
                                    "video" -> StoryType.Video
                                    "text" -> StoryType.Text
                                    else -> StoryType.Image
                                },
                                caption = dto.caption,
                                createdAtEpochMs = dto.createdAt,
                                expiresAtEpochMs = dto.expiresAt,
                                reactionsByUserId = dto.reactions,
                                views = dto.views
                            )
                        }
                    }
                    
                    allStories.addAll(stories)
                } catch (e: Exception) {
                    // Log error but continue with other friends
                    e.printStackTrace()
                }
            }
            
            // Sort all stories by creation time (newest first)
            allStories.sortByDescending { it.createdAtEpochMs }
            trySend(allStories)
        }
        
        awaitClose { }
    }
}


