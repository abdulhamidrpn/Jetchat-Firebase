package com.pschat.pschatapp.domain.repository


import com.pschat.pschatapp.domain.model.Theme
import com.pschat.pschatapp.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    val settingsFlow: Flow<AppSettings>

    fun getUserId(): String
    // User
    suspend fun setUser(
        userId: String? = null,
        email: String? = null,
        displayName: String? = null,
        phone: String? = null,
        userAvatar: String? = null,
        bio: String? = null,
    )

    // Notifications
    suspend fun setMessageNotifications(enabled: Boolean)
    suspend fun setMentionNotifications(enabled: Boolean)
    suspend fun setReactionNotifications(enabled: Boolean)
    suspend fun setCallNotifications(enabled: Boolean)
    suspend fun setStoryNotifications(enabled: Boolean)
    suspend fun setMuteAll(enabled: Boolean)

    // Privacy
    suspend fun setShowLastSeen(enabled: Boolean)
    suspend fun setShowReadReceipts(enabled: Boolean)
    suspend fun setProfileVisibility(value: String)
    suspend fun setBlockedUsers(users: Set<String>)

    // Appearance
    suspend fun setTheme(theme: Theme)
    suspend fun setWallpaper(path: String)

    // Language
    suspend fun setLanguage(language: String)

    // Data usage
    suspend fun setAutoDownloadMedia(enabled: Boolean)
    suspend fun setCompressMedia(enabled: Boolean)
    suspend fun setStorageLimit(limit: Int)
    suspend fun setWifiOnly(enabled: Boolean)
    suspend fun clearAll()
}
