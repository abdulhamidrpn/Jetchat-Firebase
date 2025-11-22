package com.pschat.pschatapp.presentation.activity

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.pschat.pschatapp.auth.domain.repository.UserAuthRepository
import com.pschat.pschatapp.data.remote.FirebaseRemoteSource
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class MainViewModel(
    private val userRepo: UserAuthRepository,
    private val settingsRepository: SettingsRepository,
    private val firebaseRemoteSource: FirebaseRemoteSource,
) : ViewModel() {

    private val TAG = "MainViewModel"

    // ---------------- State ----------------
    private val _uiState = MutableStateFlow(MainUIState())
    val uiState: StateFlow<MainUIState> = _uiState.asStateFlow()

    // Single events (toast, navigation, drawer)
    private val _effect = MutableSharedFlow<MainEffect>()
    val effect = _effect.asSharedFlow()

    init {
        checkUserAuth()
    }

    // ---------------- Actions ----------------
    fun onAction(action: MainAction) {
        when (action) {
            is MainAction.Login -> checkUserAuth()
            is MainAction.Logout -> logout()
            is MainAction.OpenDrawer -> _uiState.update { it.copy(drawerOpen = true) }
            is MainAction.CloseDrawer -> _uiState.update { it.copy(drawerOpen = false) }
            is MainAction.NavigateToProfile -> sendEffect(MainEffect.NavigateToProfile)
        }
    }

    // ---------------- Private Methods ----------------

    private fun checkUserAuth() {
        viewModelScope.launch {
            val userId = userRepo.getUserId()
            val firebaseUser = userRepo.getUser()

            if (!userId.isNullOrEmpty() && firebaseUser != null) {
                Log.d(TAG, "User authenticated: $userId")
                _uiState.update { it.copy(isLoggedIn = true, isAuthCheckDone = true) }
                initUser(firebaseUser)

                try {
                    firebaseRemoteSource.setPresenceOnline(userId)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to set presence online", e)
                }
            } else {
                Log.d(TAG, "No user logged in")
                _uiState.update { it.copy(isLoggedIn = false, isAuthCheckDone = true) }
                sendEffect(MainEffect.NavigateToAuth)
            }
        }
    }

    private suspend fun initUser(firebaseUser: FirebaseUser) {
        val settings = settingsRepository.settingsFlow.first()

        val user = if (settings.userId.isEmpty()) {
            // First-time setup
            val newUser = User(
                userId = firebaseUser.uid,
                email = firebaseUser.email.orEmpty(),
                displayName = firebaseUser.displayName.orEmpty(),
                avatarUrl = firebaseUser.photoUrl?.toString().orEmpty(),
            )

            settingsRepository.setUser(
                userId = newUser.userId,
                displayName = newUser.displayName,
                userAvatar = newUser.avatarUrl,
                email = newUser.email,
            )

            Log.d(TAG, "New User Created: $newUser")
            newUser
        } else {
            // Restore from settings
            val oldUser = User(
                userId = settings.userId,
                email = settings.userEmail,
                displayName = settings.displayName,
                avatarUrl = settings.userAvatar,
            )
            Log.d(TAG, "Restore from settings: $oldUser")
            oldUser
        }

        _uiState.update { it.copy(currentUser = user) }
    }

    private fun logout() {
        viewModelScope.launch {
            val userId = userRepo.getUserId()
            userRepo.logout()
            settingsRepository.clearAll()

            if (!userId.isNullOrEmpty()) {
                try {
                    firebaseRemoteSource.setPresenceOffline(userId)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to set presence offline", e)
                }
            }

            _uiState.update { MainUIState() }
            sendEffect(MainEffect.NavigateToAuth)
        }
    }

    private fun sendEffect(effect: MainEffect) {
        viewModelScope.launch {
            _effect.emit(effect)
        }
    }
}
