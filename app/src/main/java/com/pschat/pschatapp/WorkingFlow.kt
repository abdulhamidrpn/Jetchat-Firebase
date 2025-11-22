package com.pschat.pschatapp
/*
23/9 -> Updated Sent message Flow with WorkManager
24/9 -> Update Chat screen to use MVI + Flow + Room + Firebase RTDB + Firestore
29/9 -> Preview complete app architecture Screen and other details



Firestore ↔ DTO ↔ Domain ↔ Entity ↔ UI
PSChatApp
│
├── User Action (UI Layer - Compose + MVI Intent)
│    ├── HomeScreen
│    │    └── Intent.LoadChats
│    └── ChatScreen
│         ├── Intent.LoadMessages(chatId)
│         ├── Intent.SendMessage(text/media)
│         └── Intent.MarkAsRead(chatId)
│
├── MVI Flow
│    ├── Intent (User action)
│    ├── Store/ViewModel
│    │    ├── Processes Intent
│    │    ├── Calls Repository (local + remote)
│    │    └── Emits State + Effect
│    ├── State (UI renders this)
│    └── Effect (navigation, toasts, notifications)
│
├── Repository Layer
│    ├── ChatRepository
│    │    ├── observeChatSummaries(): Flow<List<Chat>>
│    │    ├── observeMessages(chatId): Flow<List<Message>>
│    │    ├── sendMessage(message): enqueue WorkManager
│    │    └── markChatRead(chatId)
│    │
│    ├── UserRepository
│    │    ├── getUserProfile(userId)
│    │    └── observePresence(userId)
│    │
│    └── FriendRepository
│         └── syncFriendList()
│
├── Local Data (Offline First)
│    ├── Room DB
│    │    ├── UserEntity
│    │    ├── ChatEntity
│    │    ├── MessageEntity
│    │    └── FriendEntity
│    │
│    └── DataStore
│         └── UserSettings (notifications, mute, etc.)
│
├── Remote Data (Firebase)
│    ├── Firestore (structured)
│    │    ├── users/{userId}
│    │    ├── chats/{chatId}
│    │    │    ├── members[]
│    │    │    ├── lastMessage{}
│    │    │    └── unreadCount{}
│    │    └── friends/{userId}/contacts/{contactId}
│    │
│    ├── Realtime Database (live updates)
│    │    ├── messages/{chatId}/{messageId}
│    │    ├── presence/{userId}
│    │    └── typing/{chatId}/{userId}
│    │
│    └── Firebase Storage
│         └── media/{chatId}/{messageId}/file
│
├── Message Sending Workflow
│    ├── User taps Send → Intent.SendMessage
│    ├── Store → Repository.sendMessage()
│    ├── Room: insert MessageEntity(status="queued")
│    ├── WorkManager enqueued:
│    │    ├── Upload media (if any) → Firebase Storage
│    │    ├── Push message to RTDB (/messages/chatId/msgId)
│    │    └── Update Room → status="sent"
│    └── Cloud Function:
│         ├── Update Firestore (lastMessage, unreadCount)
│         └── Send FCM to recipients
│
├── Message Receiving Workflow
│    ├── RTDB Listener (/messages/chatId)
│    ├── Emits onChildAdded
│    ├── Repository maps DTO → Entity
│    ├── Insert into Room
│    └── UI auto-updates via Flow (MVI State updated)
│
├── Notifications (FCM)
│    ├── Cloud Function → send FCM(data: {chatId, senderId, text})
│    ├── Device: FirebaseMessagingService.onMessageReceived
│    │    ├── Show system notification
│    │    └── Deep-link PendingIntent → ChatScreen(chatId)
│    └── UI handles Intent.OpenChat(chatId)
│
├── Presence & Typing
│    ├── RTDB presence/{userId} = "online"/"offline"
│    ├── onDisconnect() → set "offline"
│    ├── typing/{chatId}/{userId} = true/false
│    └── UI subscribes and updates indicator
│
├── Friend List Management
│    ├── Firestore snapshot listener → friends/{userId}/contacts
│    ├── Update Room FriendEntity
│    └── Search → Room query with Flow
│
└── Error Handling
├── Offline → WorkManager retries
├── Failed upload → message status="failed"
├── Data conflict → reconcile with server timestamp
└── FCM token invalid → Cloud Function cleans up






*/
