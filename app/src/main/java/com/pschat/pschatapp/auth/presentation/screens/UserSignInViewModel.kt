package com.pschat.pschatapp.auth.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pschat.pschatapp.auth.domain.repository.UserAuthRepository
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.UserProfileRepository
import com.pschat.pschatapp.auth.domain.useCases.EmailValidatorUseCase
import com.pschat.pschatapp.auth.domain.useCases.PasswordValidatorUseCase
import com.pschat.pschatapp.auth.util.UserFormEvents
import com.pschat.pschatapp.auth.util.UserFormState
import com.pschat.pschatapp.util.Resource
import com.pschat.pschatapp.util.UiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class UserSignInViewModel(
    private val repository: UserAuthRepository,
    private val userProfileRepository: UserProfileRepository,
) : ViewModel() {


    private val _uiState = MutableStateFlow(UserFormState())
    val uiState: StateFlow<UserFormState> = _uiState.asStateFlow()

    private val _effect = Channel<UiEvent>()
    val effect = _effect.receiveAsFlow()

    private val emailValidator = EmailValidatorUseCase()
    private val passwordValidator = PasswordValidatorUseCase()

    fun onEvent(event: UserFormEvents) {
        when (event) {
            is UserFormEvents.EmailChanged -> {
                _uiState.update {
                    it.copy(
                        email = event.email, emailMessage = null,
                    )
                }
            }

            UserFormEvents.FormSubmit -> {
                verifyForm()
            }

            is UserFormEvents.PasswordChanged -> {

                _uiState.update {
                    it.copy(
                        password = event.password, passwordMessage = null,
                    )
                }
            }
            is UserFormEvents.NameChanged -> Unit
        }
    }

    private fun verifyForm() {
        val emailValidate = emailValidator.execute(uiState.value.email)
        val passwordValidate = passwordValidator.execute(uiState.value.password)

        val errors = listOf(emailValidate, passwordValidate).any { !it.isValid }

        if (errors) {

            _uiState.update {
                it.copy(
                    emailMessage = emailValidate.message,
                    passwordMessage = passwordValidate.message,
                )
            }
            return
        } else {

            _uiState.update {
                it.copy(
                    emailMessage = null,
                    passwordMessage = null,
                )
            }
            signInUser()
        }

    }

    private fun signInUser() {
        viewModelScope.launch {
            val model = uiState.value.toModel()
            repository.signInUsingEmailAndPassword(model)
                .onEach { res ->
                    when (res) {
                        is Resource.Error -> {

                            _uiState.update { it.copy(isLoading = false) }
                            _effect.send(
                                UiEvent.ShowDialog(
                                    "Authentication Failed",
                                    description = res.message ?: "",
                                ),
                            )

                            _uiState.update { it.copy(password = "") }
                        }

                        is Resource.Loading ->
                            _uiState.update { it.copy(isLoading = true) }

                        is Resource.Success -> {
                            val fbUser = res.value
                            if (fbUser != null) {
                                // Build domain user and sync to local + remote
                                val profile = User(
                                    userId = fbUser.uid,
                                    displayName = fbUser.displayName ?: (fbUser.email ?: ""),
                                    avatarUrl = fbUser.photoUrl?.toString(),
                                )
                                try {
                                    userProfileRepository.saveLocalUser(profile)
                                    userProfileRepository.pushUserToRemote(profile)
                                } catch (_: Exception) {
                                    // keep navigating; background sync will retry elsewhere if added
                                }
                            }
                            _uiState.update { UserFormState() }
                            _effect.send(UiEvent.NavigateToHome)
                        }
                    }
                }
                .launchIn(this)
        }
    }
}