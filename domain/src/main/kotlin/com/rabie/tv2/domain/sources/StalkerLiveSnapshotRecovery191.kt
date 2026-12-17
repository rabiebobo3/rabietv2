package com.rabie.tv2.domain.sources

/** Tracks an unfinished content pipeline through live completion without letting old callbacks finish newer work. */
class StalkerLiveSnapshotRecovery191 {
    enum class Action { NONE, BACKGROUND_LIVE, RESTART_CONTENT }
    private data class Active(val ticket: Long, val backgroundSafe: Boolean)
    private var serial = 0L
    private var active: Active? = null
    private var retry = Action.NONE

    @Synchronized fun begin(backgroundSafe: Boolean): Long {
        val ticket = ++serial
        active = Active(ticket, backgroundSafe)
        return ticket
    }
    @Synchronized fun allowBackground(ticket: Long) {
        val current = active
        if (current != null && current.ticket == ticket) active = current.copy(backgroundSafe = true)
    }
    @Synchronized fun complete(ticket: Long) {
        if (active?.ticket == ticket) active = null
    }
    @Synchronized fun interrupt() {
        active?.let {
            val requested = if (it.backgroundSafe) Action.BACKGROUND_LIVE else Action.RESTART_CONTENT
            if (requested.ordinal > retry.ordinal) retry = requested
        }
        active = null
    }
    @Synchronized fun takeRetry(): Action {
        val value = retry
        retry = Action.NONE
        return value
    }
    @Synchronized fun reset() {
        active = null
        retry = Action.NONE
    }
}
