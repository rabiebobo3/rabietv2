package com.rabie.tv2.core.common.ui

/**
 * One instance per screen for each lazily built binding, keyed by a stable name.
 * Replaces per-property `lazy` delegates when binding declarations move into separate files.
 */
internal class BindingCache191 {
    private val values = HashMap<String, Any>()
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> get(key: String, create: () -> T): T = values.getOrPut(key) { create() } as T
}
