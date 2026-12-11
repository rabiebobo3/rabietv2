package com.rabie.tv2.domain.screen

/** Owns one listener lease and session state. Stale callbacks cannot mutate a replacement lease. */
class SessionLifecycle191<S : Any> {
    class Lease internal constructor()
    private var lease: Lease? = null
    private var remove: (() -> Unit)? = null
    private var closed = false
    var session: S? = null
        private set
    var connected = false
        private set
    val registered get() = remove != null
    fun attach(register: (Lease) -> (() -> Unit)): Lease? {
        if (closed) return null
        detach()
        val next = Lease(); lease = next
        try { remove = register(next) }
        catch (error: Throwable) { lease = null; throw error }
        return next
    }
    fun accept(ticket: Lease, value: S?, isConnected: Boolean, effect: () -> Unit = {}): Boolean {
        if (closed || lease !== ticket) return false
        session = value; connected = isConnected; effect(); return true
    }
    fun refresh(value: S?, isConnected: Boolean) {
        if (!closed) { session = value; connected = isConnected }
    }
    fun detach() {
        lease = null
        val cleanup = remove; remove = null
        cleanup?.invoke()
    }
    fun close() {
        closed = true
        try { detach() } finally { session = null; connected = false }
    }
}
