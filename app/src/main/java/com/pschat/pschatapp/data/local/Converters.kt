package com.pschat.pschatapp.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pschat.pschatapp.domain.model.ChatType
import com.pschat.pschatapp.domain.model.DeliveryStatus
import com.pschat.pschatapp.domain.model.LocationShare
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.MessageType
import com.pschat.pschatapp.domain.model.Presence
import com.pschat.pschatapp.domain.model.PresenceState
import com.pschat.pschatapp.domain.model.User


class Converters {
    private val gson = Gson()

    // Lists and Maps
    @TypeConverter
    fun fromStringList(value: String?): List<String> =
        if (value.isNullOrBlank()) emptyList() else gson.fromJson(value, object : TypeToken<List<String>>() {}.type)

    @TypeConverter
    fun toStringList(list: List<String> = emptyList()): String = gson.toJson(list)

    @TypeConverter
    fun fromStringMap(value: String?): Map<String, String> =
        if (value.isNullOrBlank()) emptyMap() else gson.fromJson(value, object : TypeToken<Map<String, String>>() {}.type)

    @TypeConverter
    fun toStringMap(map: Map<String, String>?): String = gson.toJson(map)

    @TypeConverter
    fun fromStringMapLong(value: String?): Map<String, Long> =
        if (value.isNullOrBlank()) emptyMap() else gson.fromJson(value, object : TypeToken<Map<String, Long>>() {}.type)

    @TypeConverter
    fun toStringMapLong(map: Map<String, Long> = emptyMap()): String = gson.toJson(map)

    @TypeConverter
    fun fromIntMap(value: String?): Map<String, Int> =
        if (value.isNullOrBlank()) emptyMap() else gson.fromJson(value, object : TypeToken<Map<String, Int>>() {}.type)

    @TypeConverter
    fun toIntMap(map: Map<String, Int> = emptyMap()): String = gson.toJson(map)

    // Presence
    @TypeConverter
    fun presenceFromJson(value: String?): Presence =
        if (value.isNullOrBlank()) Presence() else gson.fromJson(value, Presence::class.java)

    @TypeConverter
    fun presenceToJson(presence: Presence?): String = gson.toJson(presence ?: Presence())

    // Presence
    @TypeConverter
    fun messageFromJson(value: String?): Message =
        if (value.isNullOrBlank()) Message() else gson.fromJson(value, Message::class.java)

    @TypeConverter
    fun messageToJson(message: Message?): String = gson.toJson(message ?: Message())

    // User list (members)
    @TypeConverter
    fun usersFromJson(value: String?): List<User> =
        if (value.isNullOrBlank()) emptyList() else gson.fromJson(value, object : TypeToken<List<User>>() {}.type)

    @TypeConverter
    fun usersToJson(list: List<User> = emptyList()): String = gson.toJson(list)

    // Location
    @TypeConverter
    fun locationFromJson(value: String?): LocationShare? =
        if (value.isNullOrBlank()) null else gson.fromJson(value, LocationShare::class.java)

    @TypeConverter
    fun locationToJson(location: LocationShare?): String? = gson.toJson(location)

    // Enums
    @TypeConverter
    fun messageTypeFromString(value: String?) = when (value) {
        null -> MessageType.Text
        else -> MessageType.valueOf(value)
    }

    @TypeConverter
    fun messageTypeToString(type: MessageType?) = type?.name

    @TypeConverter
    fun deliveryStatusFromString(value: String?) = when (value) {
        null -> DeliveryStatus.Sent
        else -> DeliveryStatus.valueOf(value)
    }

    @TypeConverter
    fun deliveryStatusToString(s: DeliveryStatus?) = s?.name

    @TypeConverter
    fun chatTypeFromString(value: String?) = when (value) {
        null -> ChatType.Direct
        else -> ChatType.valueOf(value)
    }

    @TypeConverter
    fun chatTypeToString(s: ChatType?) = s?.name

    @TypeConverter
    fun presenceStateFromString(value: String?) = when (value) {
        null -> PresenceState.Offline
        else -> PresenceState.valueOf(value)
    }

    @TypeConverter
    fun presenceStateToString(s: PresenceState?) = s?.name

}
