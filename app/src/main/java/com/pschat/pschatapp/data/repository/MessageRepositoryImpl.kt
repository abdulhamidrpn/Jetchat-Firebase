package com.pschat.pschatapp.data.repository


import android.content.Context
import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.pschat.pschatapp.data.local.dao.ChatsDao
import com.pschat.pschatapp.data.local.dao.MessageDao
import com.pschat.pschatapp.data.local.entity.MessageEntity
import com.pschat.pschatapp.data.mappings.toEntity
import com.pschat.pschatapp.data.remote.FirebaseRemoteSource
import com.pschat.pschatapp.data.remote.dto.MessageDto
import com.pschat.pschatapp.data.worker.SendMessageWorker
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.DeliveryStatus
import com.pschat.pschatapp.domain.repository.MessageRepository
import com.pschat.pschatapp.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID

class MessageRepositoryImpl(
    private val chatsDao: ChatsDao,
    private val messageDao: MessageDao,
    private val firebaseRemote: FirebaseRemoteSource,
    private val settingsRepository: SettingsRepository,
    private val context: Context,
) : MessageRepository {
    val TAG = "ChatRepositoryImpl"

    override val currentUserId = settingsRepository.getUserId()

    init {
        Log.d(TAG, "currentUserId From settingRepository : $currentUserId ")
    }

    override suspend fun sendMessage(chat: Chat) {

        val domainMessage = chat.lastMessage
        val messageId = UUID.randomUUID().toString()
        val chatId = domainMessage.chatId
        val chatEntity = chat.toEntity().copy(createdAtEpochMs = domainMessage.createdAt)
        val messageEntity = domainMessage.toEntity().copy(messageId = messageId, deliveryStatus = DeliveryStatus.Queued)

        chatsDao.upsert(chatEntity)
        messageDao.upsert(messageEntity)

        val data = workDataOf(
            "chatId" to chatId,
            "messageId" to messageId,
        )

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val work = OneTimeWorkRequestBuilder<SendMessageWorker>()
            .setInputData(data)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, java.time.Duration.ofMinutes(2))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "send_message_${messageId}",
            ExistingWorkPolicy.KEEP, // don’t duplicate jobs
            work,
        )
    }

    override suspend fun setTyping(chatId: String, userId: String, typing: Boolean) {
        firebaseRemote.setTyping(chatId, userId, typing)
    }

    override fun observeTyping(chatId: String, userId: String): Flow<Boolean> =
        firebaseRemote.observeTyping(chatId, userId)


    override fun startChatListenerOnline(chatId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val lastMessage = messageDao.getLastReadMessage(chatId)
            firebaseRemote.observeMessages(chatId, settingsRepository.getUserId(), lastMessage).collect { snapshot ->
                val dto = snapshot.getValue(MessageDto::class.java) ?: return@collect
                val domain = dto.toDomain()
                val entity = domain.toEntity()
                messageDao.upsert(entity)
                Log.d(TAG, "startChatListener: New message $domain in chat $chatId")
            }
        }
    }

    override fun observePagedMessages(chatId: String, pageSize: Int): Flow<PagingData<MessageEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize.times(3),
                prefetchDistance = 5,
            ),
            pagingSourceFactory = { messageDao.recentMessages(chatId) },
        ).flow
    }

    override suspend fun markChatMessagesAsRead(chatId: String, currentUserId: String) {
//        val unread = messageDao.findUnreadMessages(chatId, currentUserId)
//        if (unread.isNotEmpty()) {
//            // TODO: Check Queued message first
//            val ids = unread.map { it.messageId }
//            messageDao.updateStatus(ids, "read")
//            firebaseRemote.markMessagesAsRead(chatId, ids)
//        }
    }


}

