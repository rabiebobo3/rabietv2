package com.rabie.tv2.domain.playback

/** One screen's playback authority. Player instances remain platform-owned; this object owns
 * command generations and the identity slots shared by the normal and speculative player paths. */
class PlaybackSession191<P : Any> {
    val commands = PlaybackCommandOwner191()
    val players = PlaybackPlayerOwner191<P>()

    fun beginSwitch(target: String): PlaybackCommandOwner191.Ticket = commands.beginSwitch(target)
    fun beginPlay(): PlaybackCommandOwner191.Ticket = commands.beginPlay()
    fun beginPause(): PlaybackCommandOwner191.Ticket = commands.beginPause()
    fun beginStop(): PlaybackCommandOwner191.Ticket = commands.beginStop()
    fun onBackground(): PlaybackCommandOwner191.Ticket? = commands.onBackground()
    fun onForeground() = commands.onForeground()
    fun isCurrent(ticket: PlaybackCommandOwner191.Ticket): Boolean = commands.isCurrent(ticket)
    fun deliverIfCurrent(ticket: PlaybackCommandOwner191.Ticket, action: () -> Unit): Boolean =
        commands.deliverIfCurrent(ticket, action)
    fun close() = commands.close()
}

/** Executes platform effects only while the command ticket still owns the selected playback. */
class PlaybackEngine191<C>(
    private val commands: PlaybackCommandOwner191,
    private val port: Port<C>
) {
    constructor(session: PlaybackSession191<*>, port: Port<C>) : this(session.commands, port)

    interface Port<C> {
        fun assign(target: C) {}
        fun prepare(target: C) {}
        fun play()
        fun pause() {}
        fun stop() {}
    }

    fun select(targetId: String): PlaybackCommandOwner191.Ticket = commands.beginSwitch(targetId)

    fun runIfCurrent(ticket: PlaybackCommandOwner191.Ticket, action: () -> Unit): Boolean =
        commands.deliverIfCurrent(ticket, action)

    fun executePlay(ticket: PlaybackCommandOwner191.Ticket): Boolean = executePlay(ticket) { port.play() }

    fun executePlay(ticket: PlaybackCommandOwner191.Ticket, action: () -> Unit): Boolean {
        val playTicket = commands.beginPlayIfCurrent(ticket) ?: return false
        return commands.deliverIfCurrent(playTicket, action)
    }

    fun switch(targetId: String, target: C): PlaybackCommandOwner191.Ticket {
        val ticket = commands.beginSwitch(targetId)
        commands.deliverIfCurrent(ticket) { port.assign(target); port.prepare(target); port.play() }
        return ticket
    }

    fun play(): PlaybackCommandOwner191.Ticket = commands.beginPlay().also { ticket ->
        commands.deliverIfCurrent(ticket) { port.play() }
    }

    fun pause(): PlaybackCommandOwner191.Ticket = commands.beginPause().also { ticket ->
        commands.deliverIfCurrent(ticket) { port.pause() }
    }

    fun stop(): PlaybackCommandOwner191.Ticket = commands.beginStop().also { ticket ->
        commands.deliverIfCurrent(ticket) { port.stop() }
    }
}

/** Platform-neutral recovery attempt policy, scoped to the playback session generation. */
class PlaybackRecovery191(private val commands: PlaybackCommandOwner191) {
    constructor(session: PlaybackSession191<*>) : this(session.commands)
    data class Attempt(val generation: Long, val number: Int, val reason: String, internal val token: Long)
    private var attempts = 0
    private var lastGeneration = -1L
    private var nextToken = 0L
    private var activeToken = 0L

    /**
     * A new recovery attempt supersedes delayed work from the previous attempt in the same
     * playback generation. Read the command generation before taking this monitor so the
     * lock order never becomes recovery -> command (delivery uses command -> recovery).
     */
    fun begin(reason: String, maxAttempts: Int): Attempt? {
        if (maxAttempts <= 0) return null
        val generation = commands.generation()
        return synchronized(this) {
            if (generation != lastGeneration) { attempts = 0; lastGeneration = generation }
            if (attempts >= maxAttempts) return@synchronized null
            attempts++
            activeToken = ++nextToken
            Attempt(generation, attempts, reason, activeToken)
        }
    }

    fun isCurrent(attempt: Attempt): Boolean {
        if (!commands.isGenerationCurrent(attempt.generation)) return false
        return synchronized(this) {
            attempt.generation == lastGeneration && attempt.token == activeToken
        }
    }

    /** Both the playback generation and latest recovery-attempt token are checked at delivery. */
    fun deliverIfCurrent(attempt: Attempt, action: () -> Unit): Boolean {
        var delivered = false
        commands.deliverIfGeneration(attempt.generation) {
            synchronized(this) {
                if (attempt.generation == lastGeneration && attempt.token == activeToken) {
                    delivered = true
                    action()
                }
            }
        }
        return delivered
    }

    fun reset() {
        val generation = commands.generation()
        synchronized(this) {
            attempts = 0
            lastGeneration = generation
            activeToken = ++nextToken
        }
    }
}

/** Lifecycle-to-command bridge. Android callbacks stay in the app adapter; generation semantics
 * live here and are shared with the engine and all request owners. */
class PlaybackLifecycle191(private val commands: PlaybackCommandOwner191) {
    constructor(session: PlaybackSession191<*>) : this(session.commands)
    fun paused(): PlaybackCommandOwner191.Ticket = commands.beginPause()
    fun stopped(): PlaybackCommandOwner191.Ticket = commands.beginStop()
    fun foreground() = commands.onForeground()
    fun destroyed() = commands.close()
}
