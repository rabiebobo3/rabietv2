package com.rabie.tv2.domain.recovery

/** Pure thresholds for the App-hosted Nova Media3 watchdog. */
object NovaPlaybackGuardPolicy191 {
    fun bufferingExpired(nowMillis: Long, bufferingSinceMillis: Long): Boolean =
        bufferingSinceMillis != 0L && nowMillis - bufferingSinceMillis > 12000L

    fun positionStalled(nowMillis: Long, lastPositionChangeMillis: Long): Boolean =
        lastPositionChangeMillis != 0L && nowMillis - lastPositionChangeMillis > 3500L

    fun maySeekBufferedPosition(nowMillis: Long, lastSeekMillis: Long, seekCount: Int): Boolean =
        seekCount < 2 && nowMillis - lastSeekMillis > 15000L

    fun shouldRefill(
        bufferedAheadMillis: Long,
        refillCount: Int,
        lastPositionChangeMillis: Long,
        nowMillis: Long
    ): Boolean = bufferedAheadMillis < 4000L && refillCount < 3 &&
        lastPositionChangeMillis > 0L && nowMillis - lastPositionChangeMillis > 2500L
}
