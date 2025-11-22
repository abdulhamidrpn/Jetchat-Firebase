package com.pschat.pschatapp.data.mappings


import com.google.gson.Gson
import com.pschat.pschatapp.data.local.entity.MessageEntity
import com.pschat.pschatapp.data.remote.dto.MessageDto
import com.pschat.pschatapp.domain.model.Message

private val gson = Gson()

// ---------------- Message mappers ----------------
fun Message.toEntity(): MessageEntity = MessageEntity(
    messageId = messageId,
    chatId = chatId,
    senderId = senderId,
    text = text,
    mediaUrl = mediaUrl,
    location = location,
    mentions = mentions,
    fileSize = fileSize,
    duration = duration,
    createdAt = createdAt,
    reactions = reactions,
    messageType = messageType,
    deliveryStatus = deliveryStatus,
    readBy = readBy,
)

fun MessageEntity.toDomain(): Message = Message(
    chatId = chatId,
    messageId = messageId,
    senderId = senderId,
    text = text,
    mediaUrl = mediaUrl,
    location = location,
    mentions = mentions,
    fileSize = fileSize,
    duration = duration,
    createdAt = createdAt,
    reactions = reactions,
    messageType = messageType,
    deliveryStatus = deliveryStatus,
    readBy = readBy,
)

fun Message.toDto(): MessageDto = MessageDto(
    messageId = messageId,
    senderId = senderId,
    text = text,
    mediaUrl = mediaUrl,
    location = location,
    mentions = mentions,
    fileSize = fileSize,
    duration = duration,
    createdAt = createdAt,
    reactions = reactions,
    messageType = messageType.name.lowercase(),
    deliveryStatus = deliveryStatus.name.lowercase(),
    readBy = readBy,
)

