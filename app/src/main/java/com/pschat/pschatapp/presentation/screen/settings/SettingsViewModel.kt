package com.pschat.pschatapp.presentation.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pschat.pschatapp.auth.domain.repository.UserAuthRepository
import com.pschat.pschatapp.domain.repository.SettingsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val userAuthRepository: UserAuthRepository
) : ViewModel() {

    val settingsState = settingsRepository.settingsFlow

    private val _effect = Channel<SettingsContract.Effect>()
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: SettingsContract.Event) {
        viewModelScope.launch {
            when (event) {
                is SettingsContract.Event.SetTheme -> settingsRepository.setTheme(event.theme)
                is SettingsContract.Event.SetMessageNotifications -> settingsRepository.setMessageNotifications(event.enabled)
                is SettingsContract.Event.SetMentionNotifications -> settingsRepository.setMentionNotifications(event.enabled)
                is SettingsContract.Event.SetReactionNotifications -> settingsRepository.setReactionNotifications(event.enabled)
                is SettingsContract.Event.SetCallNotifications -> settingsRepository.setCallNotifications(event.enabled)
                is SettingsContract.Event.SetStoryNotifications -> settingsRepository.setStoryNotifications(event.enabled)
                is SettingsContract.Event.SetMuteAll -> settingsRepository.setMuteAll(event.enabled)
                is SettingsContract.Event.SetShowLastSeen -> settingsRepository.setShowLastSeen(event.enabled)
                is SettingsContract.Event.SetShowReadReceipts -> settingsRepository.setShowReadReceipts(event.enabled)
                is SettingsContract.Event.SetProfileVisibility -> settingsRepository.setProfileVisibility(event.value)
                is SettingsContract.Event.AddBlockedUser -> {
//                    val currentBlocked = settingsState.value.blockedUsers.toMutableSet()
//                    currentBlocked.add(event.userId)
//                    settingsRepository.setBlockedUsers(currentBlocked)
                }
                is SettingsContract.Event.RemoveBlockedUser -> {
//                    val currentBlocked = settingsState.value.blockedUsers.toMutableSet()
//                    currentBlocked.remove(event.userId)
//                    settingsRepository.setBlockedUsers(currentBlocked)
                }
                is SettingsContract.Event.SetWallpaper -> settingsRepository.setWallpaper(event.path)
                is SettingsContract.Event.SetLanguage -> settingsRepository.setLanguage(event.language)
                is SettingsContract.Event.SetAutoDownloadMedia -> settingsRepository.setAutoDownloadMedia(event.enabled)
                is SettingsContract.Event.SetCompressMedia -> settingsRepository.setCompressMedia(event.enabled)
                is SettingsContract.Event.SetStorageLimit -> settingsRepository.setStorageLimit(event.limit)
                is SettingsContract.Event.SetWifiOnly -> settingsRepository.setWifiOnly(event.enabled)
                SettingsContract.Event.Logout -> {
                    userAuthRepository.logout()
                    settingsRepository.clearAll()
                    _effect.send(SettingsContract.Effect.NavigateToAuth)
                }
                SettingsContract.Event.DeleteAccount -> {
                    // This is a destructive action, so we should show a confirmation dialog first.
                    _effect.send(SettingsContract.Effect.ShowDialog("Delete Account", "Are you sure you want to delete your account? This action cannot be undone."))
                    // The actual deletion logic should be handled after the user confirms the dialog.
                }
            }
        }
    }
    fun toggleExpressiveDesign(){

    }
}