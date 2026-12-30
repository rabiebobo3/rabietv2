package com.rabie.tv2.domain.sources

/** One-shot owner for the two parallel panel/legacy rescue lookups and their shared timeout. */
class RescueSourceCompletionOwner191(expectedSources: Int = 2) {
    enum class Completion { REJECTED, WAITING, FINISH }

    init {
        require(expectedSources > 0) { "At least one rescue source is required" }
    }

    private var remaining = expectedSources
    private var completed = false

    @Synchronized
    fun canAccept(isCurrent: Boolean): Boolean = isCurrent && !completed

    /** Call after one source has been decoded; errors count as completed sources too. */
    @Synchronized
    fun sourceCompleted(isCurrent: Boolean): Completion {
        if (!isCurrent || completed) return Completion.REJECTED
        remaining--
        if (remaining == 0) {
            completed = true
            return Completion.FINISH
        }
        return Completion.WAITING
    }

    /** Timeout and the last source share the same terminal claim. */
    @Synchronized
    fun claimTimeout(isCurrent: Boolean): Boolean {
        if (!isCurrent || completed) return false
        completed = true
        return true
    }

    @Synchronized
    fun isCompleted(): Boolean = completed
}
