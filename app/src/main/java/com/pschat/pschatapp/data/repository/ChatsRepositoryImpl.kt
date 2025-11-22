package com.pschat.pschatapp.data.repository


import android.content.Context
import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.pschat.pschatapp.data.createDemoUsers
import com.pschat.pschatapp.data.local.dao.ChatsDao
import com.pschat.pschatapp.data.local.dao.MessageDao
import com.pschat.pschatapp.data.local.entity.ChatEntity
import com.pschat.pschatapp.data.mappings.toDomain
import com.pschat.pschatapp.data.mappings.toEntity
import com.pschat.pschatapp.data.remote.FirebaseRemoteSource
import com.pschat.pschatapp.data.remote.dto.ChatDto
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.domain.repository.ChatsRepository
import com.pschat.pschatapp.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class ChatsRepositoryImpl(
    private val chatsDao: ChatsDao,
    private val messageDao: MessageDao,
    private val firebaseRemote: FirebaseRemoteSource,
    private val settingsRepository: SettingsRepository,
    private val context: Context,
) : ChatsRepository {
    val TAG = "ChatRepositoryImpl"

    override val currentUserId = settingsRepository.getUserId()

    init {
        Log.d(TAG, "currentUserId From settingRepository : $currentUserId ")
    }


    override fun observeChats(pageSize: Int): Flow<PagingData<ChatEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize.times(3),
                prefetchDistance = 5,
            ),
            pagingSourceFactory = { chatsDao.pagedChats() },
        ).flow
    }

    override fun queryChats(query: String): Flow<List<ChatEntity>> {
        return flowOf(
            emptyList(),
        )
    }


    override fun observeFriends(): Flow<List<User>> {
        return flowOf(
            createDemoUsers(),
        )
    }

    override fun startChatObserverOnline(currentUserId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            firebaseRemote.observeUserChats(currentUserId).collect { snapshots ->
                for (doc in snapshots.documents) {
                    val chatSummaryDto = doc.toObject(ChatDto::class.java) ?: continue
                    val summaryEntity = chatSummaryDto.toDomain().toEntity()
                    chatsDao.upsert(summaryEntity)
                }
            }
        }
    }
}

