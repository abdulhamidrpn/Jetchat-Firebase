package com.pschat.pschatapp.domain.model

data class AppSettings(
    val userId: String,
    val userEmail: String,
    val displayName: String,
    val userPhone: String,
    val userAvatar: String,
    val userBio: String,

    // Notifications
    val notifMessages: Boolean,
    val notifMentions: Boolean,
    val notifReactions: Boolean,
    val notifCalls: Boolean,
    val notifStories: Boolean,
    val muteAll: Boolean,

    // Privacy
    val showLastSeen: Boolean,
    val showReadReceipts: Boolean,
    val profileVisibility: String, // everyone|contacts|nobody
    val blockedUsers: Set<String>,

    // Appearance
    val theme: Theme,
    val wallpaper: String,

    // Language
    val language: String,

    // Data usage
    val autoDownloadMedia: Boolean,
    val compressMedia: Boolean,
    val storageLimitMb: Int,
    val wifiOnly: Boolean
)

