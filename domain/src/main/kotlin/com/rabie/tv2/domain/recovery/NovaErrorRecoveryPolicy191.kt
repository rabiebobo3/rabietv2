package com.rabie.tv2.domain.recovery

/** Pure branch selection for the legacy Nova player error path; Android error decoding stays in App. */
object NovaErrorRecoveryPolicy191 {
    enum class Action {
        REQUIRE_SESSION_RENEWAL,
        RETRY_RATE_LIMIT,
        RATE_LIMIT_EXHAUSTED,
        REFILL_LINK,
        NEXT_CANDIDATE,
        TRY_SESSION_RENEWAL
    }

    fun decide(httpCode: Int, ioFailure: Boolean, hasNextCandidate: Boolean, quickRetryCount: Int): Action {
        if (httpCode == 458 || httpCode == 401) return Action.REQUIRE_SESSION_RENEWAL
        if (httpCode == 429 || httpCode == 403) {
            return if (quickRetryCount < 2) Action.RETRY_RATE_LIMIT else Action.RATE_LIMIT_EXHAUSTED
        }
        if (ioFailure) return Action.REFILL_LINK
        if (hasNextCandidate) return Action.NEXT_CANDIDATE
        return Action.TRY_SESSION_RENEWAL
    }

    fun rateLimitDelayMillis(quickRetryCount: Int): Long? = when {
        quickRetryCount >= 2 -> null
        quickRetryCount == 0 -> 3000L
        else -> 5000L
    }
}
