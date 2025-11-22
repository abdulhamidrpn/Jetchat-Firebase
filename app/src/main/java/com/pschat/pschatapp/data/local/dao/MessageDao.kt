package com.pschat.pschatapp.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pschat.pschatapp.data.local.entity.MessageEntity

@Dao
interface MessageDao {
    // Paging source for conversation (newest first)
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY createdAt DESC")
    fun recentMessages(chatId: String): PagingSource<Int, MessageEntity>

    @Query("SELECT * FROM messages WHERE messageId = :messageId LIMIT 1")
    suspend fun findById(messageId: String): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<MessageEntity>)

    @Query("SELECT * FROM messages WHERE chatId = :chatId AND deliveryStatus = :status ORDER BY createdAt DESC")
    suspend fun findByStatus(chatId: String, status: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLastMessage(chatId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLastReadMessage(chatId: String): MessageEntity?

}
