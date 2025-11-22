package com.pschat.pschatapp.data.remote.dto



data class StoryDto(
    val storyId: String = "",
    val mediaUrl: String = "",
    val type: String = "image", // image|video|text
    val caption: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = createdAt + 24 * 60 * 60 * 1000,
    val views: Map<String, Long> = emptyMap(), // userId -> timestamp
    val reactions: Map<String, String> = emptyMap(), // userId -> reaction
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "storyId" to storyId,
        "mediaUrl" to mediaUrl,
        "type" to type,
        "caption" to caption,
        "createdAt" to createdAt,
        "expiresAt" to expiresAt,
        "views" to views,
    )
}