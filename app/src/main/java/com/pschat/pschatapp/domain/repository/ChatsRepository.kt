package com.pschat.pschatapp.domain.repository

import androidx.paging.PagingData
import com.pschat.pschatapp.data.local.entity.ChatEntity
import com.pschat.pschatapp.domain.model.User
import kotlinx.coroutines.flow.Flow

interface ChatsRepository {
    // Observe chat summaries for home screen (from Room)
    val currentUserId: String
    fun observeChats(pageSize: Int): Flow<PagingData<ChatEntity>>
    fun queryChats(query: String): Flow<List<ChatEntity>>
    fun observeFriends(): Flow<List<User>>

    // Start listening to Firestore chats updates Room cache
    fun startChatObserverOnline(currentUserId: String)
}
