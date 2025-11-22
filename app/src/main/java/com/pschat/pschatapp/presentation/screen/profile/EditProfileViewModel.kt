package com.pschat.pschatapp.presentation.screen.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pschat.pschatapp.domain.repository.UserProfileRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditProfileViewModel(
    private val userProfileRepository: UserProfileRepository,
) : ViewModel() {

    private val TAG = "EditProfileViewModel"

    private val _uiState = MutableStateFlow(EditProfileState())
    val uiState: StateFlow<EditProfileState> = _uiState.asStateFlow()

    private val _effect = Channel<EditProfileEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        loadUserProfile()
    }

    fun onEvent(event: EditProfileEvent) {
        when (event) {
            is EditProfileEvent.UpdateDisplayName -> {
                _uiState.update { it.copy(displayName = event.name) }
            }

            is EditProfileEvent.UpdateStatus -> {
                _uiState.update { it.copy(status = event.status) }
            }

            is EditProfileEvent.UpdateProfileImage -> {
                _uiState.update { it.copy(profileImageUri = event.uri) }
            }

            is EditProfileEvent.SaveProfile -> {
                saveProfile()
            }
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val user = userProfileRepository.getCurrentUser()
                if (user != null) {
                    _uiState.update {
                        it.copy(
                            user = user,
                            displayName = user.displayName,
                            status = user.statusMessage ?: "",
                            isLoading = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                    _effect.send(EditProfileEffect.ShowError("Failed to load user profile"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading user profile", e)
                _uiState.update { it.copy(isLoading = false) }
                _effect.send(EditProfileEffect.ShowError("Failed to load user profile: ${e.message}"))
            }
        }
    }

    private fun saveProfile() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                val result = userProfileRepository.updateUserProfile(
                    displayName = uiState.value.displayName,
                    status = uiState.value.status,
                    profileImageUri = uiState.value.profileImageUri,
                )

                if (result != null) {
                    _uiState.update { it.copy(isLoading = false, user = result) }
                    _effect.send(EditProfileEffect.NavigateToHome)
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                    _effect.send(EditProfileEffect.ShowError("Update failed"))
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error saving profile", e)
                _uiState.update { it.copy(isLoading = false) }
                _effect.send(EditProfileEffect.ShowError("Failed to save profile: ${e.message}"))
            }
        }
    }
}