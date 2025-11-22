package com.pschat.pschatapp.domain.repository

import com.pschat.pschatapp.domain.model.Presence
import com.pschat.pschatapp.domain.model.User
import kotlinx.coroutines.flow.Flow


interface MainRepository {
    fun currentUser(): User?

    suspend fun getFriendList(): Flow<List<User>>
    suspend fun getUserProfile(userId: String): User

    suspend fun updateStatusMessage(status: String): Result<Unit>
    suspend fun updateProfile(profile: User): Result<Unit>

    suspend fun setOnline(userId: String)
    suspend fun setOffline(userId: String)

    suspend fun saveFcmToken(token: String): Result<Unit>

    suspend fun signOut(): Result<Unit>
}


