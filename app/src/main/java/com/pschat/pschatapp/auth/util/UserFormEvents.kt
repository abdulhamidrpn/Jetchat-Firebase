package com.pschat.pschatapp.auth.util

sealed class UserFormEvents {
    data class NameChanged(val name: String) : UserFormEvents()
    data class EmailChanged(val email: String) : UserFormEvents()
    data class PasswordChanged(val password: String) : UserFormEvents()
    object FormSubmit : UserFormEvents()
}