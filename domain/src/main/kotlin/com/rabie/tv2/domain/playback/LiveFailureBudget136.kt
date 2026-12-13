package com.rabie.tv2.domain.playback

/** Return 1 for the first retry, 2 for rescue, 0 for a duplicate callback. */
class LiveFailureBudget136 {
    private var key = ""
    private var last = Long.MIN_VALUE
    private var start = 0L
    private var failures = 0
    @Synchronized fun reset() { key = ""; last = Long.MIN_VALUE; failures = 0 }
    @Synchronized fun record(channel: String, now: Long): Int {
        if (channel != key || now - start > 120000L) {
            key = channel; failures = 0; last = Long.MIN_VALUE; start = now
        }
        if (last != Long.MIN_VALUE && now - last < 1000L) return 0
        last = now; failures++
        return if (failures == 1) 1 else 2
    }
}
