package com.rabie.tv2.domain.collections

/** Java Map.getOrDefault semantics without an Android24 interface-method dependency. */
fun <K, V> Map<K, V>.valueOrDefaultCompat(key: K, defaultValue: V): V {
    val value = get(key)
    @Suppress("UNCHECKED_CAST")
    return if (value != null || containsKey(key)) value as V else defaultValue
}
