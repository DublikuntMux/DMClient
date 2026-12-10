package com.dublikunt.dmclient.searchexport

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class SearchExportPolicyTest {
    @Test
    fun `retry after uses valid seconds and caps at five minutes`() {
        assertEquals(12.seconds, SearchExportPolicy.retryAfter("12"))
        assertEquals(5.minutes, SearchExportPolicy.retryAfter("900"))
    }

    @Test
    fun `retry after defaults for missing invalid or nonpositive values`() {
        assertEquals(1.minutes, SearchExportPolicy.retryAfter(null))
        assertEquals(1.minutes, SearchExportPolicy.retryAfter("invalid"))
        assertEquals(1.minutes, SearchExportPolicy.retryAfter("0"))
        assertEquals(1.minutes, SearchExportPolicy.retryAfter("-4"))
    }

    @Test
    fun `completeness allows at least 95 percent`() {
        SearchExportPolicy.requireComplete("tag", fetchedCount = 95, reportedTotal = 100)
        SearchExportPolicy.requireComplete("tag", fetchedCount = 100, reportedTotal = 100)
    }

    @Test
    fun `completeness rejects fewer than 95 percent`() {
        assertThrows(IllegalArgumentException::class.java) {
            SearchExportPolicy.requireComplete("tag", fetchedCount = 94, reportedTotal = 100)
        }
    }
}
