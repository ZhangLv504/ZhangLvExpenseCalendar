package com.zhanglv.expense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class LlmRetryPolicyTest {

    @Test
    fun retriesOnlyTransientHttpCodes() {
        listOf(429, 500, 502, 503, 504).forEach { assertTrue(LlmRetryPolicy.isRetryableHttp(it)) }
        listOf(200, 400, 401, 403, 404, 501).forEach { assertFalse(LlmRetryPolicy.isRetryableHttp(it)) }
    }

    @Test
    fun neverRetriesMoreThanOnce() {
        assertTrue(LlmRetryPolicy.shouldRetryHttp(503, 0))
        assertFalse(LlmRetryPolicy.shouldRetryHttp(503, 1))
        assertFalse(LlmRetryPolicy.shouldRetryHttp(401, 0))
    }

    @Test
    fun retriesOnlyNetworkTransportFailures() {
        assertTrue(LlmRetryPolicy.shouldRetryTransport(SocketTimeoutException()))
        assertTrue(LlmRetryPolicy.shouldRetryTransport(IOException()))
        assertFalse(LlmRetryPolicy.shouldRetryTransport(IllegalStateException("bad request")))
    }

    @Test
    fun usesRetryAfterHintAndCapsDelay() {
        assertEquals(2_000L, LlmRetryPolicy.delayMs(2L, 0))
        assertEquals(5_000L, LlmRetryPolicy.delayMs(60L, 0))
        assertEquals(800L, LlmRetryPolicy.delayMs(null, 0))
        assertEquals(1_600L, LlmRetryPolicy.delayMs(null, 1))
    }

    @Test
    fun parsesRetryAfterSafely() {
        assertEquals(3L, LlmRetryPolicy.parseRetryAfter(" 3 "))
        assertNull(LlmRetryPolicy.parseRetryAfter("Wed, 21 Oct 2026 07:28:00 GMT"))
        assertNull(LlmRetryPolicy.parseRetryAfter(null))
    }
}
