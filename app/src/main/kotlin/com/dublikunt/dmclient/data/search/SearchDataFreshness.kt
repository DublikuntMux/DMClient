package com.dublikunt.dmclient.data.search

import kotlin.time.Duration.Companion.days

private val MAX_AGE = 7.days

internal fun shouldRefreshSearchData(count: Int, updatedAt: Long?, now: Long): Boolean =
    count == 0 || updatedAt == null || updatedAt < now - MAX_AGE.inWholeMilliseconds
