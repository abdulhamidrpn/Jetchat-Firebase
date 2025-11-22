package com.pschat.pschatapp.domain.usecase.conversation

import androidx.paging.PagingData
import androidx.paging.map
import com.pschat.pschatapp.data.mappings.toDomain
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.repository.ChatsRepository
import com.pschat.pschatapp.domain.repository.MessageRepository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetMessagePagedUseCase(
    private val messageRepository: MessageRepository,
) {

    fun call(chatId: String, currentUserId: String): Flow<PagingData<Message>> {
        return messageRepository.observePagedMessages(chatId, pageSize = 30)
            .map { pagingData ->
                pagingData.map { entity ->
                    entity.toDomain() //.toUi(currentUserId)
                }
            }
    }
}