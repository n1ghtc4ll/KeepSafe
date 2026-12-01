package com.example.cardioproject.core.common.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun Int.formatAsMinutesSeconds(): String {
    val initialSeconds = coerceAtLeast(0)
    val minutes = initialSeconds / 60
    val seconds = initialSeconds % 60

    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}

fun Int.formatAsHoursMinutesSeconds(): String {
    val initialSeconds = coerceAtLeast(0)
    val hours = initialSeconds / 3600
    val minutes = (initialSeconds % 3600) / 60
    val seconds = initialSeconds % 60

    return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
}

fun String.formatAsLong(pattern: String = "dd.MM.yyyy"): Long? {
    return try {
        val formatter = SimpleDateFormat(pattern, Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        formatter.parse(this)?.time

    }
    catch (e: Exception) {
        null
    }
}

fun Long.formatAsDateString(pattern: String = "dd.MM.yyyy"): String {
    val formatter = SimpleDateFormat(pattern, Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    return formatter.format(Date(this))
}