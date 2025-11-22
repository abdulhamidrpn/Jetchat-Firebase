package com.pschat.pschatapp.data.mappings

import com.pschat.pschatapp.data.local.entity.ChatEntity
import com.pschat.pschatapp.data.remote.dto.ChatDto
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.ChatType
import com.pschat.pschatapp.domain.model.Message


// ---------------- Chat mappers ----------------
fun Chat.toEntity(): ChatEntity = ChatEntity(
    chatId = chatId,
    type = type,
    members = members,
    createdAtEpochMs = createdAtEpochMs,
    lastMessage = lastMessage,
    chatName = chatName,
    chatImageUrl = chatImageUrl,
    unreadCountByUserId = unreadCountByUserId,
)

fun ChatEntity.toDomain(): Chat = Chat(
    chatId = chatId,
    type = type,
    members = members,
    createdAtEpochMs = createdAtEpochMs,
    lastMessage = lastMessage,
    chatName = chatName,
    chatImageUrl = chatImageUrl,
    unreadCountByUserId = unreadCountByUserId,
)

fun ChatDto.toDomain(): Chat = Chat(
    chatId = chatId,
    type = type.let { ChatType.valueOf(it) },
    members = members,
    createdAtEpochMs = createdAtEpochMs,
    lastMessage = lastMessage.toDomain(),
    chatName = chatName,
    chatImageUrl = chatImageUrl,
    unreadCountByUserId = unreadCountByUserId,
)

fun Chat.toDto(): ChatDto = ChatDto(
    chatId = chatId,
    type = type.name,
    members = members,
    createdAtEpochMs = createdAtEpochMs,
    lastMessage = lastMessage.toDto(),
    chatName = chatName,
    chatImageUrl = chatImageUrl,
    unreadCountByUserId = unreadCountByUserId,
)