package com.pschat.pschatapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Location minimized for storage: we store integer microdegrees to avoid floats.
 * latE6/lngE6 are latitude/longitude multiplied by 1_000_000.
 */
@Parcelize
data class LocationShare(
    val latE6: Int,
    val lngE6: Int,
    val accuracyMeters: Int? = null,
    val label: String? = null
): Parcelable {
    companion object {
        fun from(lat: Double, lng: Double, accuracyMeters: Int? = null, label: String? = null): LocationShare {
            return LocationShare(
                latE6 = (lat * 1_000_000).toInt(),
                lngE6 = (lng * 1_000_000).toInt(),
                accuracyMeters = accuracyMeters,
                label = label,
            )
        }
    }
}


