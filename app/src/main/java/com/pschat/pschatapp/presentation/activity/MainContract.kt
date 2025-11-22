package com.pschat.pschatapp.presentation.activity

import com.pschat.pschatapp.domain.model.User

data class MainUIState(
    val isLoggedIn: Boolean = false,
    val isAuthCheckDone: Boolean = false,
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val drawerOpen: Boolean = false
)

sealed class MainAction {
    object Login : MainAction()
    object Logout : MainAction()
    object OpenDrawer : MainAction()
    object CloseDrawer : MainAction()
    object NavigateToProfile : MainAction()
}

sealed class MainEffect {
    object OpenDrawer : MainEffect()
    object CloseDrawer : MainEffect()
    object NavigateToAuth : MainEffect()
    object NavigateToProfile : MainEffect()
}
