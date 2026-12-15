package com.rabie.tv2.domain.sources

/** Pure rescue-channel identity matching; Firebase decoding stays in the Sources adapter. */
object RescueChannelMatcher191 {
    /** Inputs must already use the shared RescueNames136 normalization. */
    fun matches(normalizedCandidates: Iterable<String>, normalizedTarget: String): Boolean {
        if (normalizedTarget.isBlank()) return false
        return normalizedCandidates.any { it == normalizedTarget }
    }
}
