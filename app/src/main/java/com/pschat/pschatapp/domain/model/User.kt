package com.pschat.pschatapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val statusMessage: String? = null,
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val presence: Presence = Presence(), // online|offline
): Parcelable {
    fun toMap(): Map<String, Any?> = mapOf(
        "userId" to userId,
        "email" to email,
        "displayName" to displayName,
        "avatarUrl" to avatarUrl,
        "statusMessage" to statusMessage,
        "lastUpdatedAt" to lastUpdatedAt,
        "presence" to presence,
    )

}