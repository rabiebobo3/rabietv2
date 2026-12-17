package com.rabie.tv2.domain.sources
/** Publish the small browsing index before fetching the full live-channel snapshot.
 * Keeps the existing full live snapshot for global search/offline catalogue compatibility;
 * movie/series entries remain fetched by the existing per-category loaders.
 * The screen also supports independent per-genre loading; the full snapshot is retained.
 */
class StalkerIndexFirstCoordinator(
    private val port: StalkerContentCoordinator.Port,
    private val valid: () -> Boolean
) {
    private fun once(action: () -> Unit): () -> Unit {
        val delivered = java.util.concurrent.atomic.AtomicBoolean(false)
        return { if (valid() && delivered.compareAndSet(false, true) && valid()) action() }
    }

    fun load(base: String) {
        if (!valid()) return
        port.setPending(3)
        port.genres(base, once genres@{
            if (!valid()) return@genres
            port.movies(base, once movies@{
                if (!valid()) return@movies
                port.series(base, once series@{
                    if (!valid()) return@series
                    port.ui publish@{
                        if (!valid()) return@publish
                        // The small index can be browsed while the live snapshot is in transit.
                        val published = port.totalGroups() > 0
                        if (published) {
                            port.loaded = true
                            port.hideLoading()
                            // An index is not a full snapshot; do not overwrite an older cache.
                            port.setMode()
                        }
                        if (!valid()) return@publish
                        port.live(base, once live@{
                            if (!valid()) return@live
                            port.ui finish@{
                                if (!valid()) return@finish
                                port.setPending(0)
                                if (port.totalGroups() > 0) {
                                    // User may already be in a group, movie or search. Never reset
                                    // navigation or hide a later operation's loading indicator.
                                    if (!published) {
                                        port.hideLoading()
                                        port.cleanNames()
                                        port.loaded = true
                                        port.setMode()
                                    }
                                    if (port.liveSnapshotComplete()) port.save()
                                } else {
                                    port.hideLoading()
                                    if (!port.silent) port.emptyNotice()
                                    port.failover()
                                }
                            }
                        })
                    }
                })
            })
        })
    }
}
