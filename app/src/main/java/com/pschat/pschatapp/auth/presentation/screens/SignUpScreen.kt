package com.pschat.pschatapp.auth.presentation.screens


import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pschat.pschatapp.R
import com.pschat.pschatapp.auth.util.UserFormEvents
import com.pschat.pschatapp.auth.util.UserFormState
import com.pschat.pschatapp.util.UiEvent
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun SignUpRoute(
    onSignInClick: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    viewModel: UserSignUpViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var dialogMessage by remember { mutableStateOf<Pair<String, String?>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is UiEvent.ShowSnackBar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }

                is UiEvent.ShowDialog -> {
                    dialogMessage = effect.title to effect.description
                }

                is UiEvent.NavigateToHome -> onNavigateToHome()

                is UiEvent.NavigateToEditProfile -> onNavigateToEditProfile()

                else -> Unit
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->

        SignUpScreen(
            modifier = Modifier.padding(padding),
            state = state,
            onEvent = { viewModel.onEvent(it) },
            onSignInClick = onSignInClick,
        )

        // Dialog
        dialogMessage?.let { (title, desc) ->
            AlertDialog(
                onDismissRequest = { dialogMessage = null },
                title = { Text(title, fontWeight = FontWeight.Bold) },
                text = { if (!desc.isNullOrBlank()) Text(desc) },
                confirmButton = {
                    TextButton(onClick = { dialogMessage = null }) {
                        Text("OK")
                    }
                },
            )
        }
    }
}

@Composable
fun SignUpScreen(
    state: UserFormState,
    onEvent: (UserFormEvents) -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Email
        TextField(
            value = state.email,
            onValueChange = { onEvent(UserFormEvents.EmailChanged(it)) },
            label = { Text("Email") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = state.emailMessage != null,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (state.emailMessage != null)
                        Modifier.border(2.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(10.dp))
                    else Modifier,
                ),
        )
        if (state.emailMessage != null) {
            Text(
                text = state.emailMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Password
        TextField(
            value = state.password,
            onValueChange = { onEvent(UserFormEvents.PasswordChanged(it)) },
            label = { Text("Password") },
            leadingIcon = { Icon(painterResource(R.drawable.lock), null) },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    if (isPasswordVisible)
                        Icon(painterResource(R.drawable.eye), contentDescription = "Hide")
                    else
                        Icon(painterResource(R.drawable.eye_open), contentDescription = "Show")
                }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = state.passwordMessage != null,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (state.passwordMessage != null)
                        Modifier.border(2.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(10.dp))
                    else Modifier,
                ),
        )
        if (state.passwordMessage != null) {
            Text(
                text = state.passwordMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sign Up Button
        Button(
            onClick = { onEvent(UserFormEvents.FormSubmit) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !state.isLoading,
            shape = RoundedCornerShape(12.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.padding(2.dp),
                )
            } else {
                Text("Sign Up")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(
            onClick = onSignInClick,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                        append("Already have an account? ")
                    }
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                        ),
                    ) {
                        append("Sign In")
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpPreview() {
    MaterialTheme {
        SignUpScreen(
            state = UserFormState(
                email = "demo@email.com",
                password = "123456",
                isLoading = false,
            ),
            onEvent = {},
            onSignInClick = {},
        )
    }
}
