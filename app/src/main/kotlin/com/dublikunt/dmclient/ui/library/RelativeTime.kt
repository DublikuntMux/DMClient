package com.dublikunt.dmclient.ui.library

import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

fun relativeTime(timestamp: Long, now: Long): String {
    val elapsed = (now - timestamp).milliseconds
    val (amount, unit) =
        when {
            elapsed < 1.minutes -> return "Just now"
            elapsed < 1.hours -> elapsed.inWholeMinutes to "minute"
            elapsed < 1.days -> elapsed.inWholeHours to "hour"
            elapsed < 7.days -> elapsed.inWholeDays to "day"
            elapsed < 30.days -> elapsed.inWholeDays / 7 to "week"
            elapsed < 365.days -> elapsed.inWholeDays / 30 to "month"
            else -> elapsed.inWholeDays / 365 to "year"
        }
    return "$amount $unit${if (amount == 1L) "" else "s"} ago"
}
