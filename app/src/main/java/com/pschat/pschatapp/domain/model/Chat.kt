package com.pschat.pschatapp.domain.model

import android.os.Parcelable
import com.pschat.pschatapp.presentation.activity.NavActivity
import kotlinx.parcelize.Parcelize

/*Latest Chat list in Home Page*/
@Parcelize
data class Chat(
    val chatId: String,
    val type: ChatType = ChatType.Direct,
    val members: List<User> = emptyList(), // List of users in the chat
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val lastMessage: Message = Message(),
    val chatName: String = "", // For group chats or direct chats if no custom name is set
    val chatImageUrl: String? = null, // For group chats or direct chats if no custom image is set
    val unreadCountByUserId: Map<String, Int> = emptyMap(),
) : Parcelable {
    val isGroupChat: Boolean
        get() = type == ChatType.Group
    val isChatSeen: Boolean
        get() = unreadCountByUserId.values.all { it == 0 }

    val isFromMe: Boolean
        get() = lastMessage.isFromMe

    val otherUser: User?
        get() = if (type == ChatType.Direct) {
            members.firstOrNull { it.userId != NavActivity.currentUser.userId }
        } else {
            null
        }
    val currentUser: User?
        get() = if (type == ChatType.Direct) {
            members.firstOrNull { it.userId == NavActivity.currentUser.userId }
        } else {
            null
        }

    val timestamp: String
        get() {
            val currentTime = System.currentTimeMillis()
            val difference = currentTime - lastMessage.createdAt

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

    val lastMessageText: String
        get() {
            return when (lastMessage?.messageType) {
                MessageType.Text -> lastMessage.text ?: ""
                MessageType.Image -> "📷 Photo"
                MessageType.Video -> "📹 Video"
                MessageType.Audio -> "🎤 Voice Message"
                MessageType.File -> "📎 File"
                MessageType.Gif -> "🎞️ GIF"
                MessageType.Location -> "🎞️ Location"
                else -> ""
            }
        }
}



