package com.rabie.tv2.presentation.adapters

/** Single-UI-thread transactions. Reentrant work runs after the current mutation, never inside it. */
internal class UiMutationQueue191 {
    private val pending = java.util.ArrayDeque<() -> Unit>()
    private var draining = false
    private var closed = false
    fun submit(action: () -> Unit) {
        if (closed) return
        pending.addLast(action)
        if (draining) return
        draining = true
        try {
            while (!closed && pending.isNotEmpty()) pending.removeFirst().invoke()
        } catch (failure: Throwable) {
            pending.clear()
            throw failure
        } finally { draining = false }
    }
    fun close() { closed = true; pending.clear() }
}
