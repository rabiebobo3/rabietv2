package com.rabie.tv2.domain.favorites

/**
 * Pure-JVM home category pin key & dual-format serialization policy extracted from
 * HomePicksPreferences191 (continuation 95). Preserves the legacy "mode|category" key contract.
 */
object HomePicksPolicy191 {
    data class ToggleResult(val added: Boolean, val updated: Set<String>, val joinedCsv: String)

    fun key(mode: String, category: String): String = "$mode|$category"

    fun contains(current: Set<String>, mode: String, category: String): Boolean =
        current.contains(key(mode, category))

    fun toggle(current: Set<String>, mode: String, category: String): ToggleResult {
        val next = LinkedHashSet(current)
        val k = key(mode, category)
        val added = if (next.contains(k)) {
            next.remove(k)
            false
        } else {
            next.add(k)
            true
        }
        return ToggleResult(added, next, next.joinToString(","))
    }
}
