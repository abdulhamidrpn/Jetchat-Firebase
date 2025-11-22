package com.pschat.pschatapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.pschat.pschatapp.data.createDemoUsers
import com.pschat.pschatapp.data.local.dao.UserDao
import com.pschat.pschatapp.data.mappings.toDomain
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.MainRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

class MainRepositoryImpl(
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : MainRepository {
    override fun currentUser(): User? {
        TODO("Not yet implemented")
    }

    override suspend fun getFriendList(): Flow<List<User>> {
        return flowOf(
            createDemoUsers(),
        )
    }

    override suspend fun getUserProfile(userId: String): User {
        TODO("Not yet implemented")
    }

    override suspend fun updateStatusMessage(status: String): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun updateProfile(profile: User): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun setOnline(userId: String) {
        TODO("Not yet implemented")
    }

    override suspend fun setOffline(userId: String) {
        TODO("Not yet implemented")
    }

    override suspend fun saveFcmToken(token: String): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun signOut(): Result<Unit> {
        TODO("Not yet implemented")
    }

    // --- New helpers ---
    suspend fun searchUsers(query: String): List<User> {
        // Example Firestore query by displayName prefix (requires appropriate index)
        val snap = firestore.collection("users")
            .whereGreaterThanOrEqualTo("displayName", query)
            .whereLessThan("displayName", query + "\uf8ff")
            .get().await()
        return snap.documents.mapNotNull { it.toObject(com.pschat.pschatapp.data.remote.dto.UserDto::class.java) }
            .map { it.toDomain() }
    }

    suspend fun sendFriendRequest(fromUserId: String, toUserId: String) {
        val ref = firestore.collection("friend_requests").document("${fromUserId}_$toUserId")
        ref.set(mapOf("from" to fromUserId, "to" to toUserId, "status" to "pending"))
    }

    suspend fun acceptFriendRequest(fromUserId: String, toUserId: String) {
        val batch = firestore.batch()
        val reqRef = firestore.collection("friend_requests").document("${fromUserId}_$toUserId")
        batch.update(reqRef, mapOf("status" to "accepted"))
        val meFriends = firestore.collection("users").document(toUserId).collection("friends").document(fromUserId)
        val otherFriends = firestore.collection("users").document(fromUserId).collection("friends").document(toUserId)
        batch.set(meFriends, mapOf("addedAt" to System.currentTimeMillis()))
        batch.set(otherFriends, mapOf("addedAt" to System.currentTimeMillis()))
        batch.commit()
    }
}