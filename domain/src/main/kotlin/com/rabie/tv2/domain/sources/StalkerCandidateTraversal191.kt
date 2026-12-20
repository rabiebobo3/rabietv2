package com.rabie.tv2.domain.sources

import java.util.concurrent.atomic.AtomicBoolean

/**
 * Owns ordered Stalker endpoint fallback independently of Android/Data transport.
 * A candidate is accepted only when its response processor explicitly accepts it.
 * Each transport callback is consumed once; invalidated source work is never advanced.
 */
class StalkerCandidateTraversal191 {
    fun traverse(
        candidates: List<String>?,
        startIndex: Int = 0,
        isCurrent: () -> Boolean = { true },
        request: (String, (String) -> Unit, (String?) -> Unit) -> Unit,
        accept: (String) -> Boolean,
        onAccepted: () -> Unit,
        onExhausted: () -> Unit,
        onAcceptedFailure: (Exception) -> Boolean = { false }
    ) {
        if (startIndex < 0) throw IndexOutOfBoundsException("startIndex: $startIndex")
        val urls = candidates ?: emptyList()
        val terminal = AtomicBoolean(false)

        fun exhaust() {
            if (isCurrent() && terminal.compareAndSet(false, true)) onExhausted()
        }

        fun attempt(index: Int) {
            if (!isCurrent() || terminal.get()) return
            if (index < 0 || index >= urls.size) {
                exhaust()
                return
            }
            val callbackConsumed = AtomicBoolean(false)
            fun rejectAndAdvance() {
                if (!callbackConsumed.compareAndSet(false, true) || !isCurrent() || terminal.get()) return
                attempt(index + 1)
            }
            try {
                request(urls[index], { response ->
                    if (!callbackConsumed.compareAndSet(false, true) || !isCurrent() || terminal.get()) return@request
                    // Response-processing exceptions belong to the callback consumer, not to
                    // candidate rejection; preserve their original boundary instead of retrying.
                    val accepted = accept(response)
                    if (!isCurrent() || terminal.get()) return@request
                    if (accepted) {
                        try {
                            onAccepted()
                        } catch (error: Exception) {
                            if (onAcceptedFailure(error)) {
                                if (isCurrent() && !terminal.get()) attempt(index + 1)
                                return@request
                            }
                            throw error
                        }
                        terminal.compareAndSet(false, true)
                    } else {
                        attempt(index + 1)
                    }
                }, { rejectAndAdvance() })
            } catch (error: Exception) {
                // Only a failure before either callback is equivalent to the transport error callback.
                // Exceptions thrown by response/completion handlers must retain their original boundary.
                if (callbackConsumed.compareAndSet(false, true)) {
                    if (isCurrent() && !terminal.get()) attempt(index + 1)
                } else {
                    throw error
                }
            }
        }

        attempt(startIndex)
    }
}
