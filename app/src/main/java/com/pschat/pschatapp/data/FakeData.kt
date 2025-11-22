package com.pschat.pschatapp.data

import android.net.Uri
import android.util.Log
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.ChatType
import com.pschat.pschatapp.domain.model.DeliveryStatus
import com.pschat.pschatapp.domain.model.LocationShare
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.MessageType
import com.pschat.pschatapp.domain.model.Presence
import com.pschat.pschatapp.domain.model.PresenceState
import com.pschat.pschatapp.domain.model.Story
import com.pschat.pschatapp.domain.model.StoryType
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.presentation.screen.conversation.ConversationUiState
import com.pschat.pschatapp.presentation.screen.profile.ProfileScreenState


fun createDemoUsers(): List<User> {
    Log.d("TAG", "createDemoUsers: Called")
    val names = mutableListOf<String>()
    repeat(100) {
        names.add(generateMuslimNames())
    }

    return names.mapIndexed { index, name ->
        User(
            userId = index.toString(),
            displayName = name,
            avatarUrl = when {
                index % 3 == 0 -> "https://api.dicebear.com/9.x/lorelei/svg?seed=${Uri.encode(name)}"
                index % 5 == 0 -> "https://api.dicebear.com/9.x/bottts/svg?seed=${Uri.encode(name)}"
                index % 7 == 0 -> "https://api.dicebear.com/9.x/pixel-art/svg?seed=${Uri.encode(name)}"
                else -> "https://randomuser.me/api/portraits/men/$index.jpg"
            },
            presence = if (index % 2 == 0) Presence() else Presence(
                state = PresenceState.Online,
                lastActiveEpochMs = System.currentTimeMillis() - (index * 60 * 1000L),
            ),
            statusMessage = "Hey! I’m $name",
        )
    }
}


object DemoData {
    val demoConversationState = ConversationUiState(

    )

    val demoUser = User(
        userId = "user_123",
        displayName = "John Doe",
        avatarUrl = null,
        statusMessage = "Hey there! I'm using PSChat",
        presence = Presence(
            state = PresenceState.Online,
            lastActiveEpochMs = System.currentTimeMillis(),
        ),
    )

    val demoOpponent = User(
        userId = "user_456",
        displayName = "Jane Smith",
        avatarUrl = null,
        statusMessage = "Available for chat",
        presence = Presence(
            state = PresenceState.Online,
            lastActiveEpochMs = System.currentTimeMillis(),
        ),
    )

    val demoUsers = listOf(
        demoUser,
        demoOpponent,
        User(
            userId = "user_789",
            displayName = "Alice Johnson",
            avatarUrl = null,
            statusMessage = "Busy",
            presence = Presence(
                state = PresenceState.Offline,
                lastActiveEpochMs = System.currentTimeMillis() - 3600000, // 1 hour ago
            ),
        ),
        User(
            userId = "user_101",
            displayName = "Bob Brown",
            avatarUrl = null,
            statusMessage = "At the gym",
            presence = Presence(
                state = PresenceState.Away,
                lastActiveEpochMs = System.currentTimeMillis() - 600000, // 10 minutes ago
            ),
        ),
    )
    val userAli = demoUser
    val userFatima = demoOpponent

    val directChat = Chat(
        chatId = "chat_1",
        type = ChatType.Direct,
        members = listOf(userAli, userFatima),
        chatName = "Ali & Fatima",
        lastMessage = Message(
            messageId = "msg_1",
            senderId = "1",
            text = "Hello Fatima!",
            createdAt = System.currentTimeMillis(),
        ),
        unreadCountByUserId = mapOf("2" to 1),
    )

    val groupChat = Chat(
        chatId = "chat_2",
        type = ChatType.Group,
        members = listOf(userAli, userFatima),
        chatName = "Study Group",
        lastMessage = Message(
            messageId = "msg_2",
            senderId = "2",
            text = "See you tomorrow!",
            createdAt = System.currentTimeMillis(),
        ),
        unreadCountByUserId = mapOf("1" to 0, "2" to 0),
    )

    val demoChats = listOf(
        directChat,
        groupChat,
    )
    val demoMessages = listOf(
        Message(
            messageId = "msg_1",
            senderId = "user_456",
            messageType = MessageType.Text,
            text = "Hey! How are you doing?",
            createdAt = System.currentTimeMillis() - 3600000,
            deliveryStatus = DeliveryStatus.Read,
        ),
        Message(
            messageId = "msg_2",
            senderId = "user_123",
            messageType = MessageType.Text,
            text = "I'm doing great! Thanks for asking. How about you?",
            createdAt = System.currentTimeMillis() - 3500000,
            deliveryStatus = DeliveryStatus.Read,
        ),
        Message(
            messageId = "msg_3",
            senderId = "user_456",
            messageType = MessageType.Text,
            text = "Pretty good! Just working on some new projects. Want to grab coffee sometime?",
            createdAt = System.currentTimeMillis() - 3400000,
            deliveryStatus = DeliveryStatus.Read,
        ),
        Message(
            messageId = "msg_4",
            senderId = "user_123",
            messageType = MessageType.Text,
            text = "That sounds great! How about tomorrow at 2 PM?",
            createdAt = System.currentTimeMillis() - 3300000,
            deliveryStatus = DeliveryStatus.Read,
        ),
        Message(
            messageId = "msg_5",
            senderId = "user_456",
            messageType = MessageType.Text,
            text = "Perfect! See you then 😊",
            createdAt = System.currentTimeMillis() - 3200000,
            deliveryStatus = DeliveryStatus.Read,
        ),
        Message(
            messageId = "msg_6",
            senderId = "user_123",
            messageType = MessageType.Text,
            text = "Great! Looking forward to it!",
            createdAt = System.currentTimeMillis() - 1000000,
            deliveryStatus = DeliveryStatus.Sent,
        ),
    )

    val demoStories = listOf(
        Story(
            storyId = "story_1",
            ownerUserId = "user_456",
            mediaUrl = "https://example.com/story1.jpg",
            type = StoryType.Image,
            caption = "Beautiful sunset today! 🌅",
            createdAtEpochMs = System.currentTimeMillis() - 3600000,
            expiresAtEpochMs = System.currentTimeMillis() + 82800000, // 23 hours from now
            reactionsByUserId = mapOf("user_123" to "❤️", "user_789" to "😍"),
            views = mapOf("user_123" to System.currentTimeMillis() - 1800000, "user_789" to System.currentTimeMillis() - 900000),
        ),
        Story(
            storyId = "story_2",
            ownerUserId = "user_789",
            mediaUrl = "https://example.com/story2.mp4",
            type = StoryType.Video,
            caption = "Morning workout complete! 💪",
            createdAtEpochMs = System.currentTimeMillis() - 7200000,
            expiresAtEpochMs = System.currentTimeMillis() + 79200000, // 22 hours from now
            reactionsByUserId = mapOf("user_123" to "🔥", "user_456" to "💪"),
            views = mapOf("user_123" to System.currentTimeMillis() - 3600000, "user_456" to System.currentTimeMillis() - 1800000),
        ),
    )

    val demoPresence = Presence(
        state = PresenceState.Online,
        lastActiveEpochMs = System.currentTimeMillis(),
    )

    val demoLocation = LocationShare.from(
        lat = 40.7128,
        lng = -74.0060,
        accuracyMeters = 10,
        label = "Central Park, New York",
    )
}


val colleagueProfile = ProfileScreenState(
    userId = "12345",
    photo = "https://randomuser.me/api/portraits/men/1.jpg",
    status = "Away",
    displayName = "taylor",
    position = "Senior Android Dev at Openlane",
    twitter = "twitter.com/taylorbrookscodes",
    timeZone = "12:25 AM local time (Eastern Daylight Time)",
    commonChannels = "2",
)
val meProfile = ProfileScreenState(
    userId = "me",
    photo = "https://randomuser.me/api/portraits/women/1.jpg",
    status = "Online",
    displayName = "aliconors",
    position = "Senior Android Dev at Yearin\nGoogle Developer Expert",
    twitter = "twitter.com/aliconors",
    timeZone = "In your timezone",
    commonChannels = null,
)

object EMOJIS {
    // EMOJI 15
    const val EMOJI_PINK_HEART = "\uD83E\uDE77"

    // EMOJI 14 🫠
    const val EMOJI_MELTING = "\uD83E\uDEE0"

    // ANDROID 13.1 😶‍🌫️
    const val EMOJI_CLOUDS = "\uD83D\uDE36\u200D\uD83C\uDF2B️"

    // ANDROID 12.0 🦩
    const val EMOJI_FLAMINGO = "\uD83E\uDDA9"

    // ANDROID 12.0  👉
    const val EMOJI_POINTS = " \uD83D\uDC49"
}


fun generateMuslimNames(): String {
    val firstNames = listOf(
        "Abdullah", "Ahmed", "Omar", "Hassan", "Hussain",
        "Yusuf", "Ibrahim", "Ismail", "Khalid", "Bilal",
        "Ali", "Muhammad", "Mustafa", "Suleiman", "Zaid",
    )

    val lastNames = listOf(
        "Rahman", "Karim", "Farooq", "Qureshi", "Ansari",
        "Chowdhury", "Khan", "Haque", "Siddiqui", "Hashmi",
        "Rashid", "Malik", "Naseem", "Jamil", "Anwar",
    )
    val first = firstNames.random()
    val last = lastNames.random()
    val name = "$first $last"

    return name
}


