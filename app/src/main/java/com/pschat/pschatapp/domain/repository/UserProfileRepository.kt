package com.pschat.pschatapp.domain.repository


import android.net.Uri
import com.pschat.pschatapp.domain.model.User
import kotlinx.coroutines.flow.Flow


interface UserProfileRepository {
    fun observeLocalUser(userId: String): Flow<User?>
    fun observeRemoteUser(userId: String): Flow<User?>
    suspend fun getCurrentUser(): User?
    suspend fun getLocalUserOnce(userId: String): User?
    suspend fun saveLocalUser(profile: User)
    suspend fun pushUserToRemote(profile: User)
    suspend fun startRemoteSync(userId: String)
    suspend fun stopRemoteSync(userId: String)

    // ✅ new method for updating
    suspend fun updateUserProfile(
        displayName: String,
        status: String,
        profileImageUri: Uri?,
    ): User?
}
