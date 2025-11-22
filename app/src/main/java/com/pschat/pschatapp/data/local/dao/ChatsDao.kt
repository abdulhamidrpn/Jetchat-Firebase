package com.pschat.pschatapp.data.local.dao


import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pschat.pschatapp.data.local.entity.ChatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatsDao {

    @Query("SELECT * FROM chats ORDER BY createdAtEpochMs DESC")
    fun observeAllChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats ORDER BY createdAtEpochMs DESC")
    fun pagedChats(): PagingSource<Int, ChatEntity>

    @Query("SELECT * FROM chats WHERE chatId = :chatId LIMIT 1")
    suspend fun getChatById(chatId: String): ChatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(chat: ChatEntity)
}
