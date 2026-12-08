package com.zhanglv.expense.domain

import java.io.IOException
import java.net.SocketTimeoutException

/**
 * LLM 瞬时故障重试策略。
 *
 * 省 token 原则：最多自动重试一次；401/403/400 等重试也不会成功的错误绝不重试。
 */
object LlmRetryPolicy {

    const val MAX_ATTEMPTS = 2

    private const val BASE_DELAY_MS = 800L
    private const val MAX_DELAY_MS = 5_000L

    fun isRetryableHttp(code: Int): Boolean = code == 429 || code in setOf(500, 502, 503, 504)

    fun shouldRetryHttp(code: Int, attemptIndex: Int): Boolean =
        attemptIndex < MAX_ATTEMPTS - 1 && isRetryableHttp(code)

    fun shouldRetryTransport(cause: Throwable?): Boolean =
        cause is SocketTimeoutException || cause is IOException

    fun parseRetryAfter(value: String?): Long? =
        value?.trim()?.toLongOrNull()?.takeIf { it >= 0L }

    fun delayMs(retryAfterSeconds: Long?, attemptIndex: Int): Long {
        val backoff = BASE_DELAY_MS shl attemptIndex
        val serverHint = retryAfterSeconds?.times(1_000L)
        return (serverHint ?: backoff).coerceIn(0L, MAX_DELAY_MS)
    }
}
