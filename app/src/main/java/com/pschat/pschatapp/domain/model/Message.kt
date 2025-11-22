package com.pschat.pschatapp.domain.model

import android.os.Parcelable
import com.pschat.pschatapp.presentation.activity.NavActivity.Companion.currentUser
import kotlinx.parcelize.Parcelize

@Parcelize
data class Message(
    val chatId: String = "",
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
    val messageType: MessageType = MessageType.Text,
    val deliveryStatus: DeliveryStatus = DeliveryStatus.Sent,
) : Parcelable {

    val isFromMe: Boolean = senderId == currentUser.userId

    val authorName: String
        get() = if (isFromMe) "You" else "Opponent"

    val authorImage: String
        get() = if (isFromMe) currentUser.avatarUrl ?: "" else "https://randomuser.me/api/por"

    val timestamp: String
        get() {
            val currentTime = System.currentTimeMillis()
            val difference = currentTime - createdAt

            val seconds = difference / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            return when {
                seconds < 60 -> "Just now"
                minutes < 60 -> "$minutes min${if (minutes > 1) "s" else ""} ago"
                hours < 24 -> "$hours hour${if (hours > 1) "s" else ""} ago"
                days == 1L -> "Yesterday"
                days < 7 -> "$days day${if (days > 1) "s" else ""} ago"
                days < 30 -> "${days / 7} week${if (days / 7 > 1) "s" else ""} ago"
                days < 365 -> "${days / 30} month${if (days / 30 > 1) "s" else ""} ago"
                else -> "${days / 365} year${if (days / 365 > 1) "s" else ""} ago"
            }
        }
}