package com.rabie.tv2.domain.sources

/** Publish the small browsing index before fetching the full live-channel snapshot.
 * Keeps the existing full live snapshot for global search/offline catalogue compatibility;
 * movie/series entries remain fetched by the existing per-category loaders.
 * This is NOT yet lazy per-genre live loading.
 */
class StalkerIndexFirstCoordinator(
    private val port: StalkerContentCoordinator.Port,
    private val valid: () -> Boolean
) {
    fun load(base: String) {
        if (!valid()) return
        port.setPending(3)
        port.genres(base) genres@{
            if (!valid()) return@genres
            port.movies(base) movies@{
                if (!valid()) return@movies
                port.series(base) series@{
                    if (!valid()) return@series
                    port.ui publish@{
                        if (!valid()) return@publish
                        // The small index can be browsed while the live snapshot is in transit.
                        if (port.totalGroups() > 0) {
                            port.loaded = true
                            port.hideLoading()
                            port.save()
                            port.setMode()
                        }
                        if (!valid()) return@publish
                        port.live(base) live@{
                            if (!valid()) return@live
                            port.ui finish@{
                                if (!valid()) return@finish
                                port.setPending(0)
                                port.hideLoading()
                                if (port.totalGroups() > 0) {
                                    port.cleanNames()
                                    port.save()
                                    port.loaded = true
                                    port.setMode()
                                } else {
                                    if (!port.silent) port.emptyNotice()
                                    port.failover()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
