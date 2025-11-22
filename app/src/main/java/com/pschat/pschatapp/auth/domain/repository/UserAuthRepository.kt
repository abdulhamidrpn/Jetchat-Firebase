package com.pschat.pschatapp.auth.domain.repository

import com.pschat.pschatapp.auth.domain.models.UserAuthModel
import com.pschat.pschatapp.util.Resource
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface UserAuthRepository {

    suspend fun signInUsingEmailAndPassword(user: UserAuthModel): Flow<Resource<FirebaseUser>>

    suspend fun signUpUsingEmailAndPassword(user: UserAuthModel): Flow<Resource<FirebaseUser>>

    suspend fun signAnonymously(): Resource<FirebaseUser>

    suspend fun signInWithGoogle(authCredential: AuthCredential): Flow<Resource<FirebaseUser>>
    fun getUserId() : String?
    fun getUser() : FirebaseUser?
    fun logout()
}