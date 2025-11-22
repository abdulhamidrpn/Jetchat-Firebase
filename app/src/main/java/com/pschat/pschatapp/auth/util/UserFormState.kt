package com.pschat.pschatapp.auth.util

import com.pschat.pschatapp.auth.domain.models.UserAuthModel
import com.pschat.pschatapp.domain.model.User

data class UserFormState(
    val displayName: String = "",
    val nameMessage: String? = null,
    val email: String = "",
    val emailMessage: String? = null,
    val password: String = "",
    val passwordMessage: String? = null,
    val isLoading: Boolean = false,
    val isDataValid: Boolean = false,
) {
    fun toUserModel(): User {
        return User(
            userId = "", // will be filled by Firebase Auth UID
            displayName = displayName,
            email = email,
            avatarUrl = null,
        )
    }

    fun toModel(): UserAuthModel {
        return UserAuthModel(
            email = email.trim(),
            password = password.trim(),
        )
    }
}

