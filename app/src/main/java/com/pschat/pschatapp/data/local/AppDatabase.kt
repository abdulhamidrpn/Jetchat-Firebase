package com.pschat.pschatapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pschat.pschatapp.data.local.dao.ChatsDao
import com.pschat.pschatapp.data.local.dao.MessageDao
import com.pschat.pschatapp.data.local.dao.UserDao
import com.pschat.pschatapp.data.local.entity.ChatEntity
import com.pschat.pschatapp.data.local.entity.MessageEntity
import com.pschat.pschatapp.data.local.entity.UserEntity

@Database(entities = [MessageEntity::class, ChatEntity::class, UserEntity::class], version = 2)
@TypeConverters(Converters::class)
abstract class AppDatabase: RoomDatabase() {
    abstract fun chatsDao(): ChatsDao
    abstract fun messageDao(): MessageDao
    abstract fun userDao(): UserDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addMigrations()
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}