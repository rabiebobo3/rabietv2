package com.rabie.tv2.data.sources.xtream

import com.rabie.tv2.domain.catalogue.CatalogueStore191;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.XtreamSessionState191;
/** Binds provider decoding to live catalogue storage; no Activity, Android, UI or network.
 * Parser is constructed per response after the same category/duplicate snapshot reads.
 * Keep original catch boundaries, separate locks and current collection reads per access.
 */
class XtreamCatalogueContent191<T : ChannelRecord>(
    private val session: XtreamSessionState191,
    private val catalogue: CatalogueStore191<T>,
    private val parser: () -> XtreamCatalogueParser<T>,
    private val allow: (T) -> Boolean
) {
    fun categoryResponse(kind: String, response: String?) {
        val target = when (kind) { "live" -> session.xtLiveCats; "movie" -> session.xtVodCats; else -> session.xtSeriesCats }
        categories(response, target)
    }
    fun entryResponse(kind: String, response: String?) {
        when (kind) {
            "live" -> live(response)
            "movie" -> movies(response)
            else -> seriesEntries(response)
        }
    }
fun categories(json: String?, map: MutableMap<String, String>) {
    parser().categories(json, map)
}

fun live(json: String?) {
    parser().live(json, session.xtreamHost, session.xtreamUsername, session.xtreamPassword, session.xtLiveCats,
        nextOrder = { catalogue.database.size },
        allow = { allow(it) },
        emit = { channel ->
            synchronized(catalogue.database) { catalogue.database.add(channel) }
            synchronized(catalogue.live) { catalogue.live.getOrPut(channel.g) {
                java.util.Collections.synchronizedList(ArrayList<T>())
            }.add(channel) }
        })
}

fun movies(json: String?) {
try {
    val existingKeys = HashSet<String>()
    synchronized(catalogue.movie) { for ((name, items) in catalogue.movie) synchronized(items) {
        for (item in items) existingKeys.add(name + "\u0000" + item.id)
    } }
    parser().movies(json, session.xtreamHost, session.xtreamUsername, session.xtreamPassword, session.xtVodCats,
        nextOrder = { catalogue.database.size },
        allow = { allow(it) },
        emit = { channel ->
            synchronized(catalogue.database) { catalogue.database.add(channel) }
            synchronized(catalogue.movie) { catalogue.movie.getOrPut(channel.g) {
                java.util.Collections.synchronizedList(ArrayList<T>())
            }.add(channel) }
        }, existingKeys = existingKeys)
} catch (_: Exception) {}
}

fun seriesEntries(json: String?) {
try {
    val existingKeys = HashSet<String>()
    synchronized(catalogue.series) { for ((name, items) in catalogue.series) synchronized(items) {
        for (item in items) existingKeys.add(name + "\u0000" + item.id)
    } }
    parser().series(json, session.xtreamHost, session.xtreamUsername, session.xtreamPassword, session.xtSeriesCats,
        nextOrder = { catalogue.database.size },
        allow = { allow(it) },
        emit = { channel ->
            synchronized(catalogue.database) { catalogue.database.add(channel) }
            synchronized(catalogue.series) { catalogue.series.getOrPut(channel.g) {
                java.util.Collections.synchronizedList(ArrayList<T>())
            }.add(channel) }
        }, existingKeys = existingKeys)
} catch (_: Exception) {}
}

}
