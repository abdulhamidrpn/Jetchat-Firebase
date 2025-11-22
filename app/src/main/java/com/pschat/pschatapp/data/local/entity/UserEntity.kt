package com.pschat.pschatapp.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pschat.pschatapp.domain.model.Presence
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val avatarUrl: String?,
    val statusMessage: String?,
    val lastUpdatedAt: Long,
    val presence: Presence? // stored via Converters -> but we keep a raw column for clarity
)