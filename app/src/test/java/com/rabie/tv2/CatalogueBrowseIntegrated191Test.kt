package com.rabie.tv2

import com.rabie.tv2.core.ui.getT
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191;
import com.rabie.tv2.domain.library.PersonalLibrary191;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.features.catalogue.screen.itemOrderKey156
import com.rabie.tv2.features.catalogue.screen.readOrder156
import com.rabie.tv2.features.main.ui.isAdultContent
import com.rabie.tv2.features.main.util.catalogueSnapshot136
import com.rabie.tv2.features.main.util.databaseSnapshot136
import com.rabie.tv2.features.sources.stalker.isStalkerServer
import java.util.Collections;
import org.junit.Assert.*;
import org.junit.Test;

class CatalogueBrowseIntegrated191Test {
 @Test fun projectionsMatchFrozenAcrossModesProviderCategoriesHiddenKidsAndSavedOrders() {
  for(seed in 0..31) for(kind in listOf("live","movie","series","fav","unknown")) {
   val library=PersonalLibrary191({ChannelRecord()},{},{})
   var kids=seed and 1 !=0;val portal=seed and 2 !=0
   val db=(0..29).map{ i->ChannelRecord().also{it.id="id$i";it.n=if(i%5==0)"adult" else "safe";it.g=listOf("News","adult","Sport")[i%3];it.pid=if(i%4==0)"season" else "root";it.order=if(i%7==0)Int.MIN_VALUE else if(i%7==1)Int.MAX_VALUE else i%3;it.streamType=listOf("live","movie","series")[i%3];it.isDeleted=i%8==0} }
   if(seed and 4 !=0)library.deletedGroups.add("Sport")
   val live=linkedMapOf("News" to db.toMutableList(),"adult" to db.toMutableList());val movie=linkedMapOf("Sport" to db.toMutableList());val series=linkedMapOf("Series" to db.toMutableList())
   val cats=if(seed and 8 !=0)linkedMapOf("2" to "Sport","1" to "News","3" to "adult")else linkedMapOf()
   val genres=linkedMapOf("1" to "News","2" to "Other")
   val trace= arrayListOf<String>()
   val snapshot:(Map<String,MutableList<ChannelRecord>>)->Map<String,MutableList<ChannelRecord>> = {trace.add("map");LinkedHashMap(it)}
   val database:()->List<ChannelRecord> = {trace.add("db");db}
   val type:(ChannelRecord)->String={trace.add("type:"+it.id);it.streamType}
   val adult:(ChannelRecord)->Boolean={trace.add("adult:"+it.id);it.n.contains("adult")}
   val order:(String)->List<String> = {trace.add("order:"+it);if(seed and 16 !=0)listOf("id29","id20","News")else emptyList()}
   val key:(ChannelRecord)->String={trace.add("key:"+it.id);it.id}
   val arrange:(List<String>,List<String>)->List<String> = {g,s->trace.add("arrange");g.sortedBy{val n=s.indexOf(it);if(n<0)Int.MAX_VALUE else n}}
   val old=FrozenBrowseProjection191(library,{kids},{portal},{live},{movie},{series},{cats},{cats},{genres},snapshot,database,type,adult,order,key,arrange)
   val new=CatalogueBrowseProjection191(library,{kids},{portal},{live},{movie},{series},{cats},{cats},{genres},snapshot,database,type,adult,order,key,arrange)
   val expected=old.groups(kind);val oldTrace=trace.toList();trace.clear();assertEquals(expected,new.groups(kind));assertEquals(oldTrace,trace);trace.clear()
   for(cat in listOf("News","adult","Sport"))for(pid in listOf("root","season")) {
    val a=old.gallery(pid,{kind},{cat});val events=trace.toList();trace.clear();val b=new.gallery(pid,{kind},{cat});assertEquals(a,b);assertEquals(events,trace);for(i in a.indices)assertSame(a[i],b[i]);trace.clear()
   }
   assertEquals(old.personal(db),new.personal(db));kids=!kids;assertEquals(old.personal(db),new.personal(db))
  }
 }
 @Test fun sourceReadFailuresStillPropagateBeforeLaterCallbacks() {
  val lib=PersonalLibrary191({ChannelRecord()},{},{})
  val map=linkedMapOf<String,MutableList<ChannelRecord>>();val cats=linkedMapOf<String,String>()
  val p=CatalogueBrowseProjection191(lib,{false},{false},{map},{map},{map},{cats},{cats},{cats},{throw IllegalStateException()},{throw IllegalArgumentException()},{it.streamType},{false},{error("order must not read")},{it.id},{g,_->g})
  try{p.groups("live");fail()}catch(_:IllegalStateException){}
  try{p.gallery("root",{"live"},{"g"});fail()}catch(_:IllegalArgumentException){}
 }
}

/** Browsing projection only: no views, Activity, provider requests or preferences.
 * Dependencies are suppliers so reads stay at their original sequence points, not eager snapshots.
 */
private class FrozenBrowseProjection191<T : ChannelRecord>(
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
