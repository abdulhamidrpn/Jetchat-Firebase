package com.pschat.pschatapp.domain.model

data class Story(
    val storyId: String,
    val ownerUserId: String,
    val mediaUrl: String,
    val type: StoryType,
    val caption: String?,
    val createdAtEpochMs: Long,
    val expiresAtEpochMs: Long,
    val reactionsByUserId: Map<String, String> = emptyMap(),
    val views: Map<String, Long> = emptyMap(), // userId -> timestamp
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "storyId" to storyId,
        "mediaUrl" to mediaUrl,
        "type" to type,
        "caption" to caption,
        "createdAt" to createdAtEpochMs,
        "expiresAt" to expiresAtEpochMs,
        "views" to views,
    )
}

