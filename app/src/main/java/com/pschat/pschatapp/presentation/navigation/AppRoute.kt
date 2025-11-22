package com.pschat.pschatapp.presentation.navigation

import android.os.Parcelable
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.pschat.pschatapp.auth.presentation.UserAuthRoute
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.presentation.activity.MainAction
import com.pschat.pschatapp.presentation.activity.MainViewModel
import com.pschat.pschatapp.presentation.components.JetchatDrawer
import com.pschat.pschatapp.presentation.screen.chats.ChatsRoute
import com.pschat.pschatapp.presentation.screen.conversation.ConversationRoute
import com.pschat.pschatapp.presentation.screen.conversation.ConversationViewModel
import com.pschat.pschatapp.presentation.screen.friend_list.FriendListRoute
import com.pschat.pschatapp.presentation.screen.friends.FriendRequestRoute
import com.pschat.pschatapp.presentation.screen.profile.EditProfileRoute
import com.pschat.pschatapp.presentation.screen.profile.ProfileRoute
import com.pschat.pschatapp.presentation.screen.search.UserSearchRoute
import com.pschat.pschatapp.presentation.screen.settings.SettingsScreen
import com.pschat.pschatapp.presentation.screen.story.StoryRoute
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import org.koin.androidx.compose.koinViewModel


// Navigation Routes (unchanged)
sealed class AppRoute {
    data object Auth : AppRoute()
    data object Chats : AppRoute()
    data object Settings : AppRoute()
    data object Stories : AppRoute()
    data object UserSearch : AppRoute()
    data object FriendList : AppRoute()

    data object FriendRequestList : AppRoute()
    data object EditProfile : AppRoute()

    @Parcelize
    data class Conversation(val chat: Chat) : AppRoute(), Parcelable

    @Parcelize
    data class Profile(val userId: String) : AppRoute(), Parcelable
}

@Composable
fun JetchatNavHost(
    activityViewModel: MainViewModel,
) {
    val mainUIState by activityViewModel.uiState.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var selectedMenu by remember { mutableStateOf("composers") }

    if (mainUIState.drawerOpen) {
        LaunchedEffect(Unit) {
            try {
                drawerState.open()
            } finally {
                activityViewModel.onAction(MainAction.CloseDrawer)
            }
        }
    }

    val scope = rememberCoroutineScope()

    // Create back stack with initial route
    val backStack = remember(mainUIState.isLoggedIn) {
        mutableStateListOf<Any>().apply {
            when (mainUIState.isLoggedIn) {
                true -> add(AppRoute.Chats)
                false -> add(AppRoute.Auth)
                null -> {} // Wait for auth state
            }
        }
    }

    if (backStack.isNotEmpty()) {
        JetchatDrawer(
            drawerState = drawerState,
            selectedMenu = selectedMenu,
            onChatClicked = { chatName ->
                if (backStack.lastOrNull() !is AppRoute.Chats) {
                    backStack.clear()
                    backStack.add(AppRoute.Chats)
                }
                scope.launch { drawerState.close() }
                selectedMenu = chatName
            },
            onProfileClicked = { userId ->
                backStack.add(AppRoute.Profile(userId))
                scope.launch { drawerState.close() }
                selectedMenu = userId
            },
            onSettingsClicked = {
                backStack.add(AppRoute.Settings)
                scope.launch { drawerState.close() }
            },
            onStoriesClicked = {
                backStack.add(AppRoute.Stories)
                scope.launch { drawerState.close() }
            },
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = {
                    if (drawerState.isOpen) {
                        scope.launch { drawerState.close() }
                    } else if (backStack.size > 1) {
                        backStack.removeLastOrNull()
                    } else {
                        // Handle app exit or go to main screen
                        when (backStack.lastOrNull()) {
                            is AppRoute.Auth -> {
                                // Can't go back from auth, maybe exit app
                            }

                            else -> {
                                backStack.clear()
                                backStack.add(AppRoute.Chats)
                            }
                        }
                    }
                },
                entryProvider = { key ->
                    when (key) {
                        is AppRoute.Auth -> NavEntry(key) {
                            UserAuthRoute(
                                onNavigateToHome = {
                                    activityViewModel.onAction(MainAction.Login)
                                    backStack.clear()
                                    backStack.add(AppRoute.Chats)
                                },
                                onNavigateToEditProfile = {
                                    backStack.clear()
                                    backStack.add(AppRoute.EditProfile)
                                },
                            )
                        }

                        is AppRoute.EditProfile -> NavEntry(key) {
                            EditProfileRoute(
                                onNavigateBack = {
                                    backStack.removeLastOrNull()
                                },
                                onNavigateToHome = {
                                    activityViewModel.onAction(MainAction.Login)
                                    backStack.clear()
                                    backStack.add(AppRoute.Chats)
                                },
                            )
                        }

                        is AppRoute.Chats -> NavEntry(key) {

                            ChatsRoute(
                                onNavigateToConversation = { chatModel ->
                                    backStack.add(AppRoute.Conversation(chat = chatModel))
                                },
                                onNavigateToProfile = { userId ->
                                    backStack.add(AppRoute.Profile(userId))
                                },
                                onNavigateToFriendList = {
                                    backStack.add(AppRoute.FriendList)
                                },
                                onNavigateToUserSearch = {
                                    backStack.add(AppRoute.UserSearch)
                                },
                                openDrawer = {
                                    activityViewModel.onAction(MainAction.OpenDrawer)
                                },
                            )
                        }

                        is AppRoute.Conversation -> NavEntry(key) {
                            val conversationViewModel: ConversationViewModel = koinViewModel()

                            ConversationRoute(
                                chat = key.chat,
                                mainUIState = mainUIState,
                                conversationViewModel = conversationViewModel,
                                onNavigateToProfile = { userId ->
                                    backStack.add(AppRoute.Profile(userId))
                                },
                                onNavigateToBack = {
                                    backStack.removeLastOrNull()
                                },
                            )
                        }

                        is AppRoute.Profile -> NavEntry(key) {
                            ProfileRoute(
                                userId = key.userId,
                                activityViewModel = activityViewModel,
                                onBack = {
                                    backStack.removeLastOrNull()
                                },
                                onNavigateToConversation = { chat ->
                                    backStack.add(AppRoute.Conversation(chat = chat))
                                },
                                onNavigateToFriendList = {
                                    backStack.add(AppRoute.FriendList)
                                },
                                onNavigateToFriendRequests = {
                                    backStack.add(AppRoute.FriendRequestList)
                                },
                                onNavigateToEditProfile = {
                                    backStack.add(AppRoute.EditProfile)
                                },
                            )
                        }

                        is AppRoute.FriendRequestList -> NavEntry(key) {
                            FriendRequestRoute(
                                onNavigateBack = {
                                    backStack.removeLastOrNull()
                                },
                            )
                        }

                        is AppRoute.Settings -> NavEntry(key) {
                            SettingsScreen(
                                onLogout = {
                                    activityViewModel.onAction(MainAction.Logout)
                                    backStack.clear()
                                    backStack.add(AppRoute.Auth)
                                },
                                onBackClick = { backStack.removeLastOrNull() },
                            )
                        }

                        is AppRoute.Stories -> NavEntry(key) {
                            StoryRoute(
                                onBack = { backStack.removeLastOrNull() },
                            )
                        }

                        is AppRoute.FriendList -> NavEntry(key) {
                            FriendListRoute(
                                onNavigateToConversation = { chatSummaryUi ->
                                    backStack.add(AppRoute.Conversation(chatSummaryUi))
                                },
                                onBack = {
                                    backStack.removeLastOrNull()
                                },
                            )
                        }

                        is AppRoute.UserSearch -> NavEntry(key) {
                            UserSearchRoute(
                                onNavigateToProfile = { userId ->
                                    backStack.add(AppRoute.Profile(userId))
                                },
                                onBack = {
                                    backStack.removeLastOrNull()
                                },
                            )
                        }

                        else -> NavEntry(Unit) {
                            //ErrorScreen(message = "Page not found")
                        }
                    }
                },
            )
        }
    }
}

