package com.pschat.pschatapp.data.repository


import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pschat.pschatapp.domain.model.Theme
import com.pschat.pschatapp.domain.model.AppSettings
import com.pschat.pschatapp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map


class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {
    private val legacyPrefs = context.getSharedPreferences("pschat_prefs", Context.MODE_PRIVATE)


    private object Keys {
        // User profile
        val USER_ID = stringPreferencesKey("user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_AVATAR = stringPreferencesKey("user_avatar")
        val USER_BIO = stringPreferencesKey("user_bio")

        // Notifications
        val NOTIF_MESSAGES = booleanPreferencesKey("notif_messages")
        val NOTIF_MENTIONS = booleanPreferencesKey("notif_mentions")
        val NOTIF_REACTIONS = booleanPreferencesKey("notif_reactions")
        val NOTIF_CALLS = booleanPreferencesKey("notif_calls")
        val NOTIF_STORIES = booleanPreferencesKey("notif_stories")
        val MUTE_ALL = booleanPreferencesKey("mute_all")

        // Privacy
        val SHOW_LAST_SEEN = booleanPreferencesKey("show_last_seen")
        val SHOW_READ_RECEIPTS = booleanPreferencesKey("show_read_receipts")
        val PROFILE_VISIBILITY = stringPreferencesKey("profile_visibility")
        val BLOCKED_USERS = stringSetPreferencesKey("blocked_users")

        // Appearance
        val THEME = stringPreferencesKey("theme")
        val WALLPAPER = stringPreferencesKey("chat_wallpaper")

        // Language
        val LANGUAGE = stringPreferencesKey("language")

        // Data usage
        val AUTO_DOWNLOAD_MEDIA = booleanPreferencesKey("auto_download_media")
        val COMPRESS_MEDIA = booleanPreferencesKey("compress_media")
        val STORAGE_LIMIT_MB = intPreferencesKey("storage_limit_mb")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
    }

    override val settingsFlow: Flow<AppSettings> =
        context.settingsDataStore.data.map { prefs ->
            AppSettings(
                userId = prefs[Keys.USER_ID] ?: "",
                userEmail = prefs[Keys.USER_EMAIL] ?: "",
                displayName = prefs[Keys.USER_NAME] ?: "",
                userPhone = prefs[Keys.USER_PHONE] ?: "",
                userAvatar = prefs[Keys.USER_AVATAR] ?: "",
                userBio = prefs[Keys.USER_BIO] ?: "",

                // Notifications
                notifMessages = prefs[Keys.NOTIF_MESSAGES] ?: true,
                notifMentions = prefs[Keys.NOTIF_MENTIONS] ?: true,
                notifReactions = prefs[Keys.NOTIF_REACTIONS] ?: true,
                notifCalls = prefs[Keys.NOTIF_CALLS] ?: true,
                notifStories = prefs[Keys.NOTIF_STORIES] ?: true,
                muteAll = prefs[Keys.MUTE_ALL] ?: false,

                // Privacy
                showLastSeen = prefs[Keys.SHOW_LAST_SEEN] ?: true,
                showReadReceipts = prefs[Keys.SHOW_READ_RECEIPTS] ?: true,
                profileVisibility = prefs[Keys.PROFILE_VISIBILITY] ?: "everyone",
                blockedUsers = prefs[Keys.BLOCKED_USERS] ?: emptySet(),

                // Appearance
                theme = Theme.valueOf(prefs[Keys.THEME] ?: Theme.SYSTEM.name),
                wallpaper = prefs[Keys.WALLPAPER] ?: "",

                // Language
                language = prefs[Keys.LANGUAGE] ?: "en",

                // Data usage
                autoDownloadMedia = prefs[Keys.AUTO_DOWNLOAD_MEDIA] ?: true,
                compressMedia = prefs[Keys.COMPRESS_MEDIA] ?: true,
                storageLimitMb = prefs[Keys.STORAGE_LIMIT_MB] ?: 500,
                wifiOnly = prefs[Keys.WIFI_ONLY] ?: false,
            )
        }

    private suspend fun <T> save(key: Preferences.Key<T>, value: T) {
        context.settingsDataStore.edit { it[key] = value }
    }

    // GET as Flow (reactive)
    private fun <T> get(key: Preferences.Key<T>, defaultValue: T): Flow<T> {
        return context.settingsDataStore.data.map { prefs ->
            prefs[key] ?: defaultValue
        }
    }

    // GET once (suspend)
    private suspend fun <T> getOnce(key: Preferences.Key<T>, defaultValue: T): T {
        return context.settingsDataStore.data
            .map { prefs -> prefs[key] ?: defaultValue }
            .first()
    }

    // ---------------- Non-suspend getter ----------------
    override fun getUserId(): String {
        return legacyPrefs.getString("user_id", "") ?: ""
    }


    // ----------------- User -----------------
    override suspend fun setUser(
        userId: String?,
        email: String?,
        displayName: String?,
        phone: String?,
        userAvatar: String?,
        bio: String?,
    ) {

        userId?.let {
            save(Keys.USER_ID, it)
            legacyPrefs.edit().putString("user_id", it).apply() // also cache in SharedPrefs
        }
        email?.let { save(Keys.USER_EMAIL, email) }
        displayName?.let { save(Keys.USER_NAME, displayName) }
        phone?.let { save(Keys.USER_PHONE, phone) }
        userAvatar?.let { save(Keys.USER_AVATAR, userAvatar) }
        bio?.let { save(Keys.USER_BIO, bio) }
    }

    // ----------------- Notifications -----------------

    override suspend fun setMessageNotifications(enabled: Boolean) =
        save(Keys.NOTIF_MESSAGES, enabled)

    override suspend fun setMentionNotifications(enabled: Boolean) =
        save(Keys.NOTIF_MENTIONS, enabled)

    override suspend fun setReactionNotifications(enabled: Boolean) =
        save(Keys.NOTIF_REACTIONS, enabled)

    override suspend fun setCallNotifications(enabled: Boolean) = save(Keys.NOTIF_CALLS, enabled)
    override suspend fun setStoryNotifications(enabled: Boolean) = save(Keys.NOTIF_STORIES, enabled)
    override suspend fun setMuteAll(enabled: Boolean) = save(Keys.MUTE_ALL, enabled)

    // ----------------- Privacy -----------------
    override suspend fun setShowLastSeen(enabled: Boolean) = save(Keys.SHOW_LAST_SEEN, enabled)
    override suspend fun setShowReadReceipts(enabled: Boolean) =
        save(Keys.SHOW_READ_RECEIPTS, enabled)

    override suspend fun setProfileVisibility(value: String) = save(Keys.PROFILE_VISIBILITY, value)
    override suspend fun setBlockedUsers(users: Set<String>) = save(Keys.BLOCKED_USERS, users)

    // ----------------- Appearance -----------------
    override suspend fun setTheme(theme: Theme) = save(Keys.THEME, theme.name)
    override suspend fun setWallpaper(path: String) = save(Keys.WALLPAPER, path)

    // ----------------- Language -----------------
    override suspend fun setLanguage(language: String) = save(Keys.LANGUAGE, language)

    // ----------------- Data usage -----------------
    override suspend fun setAutoDownloadMedia(enabled: Boolean) =
        save(Keys.AUTO_DOWNLOAD_MEDIA, enabled)

    override suspend fun setCompressMedia(enabled: Boolean) = save(Keys.COMPRESS_MEDIA, enabled)
    override suspend fun setStorageLimit(limit: Int) = save(Keys.STORAGE_LIMIT_MB, limit)
    override suspend fun setWifiOnly(enabled: Boolean) = save(Keys.WIFI_ONLY, enabled)


    override suspend fun clearAll() {
        context.settingsDataStore.edit { it.clear() }
        legacyPrefs.edit().clear().apply()
    }
}

val Context.settingsDataStore by preferencesDataStore(name = "pschat_settings")
