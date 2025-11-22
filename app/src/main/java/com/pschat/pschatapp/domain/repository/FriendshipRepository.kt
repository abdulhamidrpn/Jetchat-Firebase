package com.pschat.pschatapp.domain.repository

import com.pschat.pschatapp.domain.model.FriendRequest
import com.pschat.pschatapp.domain.model.FriendRequestStatus
import com.pschat.pschatapp.domain.model.Friendship
import com.pschat.pschatapp.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing friendships and friend requests
 */
interface FriendshipRepository {
    
    /**
     * Sends a friend request from the current user to another user
     * @param receiverId The ID of the user receiving the request
     * @return The created friend request
     */
    suspend fun sendFriendRequest(receiverId: String): FriendRequest
    
    /**
     * Responds to a friend request
     * @param requestId The ID of the friend request
     * @param accept Whether to accept or decline the request
     * @return The updated friend request
     */
    suspend fun respondToFriendRequest(requestId: String, accept: Boolean): FriendRequest
    
    /**
     * Gets all pending friend requests for the current user
     * @return Flow of pending friend requests
     */
    fun getPendingFriendRequests(): Flow<List<FriendRequest>>
    
    /**
     * Gets all friends of the current user
     * @return Flow of user's friends
     */
    fun getFriends(): Flow<List<User>>
    
    /**
     * Checks if two users are friends
     * @param userId1 First user ID
     * @param userId2 Second user ID
     * @return true if users are friends, false otherwise
     */
    suspend fun areFriends(userId1: String, userId2: String): Boolean
    
    /**
     * Gets the friendship status between the current user and another user
     * @param otherUserId The ID of the other user
     * @return The status of the friendship or null if no relationship exists
     */
    suspend fun getFriendshipStatus(otherUserId: String): FriendshipStatus?
    
    /**
     * Removes a friendship between the current user and another user
     * @param otherUserId The ID of the other user
     * @return true if successful, false otherwise
     */
    suspend fun removeFriend(otherUserId: String): Boolean
}

/**
 * Represents the status of a friendship between two users
 */
enum class FriendshipStatus {
    FRIENDS,
    REQUEST_SENT,
    REQUEST_RECEIVED,
    NONE,
    NOT_FRIENDS
}