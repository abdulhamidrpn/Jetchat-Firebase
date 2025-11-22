package com.pschat.pschatapp.data.remote.dto

import com.google.firebase.firestore.IgnoreExtraProperties
import com.pschat.pschatapp.domain.model.ChatType
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.User

@IgnoreExtraProperties
data class ChatDto(
    val chatId: String,
    val type: String = ChatType.Direct.name,
    val members: List<User> = emptyList(),
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val lastMessage: MessageDto = MessageDto(),
    val chatName: String = "", // For group chats or direct chats if no custom name is set
    val chatImageUrl: String? = null, // For group chats or direct chats if no custom image is set
    val unreadCountByUserId: Map<String, Int> = emptyMap(),
) {

    fun toMap(): Map<String, Any?> = mapOf(
        "chatId" to chatId,
        "type" to type,
        "members" to members,
        "createdAtEpochMs" to createdAtEpochMs,
        "lastMessage" to lastMessage.toMap(),
        "chatName" to chatName,
        "chatImageUrl" to chatImageUrl,
        "unreadCountByUserId" to unreadCountByUserId,
    )
}