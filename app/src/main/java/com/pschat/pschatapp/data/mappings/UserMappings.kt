package com.pschat.pschatapp.data.mappings

import com.pschat.pschatapp.data.local.entity.UserEntity
import com.pschat.pschatapp.data.remote.dto.UserDto
import com.pschat.pschatapp.domain.model.Presence
import com.pschat.pschatapp.domain.model.User

fun UserDto.toEntity(): UserEntity = UserEntity(
    userId = userId,
    displayName = displayName,
    avatarUrl = userAvatar,
    statusMessage = statusMessage,
    lastUpdatedAt = lastUpdatedAt,
    presence = presence,
)

fun UserDto.toDomain(): User = User(
    userId = userId,
    displayName = displayName,
    avatarUrl = userAvatar,
    statusMessage = statusMessage,
    lastUpdatedAt = lastUpdatedAt,
    presence = presence,
)

fun User.toEntity(): UserEntity = UserEntity(
    userId = userId,
    displayName = displayName,
    avatarUrl = avatarUrl,
    statusMessage = statusMessage,
    lastUpdatedAt = lastUpdatedAt,
    presence = presence,
)

fun UserEntity.toDomain(): User = User(
    userId = userId,
    displayName = displayName,
    avatarUrl = avatarUrl,
    statusMessage = statusMessage,
    lastUpdatedAt = lastUpdatedAt,
    presence = presence ?: Presence(),
)

fun User.toDto(): UserDto = UserDto(
    userId = userId,
    displayName = displayName,
    userAvatar = avatarUrl,
    statusMessage = statusMessage,
    lastUpdatedAt = lastUpdatedAt,
    presence = presence,
)
