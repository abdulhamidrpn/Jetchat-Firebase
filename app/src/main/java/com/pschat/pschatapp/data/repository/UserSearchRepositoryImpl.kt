package com.pschat.pschatapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.pschat.pschatapp.domain.model.Presence
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.SettingsRepository
import com.pschat.pschatapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class UserSearchRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val settingsRepository: SettingsRepository,
) : UserRepository {

    private val usersCollection = firestore.collection("users")

    override fun searchUsers(query: String): Flow<List<User>> = flow {
        if (query.length < 2) {
            emit(emptyList())
            return@flow
        }

        val trimmedQuery = query.trim().lowercase()
        val currentUserId = settingsRepository.getUserId()

        try {
            // Search by displayName (case insensitive)
            val nameResults = usersCollection
                .orderBy("displayName")
                .startAt(trimmedQuery)
                .endAt(trimmedQuery + "\uf8ff")
                .get()
                .await()

            // Search by email (case insensitive)
            val emailResults = usersCollection
                .orderBy("email")
                .startAt(trimmedQuery)
                .endAt(trimmedQuery + "\uf8ff")
                .get()
                .await()

            // Combine results and remove duplicates
            val combinedResults = (nameResults.documents + emailResults.documents)
                .distinctBy { it.id }
                .mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    if (doc.id == currentUserId) return@mapNotNull null // Skip current user

                    User(
                        userId = doc.id,
                        email = data["email"] as? String ?: "",
                        displayName = data["displayName"] as? String ?: "",
                        avatarUrl = data["avatarUrl"] as? String,
                        statusMessage = data["statusMessage"] as? String,
                        lastUpdatedAt = (data["lastUpdatedAt"] as? Long) ?: 0L,
                        presence = Presence(),
                    )
                }

            emit(combinedResults)
        } catch (e: Exception) {
            // Log the error and emit an empty list
            emit(emptyList())
            throw e
        }
    }

    override suspend fun getUserById(userId: String): User? {
        return try {
            val doc = usersCollection.document(userId).get().await()
            if (!doc.exists()) return null

            val data = doc.data ?: return null
            User(
                userId = doc.id,
                email = data["email"] as? String ?: "",
                displayName = data["displayName"] as? String ?: "",
                avatarUrl = data["avatarUrl"] as? String,
                statusMessage = data["statusMessage"] as? String,
                lastUpdatedAt = (data["lastUpdatedAt"] as? Long) ?: 0L,
                presence = Presence(),
            )
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getCurrentUser(): User? {
        val currentUserId = settingsRepository.getUserId()
        return getUserById(currentUserId)
    }
}