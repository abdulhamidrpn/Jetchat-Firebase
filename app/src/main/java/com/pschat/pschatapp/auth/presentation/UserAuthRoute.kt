package com.pschat.pschatapp.auth.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pschat.pschatapp.auth.presentation.screens.GoogleSignInViewModel
import com.pschat.pschatapp.auth.presentation.screens.SignInRoute
import com.pschat.pschatapp.auth.presentation.screens.SignUpRoute
import com.pschat.pschatapp.auth.presentation.screens.UserSignInViewModel
import com.pschat.pschatapp.auth.presentation.screens.UserSignUpViewModel
import com.pschat.pschatapp.util.DialogContents
import com.pschat.pschatapp.util.UiEvent
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserAuthRoute(
    signInViewModel: UserSignInViewModel = koinViewModel(),
    signUpViewModel: UserSignUpViewModel = koinViewModel(),
    googleSignInViewModel: GoogleSignInViewModel = koinViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
) {
    val snackBarHost = remember { SnackbarHostState() }
    var dialogContents = remember { DialogContents("", null) }
    var isDialogOpen by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f,
        pageCount = { 2 },
    )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHost) },
    ) { padding ->

        LaunchedEffect(key1 = signUpViewModel) {
            signUpViewModel.effect.collect { event ->
                when (event) {
                    is UiEvent.ShowSnackBar -> {
                        snackBarHost.showSnackbar(event.title)
                    }

                    is UiEvent.ShowDialog -> {
                        isDialogOpen = true
                        dialogContents =
                            DialogContents(title = event.title, desc = event.description)
                    }

                    is UiEvent.NavigateToEditProfile -> {
                        onNavigateToEditProfile()
                    }

                    else -> {}
                }
            }
        }
        LaunchedEffect(key1 = signInViewModel) {
            signInViewModel.effect.collect { event ->
                when (event) {
                    is UiEvent.ShowSnackBar -> {
                        snackBarHost.showSnackbar(event.title)
                    }

                    is UiEvent.ShowDialog -> {
                        isDialogOpen = true
                        dialogContents =
                            DialogContents(title = event.title, desc = event.description)
                    }

                    else -> {}
                }
            }
        }
        LaunchedEffect(key1 = googleSignInViewModel) {
            googleSignInViewModel.googleAuthFlow.collectLatest { event ->
                when (event) {
                    is UiEvent.ShowSnackBar -> {
                        snackBarHost.showSnackbar(event.title)
                    }

                    is UiEvent.ShowDialog -> {
                        isDialogOpen = true
                        dialogContents =
                            DialogContents(title = event.title, desc = event.description)
                    }

                    else -> {}
                }
            }
        }
        if (isDialogOpen) {
            AlertDialog(
                onDismissRequest = { isDialogOpen = !isDialogOpen },
                confirmButton = {
                    Button(onClick = { isDialogOpen = !isDialogOpen }) {
                        Text(text = "Ok I got it")
                    }
                },
                titleContentColor = MaterialTheme.colorScheme.primary,
                title = { Text(text = dialogContents.title) },
                text = { Text(text = dialogContents.desc ?: "") },
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            HorizontalPager(
                beyondViewportPageCount = 2,
                state = pager,
                userScrollEnabled = false,
            ) {
                when (it) {
                    0 -> SignInRoute(
                        onSignUpClick = {
                            scope.launch {
                                pager.animateScrollToPage(page = 1)
                            }
                        },
                        onNavigateToHome = {
                            onNavigateToHome()
                        },
                    )

                    1 -> SignUpRoute(
                        onSignInClick = {
                            scope.launch {
                                pager.animateScrollToPage(page = 0)
                            }
                        },
                        onNavigateToHome = {
                            onNavigateToHome()
                        },
                        onNavigateToEditProfile = onNavigateToEditProfile

                    )
                }
            }
        }

    }
}
