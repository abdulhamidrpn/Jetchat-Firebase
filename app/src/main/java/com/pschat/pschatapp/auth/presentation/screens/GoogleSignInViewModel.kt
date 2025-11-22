package com.pschat.pschatapp.auth.presentation.screens

import android.util.Log
import androidx.activity.result.ActivityResult
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.BeginSignInResult
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.pschat.pschatapp.auth.domain.repository.UserAuthRepository
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.UserProfileRepository
import com.pschat.pschatapp.util.Resource
import com.pschat.pschatapp.util.UiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class GoogleSignInViewModel(
    private val signInClient: SignInClient,
    private val repository: UserAuthRepository,
    private val userProfileRepository: UserProfileRepository,
) : ViewModel() {

    private val authFlow = MutableSharedFlow<UiEvent>()

    val googleAuthFlow = authFlow.asSharedFlow()

    var isLoading = mutableStateOf(false)
        private set

    suspend fun signWithGoogle(clientId: String): Resource<BeginSignInResult> {
        val signInRequest = BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setServerClientId(clientId)
                    .setFilterByAuthorizedAccounts(false)
                    .build(),
            )
            .build()
        return try {
            val signInResult = signInClient.beginSignIn(signInRequest).await()
            Resource.Success(signInResult)
        } catch (e: Exception) {
            Resource.Error(message = e.message ?: "")
        }
    }

    fun activityResolverGoogleSignIn(result: ActivityResult) {
        try {
            val credentials = signInClient.getSignInCredentialFromIntent(result.data)
            val googleCredentials =
                GoogleAuthProvider.getCredential(credentials.googleIdToken, null)
            googleAuthUsingCredentials(googleCredentials)
        } catch (e: ApiException) {
            e.printStackTrace()
            Log.e("ERROR", e.message ?: "SOME ERROR OCCURRED")
        }
    }


    private fun googleAuthUsingCredentials(credential: AuthCredential) {
        viewModelScope.launch {
            repository.signInWithGoogle(credential).onEach { res ->
                when (res) {
                    is Resource.Error -> {
                        isLoading.value = false
                        authFlow.emit(
                            UiEvent.ShowDialog(
                                "Authentication Failed",
                                description = res.message ?: "",
                            ),
                        )
                    }

                    is Resource.Loading -> {
                        isLoading.value = true
                    }

                    is Resource.Success -> {
                        isLoading.value = false
                        val fbUser = res.value
                        if (fbUser != null) {
                            val profile = User(
                                userId = fbUser.uid,
                                displayName = fbUser.displayName ?: (fbUser.email ?: ""),
                                avatarUrl = fbUser.photoUrl?.toString(),
                            )
                            try {
                                userProfileRepository.saveLocalUser(profile)
                                userProfileRepository.pushUserToRemote(profile)
                            } catch (_: Exception) {
                            }
                        }
                    }
                }

            }.launchIn(this)
        }
    }
}