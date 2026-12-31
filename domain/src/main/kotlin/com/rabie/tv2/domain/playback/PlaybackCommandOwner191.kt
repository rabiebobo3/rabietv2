package com.rabie.tv2.domain.playback

/**
 * Screen-scoped authority for playback commands and asynchronous work.
 * A newer switch/stop/destroy invalidates every ticket issued before it. Cancellation callbacks
 * are always invoked after leaving the monitor so a transport cannot deadlock the owner.
 * This class deliberately knows nothing about Android, Media3, views, or MainActivity.
 */
class PlaybackCommandOwner191 {
    enum class State { IDLE, ACTIVE, PAUSED, STOPPED, DESTROYED }
    enum class Command { PLAY, PAUSE, STOP, SWITCH }

    data class Ticket internal constructor(val generation: Long, val command: Command, val target: String?)

    private val monitor = Any()
    private var generation = 0L
    private var state = State.IDLE
    private var currentTarget: String? = null
    private val cancellations = LinkedHashMap<Long, LinkedHashMap<Long, () -> Unit>>()
    private var nextCancellationId = 0L

    /** A completed transport can detach its cancellation callback before the next command.
     * Closing is idempotent and safe when completion races with generation invalidation.
     */
    class CancellationRegistration internal constructor(
        private val owner: PlaybackCommandOwner191,
        private val generation: Long,
        private val id: Long
    ) : AutoCloseable {
        private val closed = java.util.concurrent.atomic.AtomicBoolean(false)
        override fun close() {
            if (closed.compareAndSet(false, true)) owner.unregisterCancellation(generation, id)
        }
    }

    fun state(): State = synchronized(monitor) { state }
    fun currentTarget(): String? = synchronized(monitor) { currentTarget }
    fun generation(): Long = synchronized(monitor) { generation }

    /** Checks a delayed/platform callback lease without running caller code under the owner lock. */
    fun isGenerationCurrent(expectedGeneration: Long): Boolean = synchronized(monitor) {
        state != State.DESTROYED && generation == expectedGeneration
    }

    /** Begins a new target selection and invalidates/cancels all work for the prior selection. */
    fun beginSwitch(target: String): Ticket = begin(Command.SWITCH, target, State.ACTIVE)

    fun beginPlay(): Ticket = beginCurrent(Command.PLAY, State.ACTIVE)

    /** Promotes a still-current switch/start ticket into the PLAY command without allowing a
     * stale selection to start after a newer switch. Cancellation callbacks run outside the lock. */
    fun beginPlayIfCurrent(ticket: Ticket): Ticket? {
        val callbacks: List<() -> Unit>
        val next: Ticket
        synchronized(monitor) {
            // Only a still-current target selection may be promoted to PLAY. Accepting a
            // PAUSE/STOP ticket here would let a delayed UI callback resurrect playback
            // after the user explicitly paused or stopped the session.
            if (state == State.DESTROYED || ticket.generation != generation ||
                ticket.command != Command.SWITCH || ticket.target != currentTarget
            ) return null
            generation++
            callbacks = cancellations.values.flatMap { it.values }
            cancellations.clear()
            state = State.ACTIVE
            next = Ticket(generation, Command.PLAY, currentTarget)
        }
        callbacks.forEach { cancel -> try { cancel() } catch (_: Exception) { } }
        return next
    }
    fun beginPause(): Ticket = beginCurrent(Command.PAUSE, State.PAUSED)
    fun beginStop(): Ticket = beginCurrent(Command.STOP, State.STOPPED)

    private fun beginCurrent(command: Command, next: State): Ticket {
        val callbacks: List<() -> Unit>
        val ticket: Ticket
        synchronized(monitor) {
            check(state != State.DESTROYED) { "Playback session is destroyed" }
            generation++
            callbacks = cancellations.values.flatMap { it.values }
            cancellations.clear()
            state = next
            ticket = Ticket(generation, command, currentTarget)
        }
        callbacks.forEach { cancel -> try { cancel() } catch (_: Exception) { } }
        return ticket
    }

    private fun begin(command: Command, target: String?, next: State): Ticket {
        val callbacks: List<() -> Unit>
        val ticket: Ticket
        synchronized(monitor) {
            check(state != State.DESTROYED) { "Playback session is destroyed" }
            generation++
            callbacks = cancellations.values.flatMap { it.values }
            cancellations.clear()
            if (command == Command.SWITCH) currentTarget = target
            state = next
            ticket = Ticket(generation, command, target)
        }
        callbacks.forEach { cancel -> try { cancel() } catch (_: Exception) { } }
        return ticket
    }

    /** Registers transport cancellation only while the ticket still owns the current generation. */
    fun registerCancellationHandle(ticket: Ticket, cancel: () -> Unit): CancellationRegistration? = synchronized(monitor) {
        if (state == State.DESTROYED || ticket.generation != generation) return@synchronized null
        val id = ++nextCancellationId
        cancellations.getOrPut(ticket.generation) { LinkedHashMap() }[id] = cancel
        CancellationRegistration(this, ticket.generation, id)
    }

    /** Compatibility API for owners whose cancellation lifetime is the whole generation. */
    fun registerCancellation(ticket: Ticket, cancel: () -> Unit): Boolean =
        registerCancellationHandle(ticket, cancel) != null

    private fun unregisterCancellation(expectedGeneration: Long, id: Long) = synchronized(monitor) {
        val registrations = cancellations[expectedGeneration] ?: return@synchronized
        registrations.remove(id)
        if (registrations.isEmpty()) cancellations.remove(expectedGeneration)
    }

    fun isCurrent(ticket: Ticket): Boolean = synchronized(monitor) {
        state != State.DESTROYED && ticket.generation == generation
    }

    /** A callback must pass this gate before it mutates playback/session state. */
    fun deliverIfCurrent(ticket: Ticket, action: () -> Unit): Boolean = synchronized(monitor) {
        if (state == State.DESTROYED || ticket.generation != generation) return@synchronized false
        action()
        true
    }

    /** Atomically gates a domain lease that carries only its issuing generation. */
    fun deliverIfGeneration(expectedGeneration: Long, action: () -> Unit): Boolean = synchronized(monitor) {
        if (state == State.DESTROYED || expectedGeneration != generation) return@synchronized false
        action()
        true
    }

    /** Invalidates outstanding work but keeps the selected target for lifecycle resume. */
    fun onBackground(): Ticket? {
        val callbacks: List<() -> Unit>
        val ticket: Ticket
        synchronized(monitor) {
            if (state == State.DESTROYED) return null
            generation++
            callbacks = cancellations.values.flatMap { it.values }
            cancellations.clear()
            if (state == State.ACTIVE) state = State.PAUSED
            ticket = Ticket(generation, Command.PAUSE, currentTarget)
        }
        callbacks.forEach { cancel -> try { cancel() } catch (_: Exception) { } }
        return ticket
    }

    /** Marks the screen foreground again after its platform adapter has restored the player. */
    fun onForeground() = synchronized(monitor) {
        if (state == State.PAUSED || state == State.STOPPED) {
            if (currentTarget != null) state = State.ACTIVE else state = State.IDLE
        }
    }

    /** Invalidates all tickets and cancellation registrations permanently. */
    fun close() {
        val callbacks: List<() -> Unit>
        synchronized(monitor) {
            if (state == State.DESTROYED) return
            generation++
            state = State.DESTROYED
            currentTarget = null
            callbacks = cancellations.values.flatMap { it.values }
            cancellations.clear()
        }
        callbacks.forEach { cancel -> try { cancel() } catch (_: Exception) { } }
    }
}
