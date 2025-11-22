package com.pschat.pschatapp.data.remote.dto


data class PresenceDto(
    val state: String = "offline", // online|offline
    val lastSeen: Long = System.currentTimeMillis(),
)
