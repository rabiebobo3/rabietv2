package com.rabie.tv2.domain.playback

/**
 * Owns the live-watchdog rolling window and cooldown for one playback screen.
 * This policy is platform-free; callers keep Android scheduling and player effects outside it.
 * Defaults intentionally preserve the legacy 7s cooldown, 120s window and 3-event rescue rule.
 */
class LiveRecoveryWindow191(
    private val cooldownMillis: Long = 7_000L,
    private val windowMillis: Long = 120_000L,
    private val rescueThreshold: Int = 3
) {
    enum class Decision { COOLDOWN, RETRY_SOURCE, REQUEST_RESCUE }

    private var channelKey: String = ""
    private val events = java.util.ArrayDeque<Long>()
    private var lastAcceptedAt: Long = 0L

    init {
        require(cooldownMillis >= 0L) { "cooldownMillis must not be negative" }
        require(windowMillis >= 0L) { "windowMillis must not be negative" }
        require(rescueThreshold > 0) { "rescueThreshold must be positive" }
    }

    @Synchronized
    fun record(key: String, nowMillis: Long): Decision {
        if (key != channelKey) {
            channelKey = key
            events.clear()
            lastAcceptedAt = 0L
        }
        if (nowMillis - lastAcceptedAt < cooldownMillis) return Decision.COOLDOWN
        while (events.isNotEmpty() && nowMillis - events.peekFirst() > windowMillis) {
            events.removeFirst()
        }
        events.addLast(nowMillis)
        lastAcceptedAt = nowMillis
        if (events.size >= rescueThreshold) {
            events.clear()
            return Decision.REQUEST_RESCUE
        }
        return Decision.RETRY_SOURCE
    }

    @Synchronized
    fun reset() {
        channelKey = ""
        events.clear()
        lastAcceptedAt = 0L
    }
}
