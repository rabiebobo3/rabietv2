package com.rabie.tv2.domain.home

/** Chooses row contents only; no JSON, disk, widgets or screen dependency. */
object HomeRowsPolicy191 {
    data class Row<T>(val mode: String, val title: String, val items: List<T>)
    fun <T> select(catalogue: Map<String, List<T>>, picks: Set<String>, group: (T) -> String): List<Row<T>> {
        val definitions = listOf("live" to "📺 قنوات مباشرة", "movie" to "🎬 أفلام", "series" to "🎞️ مسلسلات")
        fun defaults() = definitions.mapNotNull { (mode, title) ->
            catalogue[mode]?.takeIf { it.isNotEmpty() }?.let { Row(mode, title, it) }
        }
        if (picks.isEmpty()) return defaults()
        val selected = arrayListOf<Row<T>>()
        for ((mode, _) in definitions) {
            val source = catalogue[mode].orEmpty()
            for (pick in picks) if (pick.startsWith("$mode|")) {
                val category = pick.substring(mode.length + 1)
                val items = source.asSequence().filter { group(it) == category }.take(15).toList()
                if (items.isNotEmpty()) selected.add(Row(mode, "📌 $category", items))
            }
        }
        return selected.ifEmpty { defaults() }
    }
    fun picks(stored: Set<String>?, fallback: String): MutableSet<String> {
        val result = HashSet(stored.orEmpty())
        if (result.isEmpty() && fallback.isNotEmpty()) fallback.split(',').forEach {
            val value = it.trim(); if (value.isNotEmpty()) result.add(value)
        }
        return result
    }
}
