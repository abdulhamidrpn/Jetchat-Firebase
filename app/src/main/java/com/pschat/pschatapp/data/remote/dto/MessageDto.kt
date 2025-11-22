package com.pschat.pschatapp.data.remote.dto

import com.pschat.pschatapp.domain.model.DeliveryStatus
import com.pschat.pschatapp.domain.model.LocationShare
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.MessageType

data class MessageDto(
    val messageId: String = "",
    val senderId: String = "",
    val text: String? = null,
    val mediaUrl: String? = null,
    val location: LocationShare? = null,
    val mentions: List<String> = emptyList(),
    val fileSize: Long? = null,
    val duration: Int? = null, // voice/video length
    val createdAt: Long = System.currentTimeMillis(),
    val reactions: Map<String, String> = emptyMap(), // userId -> emoji
    val readBy: Map<String, String> = emptyMap(), // userId -> Timestamp
    val messageType: String = "",
    val deliveryStatus: String = "",
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "messageId" to messageId,
        "senderId" to senderId,
        "text" to text,
        "mentions" to mentions,
        "mediaUrl" to mediaUrl,
        "fileSize" to fileSize,
        "duration" to duration,
        "createdAt" to createdAt,
        "reactions" to reactions,
        "readBy" to readBy,
        "type" to messageType,
        "status" to deliveryStatus,
        "location" to location,
    )

    fun toDomain(): Message = Message(
        messageId = messageId,
        senderId = senderId,
        text = text,
        mentions = mentions,
        mediaUrl = mediaUrl,
        fileSize = fileSize,
        duration = duration,
        createdAt = createdAt,
        reactions = reactions,
        messageType = MessageType.valueOf(messageType),
        deliveryStatus = DeliveryStatus.valueOf(deliveryStatus),
    )
}
