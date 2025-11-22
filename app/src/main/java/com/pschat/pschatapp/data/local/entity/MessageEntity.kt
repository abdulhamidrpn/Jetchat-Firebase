package com.pschat.pschatapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pschat.pschatapp.domain.model.DeliveryStatus
import com.pschat.pschatapp.domain.model.LocationShare
import com.pschat.pschatapp.domain.model.MessageType


@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val messageId: String,
    val chatId: String,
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
    val messageType: MessageType = MessageType.Text,
    val deliveryStatus: DeliveryStatus = DeliveryStatus.Sent
) {

}
