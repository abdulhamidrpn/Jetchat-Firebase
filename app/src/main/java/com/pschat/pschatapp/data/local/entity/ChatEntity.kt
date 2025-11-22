package com.pschat.pschatapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pschat.pschatapp.domain.model.ChatType
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.User

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val chatId: String,
    val type: ChatType, // ChatType.name
    val members: List<User> = emptyList(), // list of users -> JSON
    val createdAtEpochMs: Long,
    val lastMessage: Message = Message(), // LastMessage as JSON
    val chatName: String = "",
    val chatImageUrl: String?,
    val unreadCountByUserId: Map<String, Int> = emptyMap(), // map userId -> int as JSON
) {
}