package com.rabie.tv2.domain.sources

/** Preserves the legacy rescue-link acceptance and exact-string deduplication rule. */
object RescueLinkCollectionPolicy191 {
    fun shouldAdd(candidate: String?, existing: Collection<String>): Boolean =
        candidate != null && candidate.startsWith("http") && candidate !in existing
}
