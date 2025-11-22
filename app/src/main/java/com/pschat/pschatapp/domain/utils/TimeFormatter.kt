package com.pschat.pschatapp.domain.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
private val dayFormat = SimpleDateFormat("EEEE, hh:mm a", Locale.getDefault())
fun formatDayDivider(timestamp: Long): String {
    val now = Calendar.getInstance()
    val msgTime = Calendar.getInstance().apply { timeInMillis = timestamp }

    return when {
        now.isSameDay(msgTime) -> "Today"
        now.isYesterday(msgTime) -> "Yesterday"
        now.isSameWeek(msgTime) -> SimpleDateFormat("EEEE", Locale.getDefault()).format(msgTime.time)
        else -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(msgTime.time)
    }
}

fun formatMessageTimestamp(timestamp: Long): String {
    val now = Calendar.getInstance()
    val msgTime = Calendar.getInstance().apply { timeInMillis = timestamp }

    return when {
        // Today
        now.isSameDay(msgTime) -> timeFormat.format(msgTime.time)

        // Yesterday
        now.isYesterday(msgTime) -> "Yesterday ${timeFormat.format(msgTime.time)}"

        // Same week
        now.isSameWeek(msgTime) -> dayFormat.format(msgTime.time)

        // Older
        else -> dateFormat.format(msgTime.time)
    }
}

private fun Calendar.isSameDay(other: Calendar): Boolean =
    this.get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
            this.get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

private fun Calendar.isYesterday(other: Calendar): Boolean {
    val yesterday = (this.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    return yesterday.isSameDay(other)
}

private fun Calendar.isSameWeek(other: Calendar): Boolean =
    this.get(Calendar.WEEK_OF_YEAR) == other.get(Calendar.WEEK_OF_YEAR) &&
            this.get(Calendar.YEAR) == other.get(Calendar.YEAR)


fun formatTimestamp(timestamp: Long = System.currentTimeMillis()): String {
    val now = Calendar.getInstance()
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    return when {
        now.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR) -> {
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
        }

        now.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) - cal.get(Calendar.DAY_OF_YEAR) == 1 -> {
            "Yesterday"
        }

        else -> SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestamp))
    }
}

fun dateFormatTimestamp(timestamp: Long = System.currentTimeMillis()): String {
    return SimpleDateFormat(
        "h:mm a - dd/MM/yy ",
        Locale.getDefault(),
    ).format(
        Date(timestamp),
    )
}

fun Long.toDayKey(): String {
    val cal = Calendar.getInstance().apply { timeInMillis = this@toDayKey }
    return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
}