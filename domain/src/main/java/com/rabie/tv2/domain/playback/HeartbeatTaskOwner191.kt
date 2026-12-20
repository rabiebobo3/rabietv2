package com.rabie.tv2.domain.playback
import com.rabie.tv2.domain.account.*
/** Platform-neutral scheduling boundary for one screen's recurring heartbeat task. */
interface HeartbeatTaskScheduler191 {
    fun postHeartbeat(task: Runnable, delayMillis: Long)
    fun postMain(task: Runnable, delayMillis: Long)
    fun removeHeartbeat(task: Runnable)
    fun removeMain(task: Runnable)
}

/**
 * Owns the active heartbeat runnable and every delayed main-thread action it creates.
 * A callback already dequeued when stop/close occurs is still rejected by its generation gate.
 * The owner does not retain an Activity; Android handlers are supplied by the app adapter.
 */
class HeartbeatTaskOwner191(private val scheduler: HeartbeatTaskScheduler191) {
    private var generation = 0L
    private var closed = false
    private var delegate: Runnable? = null
    private var guardedHeartbeat: Runnable? = null
    private var heartbeatPending = false
    private val guardedMain = LinkedHashSet<Runnable>()

    @Synchronized
    fun start(create: () -> Runnable): Boolean {
        if (closed) return false
        stopLocked()
        val runGeneration = generation
        val task = create()
        lateinit var guarded: Runnable
        guarded = Runnable {
            synchronized(this) {
                val accepted = !closed && generation == runGeneration && guardedHeartbeat === guarded
                if (accepted) {
                    heartbeatPending = false
                    task.run()
                }
            }
        }
        delegate = task
        guardedHeartbeat = guarded
        heartbeatPending = true
        scheduler.postHeartbeat(guarded, 0L)
        return true
    }

    /** Called by Heartbeat191 when it wants to schedule its next tick. */
    @Synchronized
    fun postHeartbeat(task: Runnable, delayMillis: Long) {
        if (!closed && delegate === task && !heartbeatPending) guardedHeartbeat?.let {
            heartbeatPending = true
            scheduler.postHeartbeat(it, delayMillis)
        }
    }

    /**
     * Enqueue work created by the active Tick. The Tick identity binds the callback to the
     * generation that created it; contextIsCurrent is captured by the caller at creation time
     * (for example channel identity + source lease), never sampled to grant an old callback
     * membership in a newer session.
     */
    @Synchronized
    fun postOwned(ownerTask: Runnable, action: () -> Unit, contextIsCurrent: () -> Boolean = { true }) {
        if (closed || delegate !== ownerTask || !contextIsCurrent()) return
        val runGeneration = generation
        lateinit var guarded: Runnable
        guarded = Runnable {
            synchronized(this) {
                val sameSession = !closed && generation == runGeneration && delegate === ownerTask
                val stillPending = guardedMain.remove(guarded)
                if (sameSession && stillPending && contextIsCurrent()) action()
            }
        }
        guardedMain.add(guarded)
        scheduler.postMain(guarded, 0L)
    }

    /** Delayed UI/recovery work is tied to the same heartbeat generation and cancelled on stop. */
    @Synchronized
    fun postMain(task: Runnable, delayMillis: Long) {
        // Heartbeat191 passes its Tick instance here. Reject a tick that raced with a restart.
        if (closed || delegate !== task) return
        val runGeneration = generation
        lateinit var guarded: Runnable
        guarded = Runnable {
            synchronized(this) {
                val accepted = !closed && generation == runGeneration && guardedMain.remove(guarded)
                if (accepted) task.run()
            }
        }
        guardedMain.add(guarded)
        scheduler.postMain(guarded, delayMillis)
    }

    @Synchronized
    fun stop() {
        if (!closed) stopLocked()
    }

    @Synchronized
    fun close() {
        if (closed) return
        stopLocked()
        closed = true
        generation++
    }

    @Synchronized
    fun isRunning(): Boolean = !closed && delegate != null

    private fun stopLocked() {
        generation++
        val heartbeat = guardedHeartbeat
        delegate = null
        guardedHeartbeat = null
        heartbeatPending = false
        if (heartbeat != null) scheduler.removeHeartbeat(heartbeat)
        val pending = guardedMain.toList()
        guardedMain.clear()
        pending.forEach(scheduler::removeMain)
    }
}
