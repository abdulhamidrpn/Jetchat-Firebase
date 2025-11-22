package com.pschat.pschatapp.core.auth.util

//import com.google.firebase.auth.FirebaseUser

sealed class UserLoginStatus {
    object UserLoggerOut : UserLoginStatus()
    data class UserLoggedIn(val user: User?) : UserLoginStatus()
}
