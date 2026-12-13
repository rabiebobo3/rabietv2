package com.rabie.tv2.domain.sources

/** Genres name the live groups; movies/series must never delay the live download.
 * A nonempty group index alone is not a successful channel download. */
class StalkerLiveFirstCoordinator(private val port: StalkerContentCoordinator.Port, private val valid: () -> Boolean) {
    fun load(base: String) {
        if (!valid()) return
        port.setPending(3)
        port.stage(0)
        port.genres(base) genres@{
            if (!valid()) return@genres
            port.live(base) live@{
                if (!valid()) return@live
                port.ui publish@{
                    if (!valid()) return@publish
                    if (port.liveItems() <= 0) {
                        port.setPending(0); port.hideLoading()
                        if (!port.silent) port.emptyNotice()
                        port.failover()
                        return@publish
                    }
                    port.loaded = true; port.cleanNames(); port.save(); port.hideLoading(); port.setMode()
                    if (!valid()) return@publish
                    port.stage(1)
                    port.movies(base) movies@{
                        if (!valid()) return@movies
                        port.ui movieUi@{
                            if (!valid()) return@movieUi
                            port.save(); port.setMode(); port.stage(2)
                            port.series(base) series@{
                                if (!valid()) return@series
                                port.ui finish@{
                                    if (!valid()) return@finish
                                    port.setPending(0); port.save(); port.setMode()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
