package com.vtp.todoo.presentation.util

import com.vtp.todoo.util.currentTimeMillis
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.milliseconds

fun Long.toFormattedDate(): String {
    val instant = kotlin.time.Instant.fromEpochMilliseconds(this)
    val localDate = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
    val month = localDate.month.name.lowercase().replaceFirstChar { it.uppercase() }
    return "$month ${localDate.day}, ${localDate.year}"
}

fun Long.isOverdue(): Boolean {
    val today = kotlin.time.Instant.fromEpochMilliseconds(currentTimeMillis())
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    val dueDate = kotlin.time.Instant.fromEpochMilliseconds(this)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    return dueDate < today
}

fun Long.isDueToday(): Boolean {
    val today = kotlin.time.Instant.fromEpochMilliseconds(currentTimeMillis())
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    val dueDate = kotlin.time.Instant.fromEpochMilliseconds(this)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    return dueDate == today
}
