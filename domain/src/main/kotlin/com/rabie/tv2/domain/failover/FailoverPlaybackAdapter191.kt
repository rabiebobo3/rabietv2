package com.rabie.tv2.domain.failover

import com.rabie.tv2.domain.playback.PlaybackCommandOwner191

/**
 * Bridges a failover attempt to the active playback command generation.
 * A readiness callback may continue only while this lease still owns playback;
 * starting another channel, stopping playback, or destroying the screen invalidates it.
 */
class FailoverPlaybackAdapter191(private val commands: PlaybackCommandOwner191) {
    data class Lease internal constructor(val ticket: PlaybackCommandOwner191.Ticket)

    fun begin(targetId: String, stopCurrentPlayer: () -> Unit): Lease {
        val ticket = commands.beginSwitch(targetId)
        commands.deliverIfCurrent(ticket, stopCurrentPlayer)
        return Lease(ticket)
    }

    fun isCurrent(lease: Lease): Boolean = commands.isCurrent(lease.ticket)

    fun deliverIfCurrent(lease: Lease, action: () -> Unit): Boolean =
        commands.deliverIfCurrent(lease.ticket, action)

    /** Releases failover-owned state only if this attempt still owns the playback generation.
     * A late exception from an older activation must never clear a newer attempt's busy flag.
     */
    fun finishIfCurrent(lease: Lease, release: () -> Unit): Boolean =
        commands.deliverIfCurrent(lease.ticket, release)
}
