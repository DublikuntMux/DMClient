package com.dublikunt.dmclient.searchexport

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal object SearchExportPolicy {
    private val defaultRetryAfter = 1.minutes
    private val maxRetryAfter = 5.minutes

    fun retryAfter(header: String?): Duration =
        header?.trim()?.toLongOrNull()
            ?.takeIf { it > 0 }
            ?.seconds
            ?.coerceAtMost(maxRetryAfter)
            ?: defaultRetryAfter

    fun requireComplete(type: String, fetchedCount: Int, reportedTotal: Int) {
        require(fetchedCount.toLong() * 100 >= reportedTotal.toLong() * 95) {
            "Incomplete $type data: fetched $fetchedCount of $reportedTotal " +
                    "(${if (reportedTotal == 0) 100 else fetchedCount * 100 / reportedTotal}%; need at least 95%)"
        }
    }
}
