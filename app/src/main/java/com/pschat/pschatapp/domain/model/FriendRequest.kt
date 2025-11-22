package com.pschat.pschatapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Represents the status of a friend request
 */
enum class FriendRequestStatus {
    PENDING,
    ACCEPTED,
    DECLINED
}

/**
 * Represents a friend request between users
 */
@Parcelize
data class FriendRequest(
    val requestId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val status: FriendRequestStatus = FriendRequestStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
): Parcelable {
    fun toMap(): Map<String, Any?> = mapOf(
        "requestId" to requestId,
        "senderId" to senderId,
        "receiverId" to receiverId,
        "status" to status.name,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )
}

/**
 * Represents a friendship between two users
 */
@Parcelize
data class Friendship(
    val friendshipId: String = "",
    val userId1: String = "",
    val userId2: String = "",
    val createdAt: Long = System.currentTimeMillis()
): Parcelable {
    fun toMap(): Map<String, Any?> = mapOf(
        "friendshipId" to friendshipId,
        "userId1" to userId1,
        "userId2" to userId2,
        "createdAt" to createdAt
    )
    
    /**
     * Checks if the given userId is part of this friendship
     */
    fun containsUser(userId: String): Boolean {
        return userId1 == userId || userId2 == userId
    }
    
    /**
     * Gets the other user's ID in the friendship
     */
    fun getOtherUserId(userId: String): String? {
        return when (userId) {
            userId1 -> userId2
            userId2 -> userId1
            else -> null
        }
    }
}