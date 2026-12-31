package com.rabie.tv2.domain.sources

/** Preserves the legacy rescue-link acceptance and exact-string deduplication rule. */
object RescueLinkCollectionPolicy191 {
    fun legacyUrl(urlField: String?, directValue: String?): String? = urlField ?: directValue

    fun panelUrls(l1: String?, l2: String?, l3: String?, l4: String?): List<String?> =
        listOf(l1, l2, l3, l4)

    fun shouldAdd(candidate: String?, existing: Collection<String>): Boolean =
        candidate != null && candidate.startsWith("http") && candidate !in existing
}
