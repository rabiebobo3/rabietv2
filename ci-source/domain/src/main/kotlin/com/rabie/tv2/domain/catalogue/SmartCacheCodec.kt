package com.rabie.tv2.domain.catalogue

import java.io.Reader;
import java.io.Writer;

/** Existing on-disk envelope; generic entries avoid depending on an Activity model. */
class SmartCacheSnapshot<T> {
    val entries: MutableList<T> = ArrayList()
    var stalkerMovieCategories: MutableMap<String, String> = LinkedHashMap()
    var stalkerSeriesCategories: MutableMap<String, String> = LinkedHashMap()
    var stalkerGenres: MutableMap<String, String> = HashMap()
    var xtLiveCats: MutableMap<String, String> = HashMap()
    var xtVodCats: MutableMap<String, String> = HashMap()
    var xtSeriesCats: MutableMap<String, String> = HashMap()
    /** Publication policy only; caller keeps collection monitors and concrete screen effects.
     * Keep partial writes, live filter reads, empty-section retention and category-map identity.
     * No catch/rollback: loadSmartCache retains its original outer Throwable boundary.
     */
    fun restore191(port: RestorePort<T>): Boolean {
        val restored = entries
        val stm = stalkerMovieCategories; val sse = stalkerSeriesCategories
        val sgn = stalkerGenres; val xlc = xtLiveCats
        val xvc = xtVodCats; val xsc = xtSeriesCats
        if (!restored.isEmpty()) {
            port.clearDatabase()
            port.appendDatabase(restored)
            port.clearLive(); port.clearMovies(); port.clearSeries()
            for (entry in port.databaseSnapshot()) {
                if (port.deleted(entry)) continue
                if (port.kidsMode && port.adult(entry)) continue
                if (port.deletedGroup(entry)) continue
                val type = port.type(entry)
                if (type.equals("movie")) port.addMovie(entry)
                else if (type.equals("series")) port.addSeries(entry)
                else port.addLive(entry)
            }
        }
        if (!stm.isEmpty()) port.movieCategories(stm)
        if (!sse.isEmpty()) port.seriesCategories(sse)
        if (!sgn.isEmpty()) port.genres(sgn)
        if (!xlc.isEmpty()) port.xtLive(xlc)
        if (!xvc.isEmpty()) port.xtVod(xvc)
        if (!xsc.isEmpty()) port.xtSeries(xsc)
        return port.hasDatabaseEntries()
    }

    interface RestorePort<T> {
        fun clearDatabase()
        fun appendDatabase(entries: MutableList<T>)
        fun clearLive()
        fun clearMovies()
        fun clearSeries()
        fun databaseSnapshot(): Iterable<T>
        fun deleted(entry: T): Boolean
        val kidsMode: Boolean
        fun adult(entry: T): Boolean
        fun deletedGroup(entry: T): Boolean
        fun type(entry: T): String
        fun addMovie(entry: T)
        fun addSeries(entry: T)
        fun addLive(entry: T)
        fun movieCategories(value: MutableMap<String, String>)
        fun seriesCategories(value: MutableMap<String, String>)
        fun genres(value: MutableMap<String, String>)
        fun xtLive(value: MutableMap<String, String>)
        fun xtVod(value: MutableMap<String, String>)
        fun xtSeries(value: MutableMap<String, String>)
        fun hasDatabaseEntries(): Boolean
    }

}

/** Owns and closes supplied reader/writer. Caller owns file choice, TTL and UI changes. */
interface SmartCacheCodec<T> {
    fun read(source: Reader, onReadError: (Throwable) -> Unit): SmartCacheSnapshot<T>
    fun write(target: Writer, nextChunk: (Int, Int) -> MutableList<T>, categories: SmartCacheSnapshot<T>, timestamp: Long, serverId: String)
}
