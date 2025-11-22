package com.pschat.pschatapp.domain.repository

import androidx.paging.PagingData
import com.pschat.pschatapp.data.local.entity.MessageEntity
import com.pschat.pschatapp.domain.model.Chat
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    // Observe chat summaries for home screen (from Room)
    val currentUserId: String

    // Send message (writes to Room & RTDB)
    suspend fun sendMessage(chat: Chat)

    // Listen to messages for a chat (populate Room)
    fun startChatListenerOnline(chatId: String)

    fun observePagedMessages(chatId: String, pageSize: Int): Flow<PagingData<MessageEntity>>

    suspend fun markChatMessagesAsRead(chatId: String, currentUserId: String)

    suspend fun setTyping(chatId: String, userId: String, typing: Boolean)

    fun observeTyping(chatId: String, userId: String): Flow<Boolean>
}
