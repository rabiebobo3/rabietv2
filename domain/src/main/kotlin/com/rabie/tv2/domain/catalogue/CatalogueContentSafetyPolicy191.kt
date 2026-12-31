package com.rabie.tv2.domain.catalogue

/** Shared adult-name matching for catalogue groups; flags retain each legacy surface's terms. */
object CatalogueContentSafetyPolicy191 {
    private val sharedGroupTerms = listOf("xxx", "adult", "porn", "sex", "18+", "+18", "للكبار")
    private val adultContentTerms = sharedGroupTerms + listOf("اباحي", "جنسي")

    fun isAdultGroupName(name: String, includeArabicKeyword: Boolean): Boolean {
        val normalized = name.toLowerCase()
        return sharedGroupTerms.any { normalized.contains(it) } ||
            (includeArabicKeyword && normalized.contains("اباحي"))
    }

    fun isAdultContent(name: String?, group: String?): Boolean {
        val normalized = ((name ?: "") + " " + (group ?: "")).toLowerCase()
        return adultContentTerms.any { normalized.contains(it) }
    }
}
