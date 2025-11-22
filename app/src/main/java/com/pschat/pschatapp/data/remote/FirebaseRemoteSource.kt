package com.pschat.pschatapp.data.remote


import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.pschat.pschatapp.data.remote.dto.MessageDto
import com.pschat.pschatapp.data.local.entity.MessageEntity
import com.pschat.pschatapp.data.remote.dto.ChatDto
import com.pschat.pschatapp.domain.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRemoteSource(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val rtdb: FirebaseDatabase,
) {
    private val TAG = "FirebaseRemoteSource"
    fun currentUid(): String? = auth.currentUser?.uid

    /* Firestore users collection */
    fun userDocRef(uid: String) = firestore.collection("users").document(uid)

    suspend fun saveFcmToken(uid: String, token: String) {
        val userRef = userDocRef(uid)
        userRef.set(
            mapOf("fcmTokens" to FieldValue.arrayUnion(token)),
            SetOptions.merge(),
        ).await()
    }

    // --------------------
    // Firestore Queries
    // --------------------


    fun observeUserChats(currentUserId: String): Flow<QuerySnapshot> = callbackFlow {

        val reg = userDocRef(currentUserId)
            .collection("chats")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, _ ->
                if (snapshots != null) trySend(snapshots)
            }
        awaitClose { reg.remove() }
    }

    suspend fun fetchUser(uid: String): DocumentSnapshot =
        userDocRef(uid).get().await()

    // --------------------
    // RTDB References
    // --------------------
    fun messagesRef(chatId: String) = rtdb.getReference("messages/$chatId")
    fun presenceRef(userId: String) = rtdb.getReference("presence/$userId")
    fun typingRef(chatId: String, userId: String) = rtdb.getReference("typing/$chatId/$userId")

    fun observeMessages(
        chatId: String,
        currentUserId: String,
        lastRead: MessageEntity? = null,
        limit: Int = 30,
    ): Flow<DataSnapshot> = callbackFlow {
        val ref = if (lastRead != null) {
            /*Observe Message after last read*/
            messagesRef(chatId)
                .orderByChild("createdAt")
                .startAt(lastRead.createdAt + 1.0) // Firebase needs Double
                .limitToLast(limit)
        } else {
            messagesRef(chatId).limitToLast(limit)
        }

        val listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, prev: String?) {
                trySend(snapshot)
            }

            override fun onChildChanged(snapshot: DataSnapshot, prev: String?) {
                trySend(snapshot)
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, prev: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        }

        fun handleMessage(snapshot: DataSnapshot) {
            val map = snapshot.value as? Map<*, *> ?: return
            val senderId = map["senderId"] as? String ?: return
            val status = map["status"] as? String ?: "sent"

            // If the message is from opponent (not me) and not read, update status
            if (senderId != currentUserId && status != "read") {
                snapshot.ref.child("status").setValue("read")
            }
        }

        ref.addChildEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun sendMessage(
        chatId: String,
        messageId: String,
        senderId: String,
        receiverId: String,
        messageDto: MessageDto,
        chatSummaryDtoSender: ChatDto,
        chatSummaryDtoReceiver: ChatDto,
    ) {
        val ref = messagesRef(chatId).child(messageId) // RTDB node

        val finalMessage = messageDto.copy(messageId = messageId).toMap()

        // 1. Save to RTDB
        ref.setValue(finalMessage).await()


        // 3. References for subcollection chats
        val senderChatRef = userDocRef(senderId)
            .collection("chats").document(chatId)

        val receiverChatRef = userDocRef(receiverId)
            .collection("chats").document(chatId)

        firestore.runBatch { batch ->
            // Instead of update, use set(merge) so user doc is created if missing
            batch.set(
                userDocRef(senderId),
                mapOf("chats" to FieldValue.arrayUnion(chatId)),
                SetOptions.merge(),
            )
            batch.set(
                userDocRef(receiverId),
                mapOf("chats" to FieldValue.arrayUnion(chatId)),
                SetOptions.merge(),
            )

            // Sender: lastMessage is fromMe
            batch.set(
                senderChatRef,
                chatSummaryDtoSender.toMap() + ("unreadCount" to 0),
                SetOptions.merge(),
            )

            // Receiver: lastMessage not fromMe, increment unread
            batch.set(
                receiverChatRef,
                chatSummaryDtoReceiver.toMap() + ("unreadCount" to FieldValue.increment(1)),
                SetOptions.merge(),
            )
        }.await()

        Log.d(TAG, "sendMessage: Sent message $messageId to RTDB and updated lastMessage in Firestore")
    }


    suspend fun markMessagesAsRead(chatId: String, messageIds: List<String>) {

        val updates = messageIds.associate { id ->
            "messages/$chatId/$id/status" to "read"
        }
        rtdb.reference.updateChildren(updates).await()
        Log.d(TAG, "markMessagesAsRead: Updated ${messageIds.size} messages to read")
    }

    fun observeTyping(chatId: String, userId: String): Flow<Boolean> = callbackFlow {
        val ref = typingRef(chatId, userId)
        val listener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isTyping = snapshot.getValue(Boolean::class.java) ?: false
                trySend(isTyping)
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun setTyping(chatId: String, userId: String, typing: Boolean) {
        typingRef(chatId, userId).setValue(typing).await()
    }

    suspend fun setPresenceOnline(userId: String) {
        val ref = presenceRef(userId)
        ref.onDisconnect().setValue("offline")
        ref.setValue("online").await()
    }

    suspend fun setPresenceOffline(userId: String) {
        presenceRef(userId).setValue("offline").await()
    }



    fun getUsersByIds(ids: List<String>): List<User>{
        return emptyList()
    }


    // One-shot get
    suspend fun fetchUserOnce(userId: String): DocumentSnapshot =
        userDocRef(userId).get().await()

    // Update (merge) - throws on error
    suspend fun updateUser(userId: String, data: Map<String, Any?>) {
        userDocRef(userId).set(data, SetOptions.merge()).await()
    }

    // Snapshot listener as Flow
    fun observeUser(userId: String) = callbackFlow<DocumentSnapshot?> {
        val reg: ListenerRegistration =
            userDocRef(userId).addSnapshotListener { snapshot, err ->
                if (err != null) {
                    // optionally send null or close with exception
                    // close(err)
                    return@addSnapshotListener
                }
                trySend(snapshot)
            }
        awaitClose { reg.remove() }
    }
}
