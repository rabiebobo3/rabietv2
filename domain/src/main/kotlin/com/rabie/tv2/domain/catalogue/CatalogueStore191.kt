package com.rabie.tv2.domain.catalogue

/** Per-screen catalogue storage, not a cache copy. Preserve mutable/reassignable references,
 * synchronized wrappers, insertion order, and shallow item identity. No lifecycle or I/O policy.
 */
class CatalogueStore191<T> {
    var database: MutableList<T> = java.util.Collections.synchronizedList(ArrayList<T>())
    var live: MutableMap<String, MutableList<T>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<T>>())
    var movie: MutableMap<String, MutableList<T>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<T>>())
    var series: MutableMap<String, MutableList<T>> = java.util.Collections.synchronizedMap(LinkedHashMap<String, MutableList<T>>())
    var stalkerGenres: MutableMap<String, String> = HashMap<String, String>()
    var stalkerMovieCategories: MutableMap<String, String> = LinkedHashMap<String, String>()
    var stalkerSeriesCategories: MutableMap<String, String> = LinkedHashMap<String, String>()
    var m3uSeriesFolders: MutableMap<String, T> = HashMap<String, T>()
    var m3uSeasonFolders: MutableMap<String, T> = HashMap<String, T>()
    /** Clear current containers in the preserved load order, without replacing shared references. */
    fun clearForLoad191() {
        database.clear(); live.clear(); movie.clear(); series.clear()
        m3uSeriesFolders.clear(); m3uSeasonFolders.clear()
        stalkerGenres.clear(); stalkerMovieCategories.clear(); stalkerSeriesCategories.clear()
    }
}
