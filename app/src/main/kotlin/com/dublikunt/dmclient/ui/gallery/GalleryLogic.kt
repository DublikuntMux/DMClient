package com.dublikunt.dmclient.ui.gallery

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal fun formatUploadDate(
    epochSeconds: Long,
    nowSeconds: Long,
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault()
): String {
    val elapsed = (nowSeconds - epochSeconds).seconds
    return when {
        elapsed < 1.minutes -> "Just now"
        elapsed < 1.hours -> "${elapsed.inWholeMinutes} min ago"
        elapsed < 1.days -> "${elapsed.inWholeHours} h ago"
        elapsed < 7.days -> "${elapsed.inWholeDays} d ago"
        else -> DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
            .format(Instant.ofEpochSecond(epochSeconds).atZone(zone))
    }
}
