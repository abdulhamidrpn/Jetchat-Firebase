package com.pschat.pschatapp.auth.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pschat.pschatapp.R
import com.pschat.pschatapp.auth.util.UserFormEvents
import com.pschat.pschatapp.auth.util.UserFormState
import com.pschat.pschatapp.util.UiEvent
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun SignInRoute(
    onSignUpClick: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: UserSignInViewModel = koinViewModel(),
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

                else -> Unit
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        SignInScreen(
            state = state,
            onEvent = { viewModel.onEvent(it) },
            onSignUpClick = onSignUpClick,
            modifier = Modifier.padding(padding),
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
fun SignInScreen(
    state: UserFormState,
    onEvent: (UserFormEvents) -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            )
            .padding(20.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // App Logo or Header
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "PS Chat Logo",
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally),
                contentScale = ContentScale.Fit,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Welcome Back 👋",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Text(
                text = "Sign in to continue to PS Chat",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Email Field
            TextField(
                value = state.email,
                onValueChange = { onEvent(UserFormEvents.EmailChanged(it)) },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = androidx.compose.ui.text.input.KeyboardType.Email),
                isError = state.emailMessage != null,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        if (state.emailMessage != null) 2.dp else 0.dp,
                        if (state.emailMessage != null) MaterialTheme.colorScheme.error else Color.Transparent,
                        RoundedCornerShape(10.dp),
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

            // Password Field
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
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
                isError = state.passwordMessage != null,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        if (state.passwordMessage != null) 2.dp else 0.dp,
                        if (state.passwordMessage != null) MaterialTheme.colorScheme.error else Color.Transparent,
                        RoundedCornerShape(10.dp),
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

            // Sign In Button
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
                        modifier = Modifier.size(24.dp),
                    )
                } else {
                    Text("Sign In", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Divider with OR
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Divider(Modifier.weight(1f))
                Text(" OR ", style = MaterialTheme.typography.bodySmall)
                Divider(Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Google Sign-In
            OutlinedButton(
                onClick = { /* Google Auth */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.icons8_google),
                    contentDescription = "Google Icon",
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign in with Google")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sign Up
            TextButton(
                onClick = onSignUpClick,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                            append("Don't have an account? ")
                        }
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline,
                            ),
                        ) {
                            append("Sign Up")
                        }
                    },
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun SignInPreview() {
    MaterialTheme {
        SignInScreen(
            state = UserFormState(
                email = "demo@email.com",
                password = "123456",
                isLoading = false,
            ),
            onEvent = {},
            onSignUpClick = {},
        )
    }
}

/*

@Composable
fun SignInRoute(
    onSignUpClick: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: UserSignInViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()



    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is UiEvent.ShowSnackBar -> {

                }

                is UiEvent.ShowDialog -> {
                    // TODO: Show toast
                }

                is UiEvent.NavigateToHome -> {
                    onNavigateToHome()
                }

                is UiEvent.NavigateBack -> {
                    // TODO: Show toast
                }

                is UiEvent.NavigateToEditProfile -> {

                }
            }
        }
    }

    SignInScreen(
        state = state,
        onEvent = { viewModel.onEvent(it) },
        onSignUpClick = onSignUpClick,
    )
}


@Composable
fun SignInScreen(
    state: UserFormState,
    onEvent: (UserFormEvents) -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        Text(text = "Login", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = state.email,
            onValueChange = { onEvent(UserFormEvents.EmailChanged(it)) },
            label = { Text("Email") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = state.emailMessage != null,
            colors = TextFieldDefaults.colors().copy(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                errorIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (state.emailMessage != null)
                        Modifier.border(2.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(10.dp))
                    else Modifier,
                ),
        )

        Spacer(modifier = Modifier.height(8.dp))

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
            colors = TextFieldDefaults.colors().copy(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                errorIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (state.passwordMessage != null)
                        Modifier.border(2.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(10.dp))
                    else Modifier,
                ),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onEvent(UserFormEvents.FormSubmit); },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !state.isLoading,
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.padding(2.dp),
                )
            } else {
                Text("Sign In")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .padding(4.dp)
                .wrapContentHeight(),
            contentAlignment = Alignment.Center,
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.secondary)
            Text(
                text = "OR",
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface),
            )
        }
        OutlinedButton(
            onClick = {},
            modifier = modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
            Icon(
                painter = painterResource(R.drawable.icons8_google),
                contentDescription = "Google Icon",
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Sign With Google")

        }

        Spacer(modifier = Modifier.height(2.dp))

        TextButton(
            onClick = onSignUpClick,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                        append("Don't have an account? ")
                    }
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                        ),
                    ) {
                        append("Sign Up")
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignInPreview() {
    MaterialTheme {
        SignInScreen(
            state = UserFormState(
                email = "demo@email.com",
                password = "123456",
                isLoading = false,
            ),
            onEvent = {},
            onSignUpClick = {},
        )
    }
}
*/

