package com.rabie.tv2.features.catalogue.presentation
import com.rabie.tv2.domain.account.*

/** Activity-session paging ownership per kind/category, not one shared counter for every category. */
class StalkerCategoryPages {
    class State(lease: () -> Boolean) {
        @Volatile private var active = true
        val valid: () -> Boolean = { active && lease() }
        @Synchronized fun invalidate() { active = false }
        @Synchronized fun ifValid(work: () -> Unit) { if (valid()) work() }
        var maxPages = 40
        var nextPage = 1
        var inFlight = 0
        var done = false
        var finished = false
        var failed = false
    }
    private val states = HashMap<Pair<String,String>,State>()
    fun state(kind: String, categoryId: String, restartFailed: Boolean = false, lease: () -> (() -> Boolean)): State {
        val key = kind to categoryId
        val old = states[key]
        if (old != null && old.valid() && !(restartFailed && old.failed && old.inFlight == 0)) return old
        old?.invalidate()
        return State(lease()).also { states[key] = it }
    }
    fun clear() { states.values.forEach { it.invalidate() }; states.clear() }
}
