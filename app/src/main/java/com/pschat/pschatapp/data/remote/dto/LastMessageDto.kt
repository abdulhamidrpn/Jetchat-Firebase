package com.pschat.pschatapp.data.remote.dto

import com.pschat.pschatapp.domain.model.DeliveryStatus


data class LastMessageDto(
    val text: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val isFromMe: Boolean = true,
    val deliveryStatus: String = DeliveryStatus.Read.name,
) {

    fun toMap(): Map<String, Any?> = mapOf(
        "text" to text,
        "senderId" to senderId,
        "receiverId" to receiverId,
        "isFromMe" to isFromMe,
        "deliveryStatus" to deliveryStatus,
    )
}
