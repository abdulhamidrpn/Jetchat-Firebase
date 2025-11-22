package com.pschat.pschatapp.data.remote.dto


data class TypingStatusDto(
    val typing: Boolean = false,
    val since: Long = System.currentTimeMillis(),
)
