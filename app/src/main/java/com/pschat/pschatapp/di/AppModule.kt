package com.pschat.pschatapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.auth.api.identity.Identity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import com.pschat.pschatapp.auth.data.repository.UserAuthRepositoryImpl
import com.pschat.pschatapp.auth.domain.repository.UserAuthRepository
import com.pschat.pschatapp.auth.presentation.screens.GoogleSignInViewModel
import com.pschat.pschatapp.auth.presentation.screens.UserSignInViewModel
import com.pschat.pschatapp.auth.presentation.screens.UserSignUpViewModel
import com.pschat.pschatapp.data.local.AppDatabase
import com.pschat.pschatapp.data.remote.FirebaseRemoteSource
import com.pschat.pschatapp.data.repository.ChatsRepositoryImpl
import com.pschat.pschatapp.data.repository.FriendshipRepositoryImpl
import com.pschat.pschatapp.data.repository.MainRepositoryImpl
import com.pschat.pschatapp.data.repository.MessageRepositoryImpl
import com.pschat.pschatapp.data.repository.SettingsRepositoryImpl
import com.pschat.pschatapp.data.repository.StoryRepositoryImpl
import com.pschat.pschatapp.data.repository.UserProfileRepositoryImpl
import com.pschat.pschatapp.data.repository.UserSearchRepositoryImpl
import com.pschat.pschatapp.domain.repository.ChatsRepository
import com.pschat.pschatapp.domain.repository.FriendshipRepository
import com.pschat.pschatapp.domain.repository.MainRepository
import com.pschat.pschatapp.domain.repository.MessageRepository
import com.pschat.pschatapp.domain.repository.SettingsRepository
import com.pschat.pschatapp.domain.repository.StoryRepository
import com.pschat.pschatapp.domain.repository.UserProfileRepository
import com.pschat.pschatapp.domain.repository.UserRepository
import com.pschat.pschatapp.presentation.activity.MainViewModel
import com.pschat.pschatapp.presentation.screen.chats.ChatsViewModel
import com.pschat.pschatapp.presentation.screen.conversation.ConversationViewModel
import com.pschat.pschatapp.presentation.screen.friend_list.FriendListViewModel
import com.pschat.pschatapp.presentation.screen.friends.FriendRequestViewModel
import com.pschat.pschatapp.presentation.screen.profile.EditProfileViewModel
import com.pschat.pschatapp.presentation.screen.profile.ProfileViewModel
import com.pschat.pschatapp.presentation.screen.search.UserSearchViewModel
import com.pschat.pschatapp.presentation.screen.settings.SettingsViewModel
import com.pschat.pschatapp.presentation.screen.story.StoryViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { Firebase.auth }
    single { Firebase.firestore }
    single { Firebase.database }
    single { Firebase.storage }
    single { Identity.getSignInClient(androidContext()) }
    single { FirebaseRemoteSource(get(), get(), get()) }


    // Database
    single { AppDatabase.getDatabase(androidContext()) }
    single { get<AppDatabase>().messageDao() }
    single { get<AppDatabase>().chatsDao() }
    single { get<AppDatabase>().userDao() }


    single<SettingsRepository> { SettingsRepositoryImpl(androidContext()) }

    single<MainRepository> { MainRepositoryImpl(get()) }
    single<UserAuthRepository> { UserAuthRepositoryImpl(get()) }
    single<ChatsRepository> { ChatsRepositoryImpl(get(), get(), get(), get(), androidContext()) }
    single<MessageRepository> { MessageRepositoryImpl(get(), get(), get(), get(), androidContext()) }
    single<UserProfileRepository> { UserProfileRepositoryImpl(get(), get(), get()) }
    single<FriendshipRepository> { FriendshipRepositoryImpl(get(), get(), get()) }
    single<StoryRepository> { StoryRepositoryImpl(get(), get(), get()) }
    single<UserRepository> { UserSearchRepositoryImpl(get(), get()) }

    viewModel { MainViewModel(get(), get(), get()) }
    viewModel { UserSignInViewModel(get(), get()) }
    viewModel { UserSignUpViewModel(get(), get()) }
    viewModel { GoogleSignInViewModel(get(), get(), get()) }

    viewModel { ChatsViewModel(get()) }
    viewModel { ConversationViewModel(get(), get()) }
    viewModel { FriendListViewModel(get()) }
    viewModel { FriendRequestViewModel(get(),get(),get()) }
    viewModel { ProfileViewModel(get(), get(), get()) }
    viewModel { StoryViewModel(get(), get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { UserSearchViewModel(get()) }
    viewModel { EditProfileViewModel(get()) }
}
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("login")
