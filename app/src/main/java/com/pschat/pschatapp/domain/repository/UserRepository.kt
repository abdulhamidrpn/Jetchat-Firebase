package com.pschat.pschatapp.domain.repository

import com.pschat.pschatapp.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user-related operations
 */
interface UserRepository {
    /**
     * Search for users by name or email
     * @param query The search query (name or email)
     * @return Flow of matching users
     */
    fun searchUsers(query: String): Flow<List<User>>
    
    /**
     * Get a user by ID
     * @param userId The user ID
     * @return The user or null if not found
     */
    suspend fun getUserById(userId: String): User?
    
    /**
     * Get current user
     * @return The current user
     */
    suspend fun getCurrentUser(): User?
}