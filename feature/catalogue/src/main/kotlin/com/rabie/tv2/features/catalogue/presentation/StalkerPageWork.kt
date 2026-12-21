package com.rabie.tv2.features.catalogue.presentation

import java.util.concurrent.Executors;

/** Serial parsing keeps page mutation ordered, off the main/UI thread.
 * Repository validity checks discard queued work after source/category state invalidation.
 */
object StalkerPageWork {
    private val parser = Executors.newSingleThreadExecutor { task ->
        Thread(task, "stalker-page-parser").apply { isDaemon = true }
    }
    fun execute(work: () -> Unit) { parser.execute { work() } }
}
