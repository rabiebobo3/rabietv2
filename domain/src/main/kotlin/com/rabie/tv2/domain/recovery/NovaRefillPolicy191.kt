package com.rabie.tv2.domain.recovery

/** Pure cooldown/attempt-limit decision for the App-hosted Nova link refill adapter. */
object NovaRefillPolicy191 {
    enum class Action { COOLDOWN, EXHAUSTED, REQUEST }

    fun decide(nowMillis: Long, lastRefillMillis: Long, refillCount: Int): Action = when {
        nowMillis - lastRefillMillis < 12000L -> Action.COOLDOWN
        refillCount >= 4 -> Action.EXHAUSTED
        else -> Action.REQUEST
    }
}
