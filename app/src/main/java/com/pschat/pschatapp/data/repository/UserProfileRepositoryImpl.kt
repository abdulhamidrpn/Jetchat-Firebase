package com.pschat.pschatapp.data.repository


import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.storage.FirebaseStorage
import com.pschat.pschatapp.data.local.dao.UserDao
import com.pschat.pschatapp.data.mappings.toDomain
import com.pschat.pschatapp.data.mappings.toEntity
import com.pschat.pschatapp.data.remote.FirebaseRemoteSource
import com.pschat.pschatapp.data.remote.dto.UserDto
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.SettingsRepository
import com.pschat.pschatapp.domain.repository.UserProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class UserProfileRepositoryImpl(
    private val userDao: UserDao,
    private val firestore: FirebaseRemoteSource,
    private val settingsRepository: SettingsRepository,
) : UserProfileRepository {

    private val TAG = "UserRepository"
    private val remoteSyncJobs = mutableMapOf<String, Job>()

    override fun observeLocalUser(userId: String): Flow<User?> =
        userDao.observeUser(userId).map { it?.toDomain() }

    override suspend fun getCurrentUser(): User? {
        val currentUserId = settingsRepository.getUserId()
        return getLocalUserOnce(currentUserId)
    }

    override suspend fun getLocalUserOnce(userId: String): User? =
        userDao.getUserById(userId)?.toDomain()

    override suspend fun saveLocalUser(profile: User) {
        userDao.upsert(profile.toEntity())
    }

    override suspend fun pushUserToRemote(profile: User) {
        try {
            firestore.updateUser(profile.userId, profile.toMap())
        } catch (e: Exception) {
            Log.w(TAG, "pushUserToRemote failed for ${profile.userId}", e)
            throw e
        }
    }

    override fun observeRemoteUser(userId: String) =
        firestore.observeUser(userId).map { UserDto.toUser(it)?.toDomain() }

    override suspend fun startRemoteSync(userId: String) {
        if (remoteSyncJobs.containsKey(userId)) return

        val job = CoroutineScope(Dispatchers.IO).launch {
            firestore.observeUser(userId).collect { snapshot ->
                val remote = UserDto.toUser(snapshot)
                if (remote != null) {
                    val local = userDao.getUserById(userId)
                    if (local == null || remote.lastUpdatedAt > local.lastUpdatedAt) {
                        userDao.upsert(remote.toEntity())
                    }
                }
            }
        }
        remoteSyncJobs[userId] = job
    }

    override suspend fun stopRemoteSync(userId: String) {
        remoteSyncJobs.remove(userId)?.cancel()
    }

    // ✅ new: Update user profile with FirebaseAuth + Firestore + Room
    override suspend fun updateUserProfile(
        displayName: String,
        status: String,
        profileImageUri: Uri?,
    ): User? {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return null

        // Upload new image if selected
        var photoUrl: String? = null
        photoUrl = if (profileImageUri != null) {
            uploadImageToFirebase(profileImageUri, currentUser.uid)
        } else {
            currentUser.photoUrl?.toString()
        }

        // Update FirebaseAuth
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(displayName)
            .apply {
                photoUrl?.let { photoUri = it.toUri() }
            }
            .build()
        currentUser.updateProfile(profileUpdates).await()

        // Build updated user
        val updatedUser = User(
            userId = currentUser.uid,
            displayName = displayName,
            email = currentUser.email ?: "",
            avatarUrl = photoUrl,
            statusMessage = status,
            lastUpdatedAt = System.currentTimeMillis(),
            presence = getLocalUserOnce(currentUser.uid)?.presence
                ?: com.pschat.pschatapp.domain.model.Presence(),
        )

        // Save to Room + Firestore
        saveLocalUser(updatedUser)
        pushUserToRemote(updatedUser)

        return updatedUser
    }

    private suspend fun uploadImageToFirebase(imageUri: Uri, userId: String): String {
        val storageRef = FirebaseStorage.getInstance().reference
        val imageRef = storageRef.child("profile_images/$userId/${UUID.randomUUID()}.jpg")
        imageRef.putFile(imageUri).await()
        return imageRef.downloadUrl.await().toString()
    }
}

