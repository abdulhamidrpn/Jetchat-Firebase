package com.pschat.pschatapp.data.worker

import android.content.Context
import android.util.Log
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.pschat.pschatapp.data.local.AppDatabase
import com.pschat.pschatapp.data.mappings.toDomain
import com.pschat.pschatapp.data.mappings.toDto
import com.pschat.pschatapp.data.remote.FirebaseRemoteSource
import com.pschat.pschatapp.domain.model.DeliveryStatus
import com.pschat.pschatapp.domain.model.User
import androidx.core.net.toUri

/**
 * Worker responsible for reliably sending a queued message.
 * - Reads queued message from Room
 * - (Optional) uploads media to Storage
 * - Sends message to Firebase Realtime Database
 * - Updates Room with 'sent' status
 */
class SendMessageWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    val TAG = "SendMessageWorker"
    override suspend fun doWork(): Result {
        val chatId = inputData.getString("chatId") ?: return Result.failure()
        val messageId = inputData.getString("messageId") ?: return Result.failure()

        Log.d(TAG, "doWork: chatId=$chatId, messageId=$messageId")

        val firebaseRemote = FirebaseRemoteSource(
            auth = FirebaseAuth.getInstance(),
            firestore = FirebaseFirestore.getInstance(),
            rtdb = FirebaseDatabase.getInstance(),
        )
        val db = AppDatabase.getDatabase(applicationContext)
        val messageQueued = db.messageDao().findById(messageId) ?: return Result.failure()
        val summarySenderQueued = db.chatsDao().getChatById(chatId) ?: return Result.failure()
        val summaryReceiverQueued = db.chatsDao().getChatById(chatId) ?: return Result.failure()

        val currentUser = summarySenderQueued.toDomain().currentUser ?: User()
        val otherUser = summarySenderQueued.toDomain().otherUser ?: User()


        return try {
            // Upload media if necessary
            val uploadedUrl = when {
                !messageQueued.mediaUrl.isNullOrEmpty() && messageQueued.mediaUrl.startsWith("content:") -> {
                    uploadMediaIfNeeded(messageQueued.mediaUrl, chatId, messageId)
                }
                else -> messageQueued.mediaUrl
            }

            val sentMessage = messageQueued.copy(
                mediaUrl = uploadedUrl,
                deliveryStatus = DeliveryStatus.Sent,
            )
            val sentMessageSummarySender = summarySenderQueued.copy(lastMessage = sentMessage.toDomain())
            val sentMessageSummaryReceiver = summaryReceiverQueued.copy(
                lastMessage = sentMessage.toDomain(),
                chatName = currentUser.displayName,
                chatImageUrl = currentUser.avatarUrl,
            )


            // ✅ Send with existing messageId (stable ID)
            // firebaseRemote.sendMessage(chatId, messageId, dtoMap)
            firebaseRemote.sendMessage(
                chatId,
                messageId,
                currentUser.userId,
                otherUser.userId,
                sentMessage.toDomain().toDto(),
                sentMessageSummarySender.toDomain().toDto(),
                sentMessageSummaryReceiver.toDomain().toDto(),
            )

            // ✅ Update Room status
            db.messageDao().upsert(sentMessage)
            db.chatsDao().upsert(sentMessageSummarySender)

            Log.d(
                TAG,
                "doWork:" +
                        " Message sent successfully " +
                        "\n Chat Id $chatId Message Id: $messageId " +
                        "\n sentMessageDto = ${sentMessage.toDomain().toDto()}" +
                        "\n sentMessageSummarySenderDto = ${sentMessageSummarySender.toDomain().toDto()}" +
                        "\n sentMessageSummaryReceiverDto = ${sentMessageSummaryReceiver.toDomain().toDto()}",
            )
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "doWork: Failed for $messageId: ${e.message}", e)
            Result.retry()
        }
    }

    private suspend fun uploadMediaIfNeeded(localUri: String, chatId: String, messageId: String): String? {
        return try {
            val storageRef = FirebaseStorage.getInstance().reference
                .child("media/$chatId/$messageId")
            storageRef.putFile(localUri.toUri()).await()
            storageRef.downloadUrl.await().toString()
        } catch (e: Exception) {
            Log.e(TAG, "uploadMediaIfNeeded: failed for $messageId", e)
            null
        }
    }
}