package com.pschat.pschatapp.data.remote.dto


import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.pschat.pschatapp.domain.model.Presence

@IgnoreExtraProperties
data class UserDto(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val userAvatar: String? = null,
    val statusMessage: String? = null,
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val presence: Presence = Presence(), // online|offline
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "userId" to userId,
        "displayName" to displayName,
        "userAvatar" to userAvatar,
        "statusMessage" to statusMessage,
        "lastUpdatedAt" to lastUpdatedAt,
        "presence" to presence.state,
    )


    companion object {
        fun toUser(snapshot: DocumentSnapshot?): UserDto? =
            snapshot?.toObject(UserDto::class.java)
    }
}
