package com.pschat.pschatapp.presentation.screen.settings

import com.pschat.pschatapp.domain.model.Theme

interface SettingsContract {
    // Using UserSettings as the state
    // No need to define a separate State class

    sealed class Event {
        data class SetTheme(val theme: Theme) : Event()
        data class SetMessageNotifications(val enabled: Boolean) : Event()
        data class SetMentionNotifications(val enabled: Boolean) : Event()
        data class SetReactionNotifications(val enabled: Boolean) : Event()
        data class SetCallNotifications(val enabled: Boolean) : Event()
        data class SetStoryNotifications(val enabled: Boolean) : Event()
        data class SetMuteAll(val enabled: Boolean) : Event()
        data class SetShowLastSeen(val enabled: Boolean) : Event()
        data class SetShowReadReceipts(val enabled: Boolean) : Event()
        data class SetProfileVisibility(val value: String) : Event()
        data class AddBlockedUser(val userId: String) : Event()
        data class RemoveBlockedUser(val userId: String) : Event()
        data class SetWallpaper(val path: String) : Event()
        data class SetLanguage(val language: String) : Event()
        data class SetAutoDownloadMedia(val enabled: Boolean) : Event()
        data class SetCompressMedia(val enabled: Boolean) : Event()
        data class SetStorageLimit(val limit: Int) : Event()
        data class SetWifiOnly(val enabled: Boolean) : Event()
        object Logout : Event()
        object DeleteAccount : Event()
    }

    sealed class Effect {
        data class ShowSnackBar(val message: String) : Effect()
        data class ShowDialog(val title: String, val message: String) : Effect()
        object NavigateToAuth : Effect()
    }
}
