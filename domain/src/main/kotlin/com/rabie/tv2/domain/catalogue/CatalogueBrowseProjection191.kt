package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.favorites.PersonalLibrary191;
import com.rabie.tv2.domain.model.ChannelRecord;
import java.util.Collections;
/** Browsing projection only: no views, Activity, provider requests or preferences.
 * Dependencies are suppliers so reads stay at their original sequence points, not eager snapshots.
 */
class CatalogueBrowseProjection191<T : ChannelRecord>(
    private val library: PersonalLibrary191<T>,
    private val kids: () -> Boolean,
    private val stalker: () -> Boolean,
    private val liveMap: () -> MutableMap<String, MutableList<T>>,
    private val movieMap: () -> MutableMap<String, MutableList<T>>,
    private val seriesMap: () -> MutableMap<String, MutableList<T>>,
    private val movieCategories: () -> MutableMap<String, String>,
    private val seriesCategories: () -> MutableMap<String, String>,
    private val genres: () -> MutableMap<String, String>,
    private val catalogueSnapshot136: (Map<String, MutableList<T>>) -> Map<String, List<T>>,
    private val databaseSnapshot136: () -> List<T>,
    private val getT: (T) -> String,
    private val isAdultContent: (T) -> Boolean,
    private val readOrder156: (String) -> List<String>,
    private val itemOrderKey156: (T) -> String,
    private val arrangeGroups: (List<String>, List<String>) -> List<String>
) {
    private val live get() = liveMap()
    private val movie get() = movieMap()
    private val series get() = seriesMap()
    private val stalkerMovieCategories get() = movieCategories()
    private val stalkerSeriesCategories get() = seriesCategories()
    private val stalkerGenres get() = genres()
    private val isKidsMode get() = kids()
    private val personalLibrary191 get() = library
    private fun isStalkerServer() = stalker()

    fun groups(m: String): MutableList<String> {
var groups: MutableList<String> = ArrayList()
if (isStalkerServer()) {
if (m!!.equals(      "movie"      )) {
if (!stalkerMovieCategories.isEmpty()) { for (e1 in stalkerMovieCategories.entries) { if (!personalLibrary191.deletedGroups.contains(e1.value)) groups.add(e1.value); } } else { for (g0 in catalogueSnapshot136(movie).keys) { if (!personalLibrary191.deletedGroups.contains(g0)) groups.add(g0); } }
} else if (m!!.equals(      "series"      )) {
if (!stalkerSeriesCategories.isEmpty()) { for (e2 in stalkerSeriesCategories.entries) { if (!personalLibrary191.deletedGroups.contains(e2.value)) groups.add(e2.value); } } else { for (g0 in catalogueSnapshot136(series).keys) { if (!personalLibrary191.deletedGroups.contains(g0)) groups.add(g0); } }
} else {
var d: Map<String, MutableList<T>> = live
for (g in stalkerGenres.values + catalogueSnapshot136(d).keys) { if (!personalLibrary191.deletedGroups.contains(g) && !groups.contains(g)) groups.add(g); }
}
} else {
var d: Map<String, MutableList<T>> = (if (m!!.equals(      "movie"      )) movie else ((if (m!!.equals(      "series"      )) series else live)))
for (g in catalogueSnapshot136(d).keys) { if (!personalLibrary191.deletedGroups.contains(g)) groups.add(g); }
}
if (isKidsMode) {
var filteredGroups: MutableList<String> = ArrayList()
for (g in groups) {
var adult: Boolean = false
for (kw in arrayOf<String>(      "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      ,      "اباحي"      )) {
if (g.toLowerCase().contains(kw)) { adult = true; break; }
}
if (!adult) filteredGroups.add(g);
}
groups = filteredGroups;
}
val savedGroups156 = readOrder156("gorder_" + m)
val sortedGroups156 = arrangeGroups(groups, savedGroups156)
groups.clear(); groups.addAll(sortedGroups156)
return groups
    }

    fun gallery(pid: String, mode: () -> String, category: () -> String): MutableList<T> {
var filtered: MutableList<T> = ArrayList()
var expectedType: String = mode()
for (i in databaseSnapshot136()) {
var itemType: String = getT(i)
if (itemType.equals(expectedType) && i.g.equals(category()) && i.pid.equals(pid) && !i.isDeleted) {
if (isKidsMode && isAdultContent(i)) continue;
filtered.add(i);
}
}
val order156 = readOrder156("corder_" + mode() + "_" + category() + "_" + pid)
if (order156.isNotEmpty()) {
    val ranks156 = order156.withIndex().associate { it.value to it.index }
    // Stable sort keeps server order for newly discovered entries.
    filtered.sortWith(compareBy<T> { ranks156[itemOrderKey156(it)] ?: Int.MAX_VALUE })
} else Collections.sort(filtered, { a, b -> Integer.compare(a.order, b.order) })
return filtered
    }

    fun personal(items: List<T>): MutableList<T> {
        val filtered: MutableList<T> = ArrayList()
        for (c in items) if (!isKidsMode || !isAdultContent(c)) filtered.add(c)
        return filtered
    }
}
