package com.pschat.pschatapp.presentation.screen.profile

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.presentation.activity.MainViewModel
import com.pschat.pschatapp.presentation.screen.friend_list.FriendListEffect
import org.koin.androidx.compose.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileRoute(
    userId: String,
    activityViewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateToConversation: (Chat) -> Unit,
    onNavigateToFriendList: () -> Unit,
    onNavigateToFriendRequests: () -> Unit,
    onNavigateToEditProfile : () -> Unit,
) {
    val viewModel: ProfileViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val nestedScrollInteropConnection = rememberNestedScrollInteropConnection()
    var functionalityNotAvailablePopupShown by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ProfileScreenEffect.ShowToast -> {
                    // TODO: Show toast
                }

                is ProfileScreenEffect.NavigateToConversation -> {
                    onNavigateToConversation(effect.chat)
                }

                is ProfileScreenEffect.NavigateBack -> {
                    onBack()
                }
                
                is ProfileScreenEffect.NavigateToFriendRequests -> {
                    onNavigateToFriendRequests()
                }
                is ProfileScreenEffect.NavigateToFriendList -> {
                    onNavigateToFriendList()
                }
                is ProfileScreenEffect.NavigateToEditProfile -> {
                    onNavigateToEditProfile()
                }
            }
        }
    }
    ProfileScreen(
        userData = uiState,
        onEvent = viewModel::onEvent,
        nestedScrollInteropConnection = nestedScrollInteropConnection,
    )

}


