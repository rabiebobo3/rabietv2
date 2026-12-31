package com.rabie.tv2.domain.failover

import com.rabie.tv2.domain.model.ChannelKind191
import com.rabie.tv2.domain.model.ChannelRecord

/** Pure failover replay lookup. Preserves legacy exact-first, then substring matching order. */
object FailoverChannelMatcher191 {
    /**
     * Finds the first non-deleted channel of [type] whose normalized name exactly matches
     * [name]. If none exists, falls back to the legacy bidirectional substring match.
     * The supplied iterable's order is significant and is never changed.
     */
    @JvmStatic
    fun find(channels: Iterable<ChannelRecord>, name: String, type: String): ChannelRecord? {
        val target = normalize(name)
        val eligible = channels.filter { !it.isDeleted && ChannelKind191.classify(it) == type }
        eligible.firstOrNull { normalize(it.n) == target }?.let { return it }
        return eligible.firstOrNull {
            val candidate = normalize(it.n)
            candidate.isNotEmpty() && (candidate.contains(target) || target.contains(candidate))
        }
    }

    // Deliberately mirrors the historical MainFailoverExecution191 normalization exactly.
    private fun normalize(value: String): String = value.toLowerCase().replace(" ", "").replace("|", "")
}
