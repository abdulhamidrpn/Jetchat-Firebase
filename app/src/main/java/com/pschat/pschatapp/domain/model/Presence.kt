package com.pschat.pschatapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize

data class Presence(
    val state: PresenceState = PresenceState.Offline,
    val lastActiveEpochMs: Long? = null,
) : Parcelable


