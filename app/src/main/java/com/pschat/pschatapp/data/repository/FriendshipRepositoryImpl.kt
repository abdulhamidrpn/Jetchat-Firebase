package com.pschat.pschatapp.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pschat.pschatapp.data.remote.FirebaseRemoteSource
import com.pschat.pschatapp.domain.model.FriendRequest
import com.pschat.pschatapp.domain.model.FriendRequestStatus
import com.pschat.pschatapp.domain.model.Friendship
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.FriendshipRepository
import com.pschat.pschatapp.domain.repository.FriendshipStatus
import com.pschat.pschatapp.domain.repository.SettingsRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FriendshipRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val settingsRepository: SettingsRepository,
    private val firebaseRemoteSource: FirebaseRemoteSource
) : FriendshipRepository {

    val TAG = "FriendshipRepositoryImpl"
    private val friendRequestsCollection = firestore.collection("friendRequests")
    private val friendshipsCollection = firestore.collection("friendships")
    private val usersCollection = firestore.collection("users")

    private fun getCurrentUserId(): String {
        return settingsRepository.getUserId()
    }

    override suspend fun sendFriendRequest(receiverId: String): FriendRequest {
        val currentUserId = getCurrentUserId()
        
        // Check if a request already exists
        val existingRequest = friendRequestsCollection
            .whereEqualTo("senderId", currentUserId)
            .whereEqualTo("receiverId", receiverId)
            .get()
            .await()
            .documents
            .firstOrNull()
            
        if (existingRequest != null) {
            return existingRequest.toObject(FriendRequest::class.java)
                ?: throw IllegalStateException("Failed to parse existing friend request")
        }
        
        // Check if users are already friends
        if (areFriends(currentUserId, receiverId)) {
            throw IllegalStateException("Users are already friends")
        }
        
        // Create new request
        val requestId = UUID.randomUUID().toString()
        val timestamp = System.currentTimeMillis()
        
        val friendRequest = FriendRequest(
            requestId = requestId,
            senderId = currentUserId,
            receiverId = receiverId,
            status = FriendRequestStatus.PENDING,
            createdAt = timestamp,
            updatedAt = timestamp
        )
        
        friendRequestsCollection.document(requestId).set(friendRequest.toMap()).await()
        
        return friendRequest
    }

    override suspend fun respondToFriendRequest(requestId: String, accept: Boolean): FriendRequest {
        val currentUserId = getCurrentUserId()
        
        // Get the request
        val requestDoc = friendRequestsCollection.document(requestId).get().await()
        val request = requestDoc.toObject(FriendRequest::class.java)
            ?: throw IllegalStateException("Friend request not found")
        
        // Verify the current user is the receiver
        if (request.receiverId != currentUserId) {
            throw IllegalStateException("Only the request receiver can respond to it")
        }
        
        // Update request status
        val newStatus = if (accept) FriendRequestStatus.ACCEPTED else FriendRequestStatus.DECLINED
        val updatedRequest = request.copy(
            status = newStatus,
            updatedAt = System.currentTimeMillis()
        )
        
        friendRequestsCollection.document(requestId).update(
            mapOf(
                "status" to newStatus.name,
                "updatedAt" to updatedRequest.updatedAt
            )
        ).await()
        
        // If accepted, create friendship
        if (accept) {
            val friendshipId = UUID.randomUUID().toString()
            val friendship = Friendship(
                friendshipId = friendshipId,
                userId1 = request.senderId,
                userId2 = request.receiverId,
                createdAt = System.currentTimeMillis()
            )
            
            friendshipsCollection.document(friendshipId).set(friendship.toMap()).await()
        }
        
        return updatedRequest
    }

    override fun getPendingFriendRequests(): Flow<List<FriendRequest>> = callbackFlow {
        val currentUserId = getCurrentUserId()
        Log.d(TAG, "getPendingFriendRequests: currentUserId=$currentUserId")

        val listenerRegistration = friendRequestsCollection
            .whereEqualTo("receiverId", currentUserId)
            .whereEqualTo("status", FriendRequestStatus.PENDING.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Log.e(TAG, "Firestore listener error: ${error.message}", error)
                    trySend(emptyList()) // emit empty list so UI doesn't hang
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    Log.w(TAG, "Firestore snapshot is null")
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val requests = snapshot.documents.mapNotNull { doc ->
                    try {
                        val req = doc.toObject(FriendRequest::class.java)
                        Log.d(TAG, "Parsed FriendRequest: $req (raw=${doc.data})")
                        req
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to parse FriendRequest from ${doc.id}: ${doc.data}", e)
                        null
                    }
                }

                Log.d(TAG, "getPendingFriendRequests -> found ${requests.size} requests")
                trySend(requests)
            }

        awaitClose { listenerRegistration.remove() }
    }


    override fun getFriends(): Flow<List<User>> = callbackFlow {
        val currentUserId = getCurrentUserId()
        
        val listenerRegistration = friendshipsCollection
            .whereArrayContains("users", currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val friendships = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Friendship::class.java)
                } ?: emptyList()
                
                // Get friend user IDs
                val friendIds = friendships.mapNotNull { friendship ->
                    friendship.getOtherUserId(currentUserId)
                }
                
                // Fetch user details for each friend
                /*firebaseRemoteSource.getUsersByIds(friendIds) { users ->
                    trySend(users)
                }*/
            }
        
        awaitClose { listenerRegistration.remove() }
    }

    override suspend fun areFriends(userId1: String, userId2: String): Boolean {
        val friendships = friendshipsCollection
            .whereEqualTo("userId1", userId1)
            .whereEqualTo("userId2", userId2)
            .get()
            .await()
            .documents
            
        if (friendships.isNotEmpty()) {
            return true
        }
        
        // Check the reverse order too
        val reverseFriendships = friendshipsCollection
            .whereEqualTo("userId1", userId2)
            .whereEqualTo("userId2", userId1)
            .get()
            .await()
            .documents
            
        return reverseFriendships.isNotEmpty()
    }

    override suspend fun getFriendshipStatus(otherUserId: String): FriendshipStatus? {
        val currentUserId = getCurrentUserId()
        
        // Check if they are friends
        if (areFriends(currentUserId, otherUserId)) {
            return FriendshipStatus.FRIENDS
        }
        
        // Check for pending requests sent by current user
        val sentRequests = friendRequestsCollection
            .whereEqualTo("senderId", currentUserId)
            .whereEqualTo("receiverId", otherUserId)
            .whereEqualTo("status", FriendRequestStatus.PENDING.name)
            .get()
            .await()
            .documents
            
        if (sentRequests.isNotEmpty()) {
            return FriendshipStatus.REQUEST_SENT
        }
        
        // Check for pending requests received by current user
        val receivedRequests = friendRequestsCollection
            .whereEqualTo("senderId", otherUserId)
            .whereEqualTo("receiverId", currentUserId)
            .whereEqualTo("status", FriendRequestStatus.PENDING.name)
            .get()
            .await()
            .documents
            
        if (receivedRequests.isNotEmpty()) {
            return FriendshipStatus.REQUEST_RECEIVED
        }
        
        return FriendshipStatus.NOT_FRIENDS
    }

    override suspend fun removeFriend(otherUserId: String): Boolean {
        val currentUserId = getCurrentUserId()
        
        // Find the friendship
        val friendships = friendshipsCollection
            .whereEqualTo("userId1", currentUserId)
            .whereEqualTo("userId2", otherUserId)
            .get()
            .await()
            .documents
            
        if (friendships.isNotEmpty()) {
            // Delete the friendship
            friendships.forEach { doc ->
                friendshipsCollection.document(doc.id).delete().await()
            }
            return true
        }
        
        // Check the reverse order too
        val reverseFriendships = friendshipsCollection
            .whereEqualTo("userId1", otherUserId)
            .whereEqualTo("userId2", currentUserId)
            .get()
            .await()
            .documents
            
        if (reverseFriendships.isNotEmpty()) {
            // Delete the friendship
            reverseFriendships.forEach { doc ->
                friendshipsCollection.document(doc.id).delete().await()
            }
            return true
        }
        
        return false
    }
}