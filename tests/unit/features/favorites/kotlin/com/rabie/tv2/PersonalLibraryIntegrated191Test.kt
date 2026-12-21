package com.rabie.tv2

import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191;
import com.rabie.tv2.data.repositories.favorites.SharedPreferencesPersonalLibraryStore191;
import com.rabie.tv2.domain.favorites.PersonalLibrary191;
import com.rabie.tv2.domain.model.ChannelRecord;
import java.lang.reflect.Proxy;
import org.junit.Assert.*;
import org.junit.Test;

private class MemoryPreferences191 {
 val values = linkedMapOf<String,String?>()
 val events = arrayListOf<String>()
 var failWrite = false
 val pref: SharedPreferences = Proxy.newProxyInstance(SharedPreferences::class.java.classLoader, arrayOf(SharedPreferences::class.java)) { _, method, args ->
  when(method.name) {
   "getString" -> { events.add("read:"+args!![0]); if(values.containsKey(args[0])) values[args[0]] else args[1] }
   "edit" -> {
    events.add("edit")
    val pending = linkedMapOf<String,String?>()
    lateinit var editor: SharedPreferences.Editor
    editor = Proxy.newProxyInstance(SharedPreferences.Editor::class.java.classLoader, arrayOf(SharedPreferences.Editor::class.java)) { _, m, a ->
     when(m.name) {
      "putString" -> { events.add("put:"+a!![0]); if(failWrite) throw IllegalStateException("write"); pending[a[0] as String]=a[1] as String?; editor }
      "apply" -> { events.add("apply"); values.putAll(pending); null }
      else -> error(m.name)
     }
    } as SharedPreferences.Editor
    editor
   }
   else -> error(method.name)
  }
 } as SharedPreferences
}

private fun record191(i:Int) = ChannelRecord().also {
 it.n="n$i";it.u="u${i%7}";it.g="g${i%3}";it.l="logo$i";it.id=if(i%4==0) "" else "id${i%9}";it.pid="root";it.isF="f";it.streamType="movie";it.streamId="stream$i";it.desc="desc";it.rating="4";it.year="2026";it.movieId="m";it.seasonId="s";it.cmd="cmd";it.order=99;it.isDeleted=true;it.resumePos=45;it.added="added";it.categoryId="cat";it.portalType="vod"
}
private fun json191(x:Any?)=Gson().toJson(x)
private fun outcome191(f:()->Unit):String = try { f(); "ok" } catch(e:Throwable) { e.javaClass.name }

class PersonalLibraryIntegrated191Test {
 private class Rig {
  val settings=MemoryPreferences191();val fav=MemoryPreferences191()
  lateinit var repo:PersonalLibraryPreferences191<ChannelRecord>
  val library=PersonalLibrary191({ChannelRecord()},{repo.saveFavs()},{repo.saveWatchHistory()},{123456789L})
  val oldSettings=MemoryPreferences191();val oldFav=MemoryPreferences191()
  val old=FrozenPersonalLibrary191(oldSettings.pref,oldFav.pref)
  init { repo=PersonalLibraryPreferences191(library, SharedPreferencesPersonalLibraryStore191({settings.pref},{fav.pref},object:TypeToken<List<ChannelRecord>>(){}.type)) }
  fun check() {
   assertEquals(json191(old.favList),json191(library.favList));assertEquals(json191(old.watchHistory),json191(library.watchHistory));assertEquals(json191(old.deletedItems),json191(library.deletedItems));assertEquals(old.deletedGroups,library.deletedGroups)
   assertEquals(oldSettings.values,settings.values);assertEquals(oldFav.values,fav.values);assertEquals(oldSettings.events,settings.events);assertEquals(oldFav.events,fav.events)
  }
 }
 @Test fun mixedFavouriteHistorySequencesMatchFrozenImplementation() {
  for(seed in 0..15) {
   val r=Rig();val random=java.util.Random(seed.toLong())
   repeat(180) {
    val c=record191(random.nextInt(125))
    if(random.nextBoolean())assertEquals(r.old.toggleFavFor(c),r.library.toggleFavFor(c)) else {r.old.addToWatchHistory(c);r.library.addToWatchHistory(c)}
    assertEquals(r.old.favKey(c),r.library.favKey(c));assertEquals(r.old.isFav(c),r.library.isFav(c));r.check()
   }
  }
 }
 @Test fun historyCapReplacementAndCopyFieldsAreUnchanged() {
  val r=Rig();val oldList=r.old.watchHistory;val newList=r.library.watchHistory
  repeat(120) { val c=record191(it).also{it.u="unique$it"};r.old.addToWatchHistory(c);r.library.addToWatchHistory(c) }
  r.check();assertEquals(100,r.library.watchHistory.size);assertNotSame(newList,r.library.watchHistory);assertNotSame(oldList,r.old.watchHistory)
  val c=r.library.watchHistory[0];assertEquals(0,c.order);assertEquals(0L,c.resumePos);assertFalse(c.isDeleted);assertEquals("",c.categoryId)
 }
 @Test fun identityFallbacksEmptyKeysAndDuplicatesRemainLegacy() {
  val r=Rig()
  for(c in listOf(ChannelRecord(),ChannelRecord().also{it.u="u"},ChannelRecord().also{it.n="n"},ChannelRecord().also{it.id="id"})) {
   repeat(3){assertEquals(r.old.toggleFavFor(c),r.library.toggleFavFor(c));assertEquals(r.old.isFav(c),r.library.isFav(c));r.check()}
  }
 }
 @Test fun preferencesValidNullAndMalformedJsonHaveSameBoundaries() {
  for(raw in listOf("[]","null","", "{broken",json191(listOf(record191(1))),"[null]")) for(which in 0..2) {
   val r=Rig();val key=if(which==0)"f" else if(which==1)"watch_history" else "deleted_items"
   val a=if(which==0)r.fav else r.settings;val b=if(which==0)r.oldFav else r.oldSettings;a.values[key]=raw;b.values[key]=raw
   assertEquals(outcome191{when(which){0->r.old.loadFavs();1->r.old.loadWatchHistory();else->r.old.loadDeletedItems()}},outcome191{when(which){0->r.repo.loadFavs();1->r.repo.loadWatchHistory();else->r.repo.loadDeletedItems()}});r.check()
  }
 }
 @Test fun explicitNullPreferenceValuesRetainLegacyParsingFailures() {
  for(which in 1..3) {
   val r=Rig();val key=when(which){1->"watch_history";2->"deleted_items";else->"deleted_groups"}
   r.settings.values[key]=null;r.oldSettings.values[key]=null
   assertEquals(outcome191{when(which){1->r.old.loadWatchHistory();else->r.old.loadDeletedItems()}},outcome191{when(which){1->r.repo.loadWatchHistory();else->r.repo.loadDeletedItems()}})
   r.check()
  }
 }
 @Test fun groupedHiddenWriteIsOneEditorApplyAndPartialReadIsRetained() {
  val r=Rig();r.library.deletedItems.add(record191(1));r.old.deletedItems.add(record191(1));r.library.deletedGroups.add("g");r.old.deletedGroups.add("g")
  r.old.saveDeletedItems();r.repo.saveDeletedItems();r.check();assertEquals(listOf("edit","put:deleted_items","put:deleted_groups","apply"),r.settings.events)
  r.settings.values["deleted_groups"]="broken";r.oldSettings.values["deleted_groups"]="broken"
  assertEquals(outcome191{r.old.loadDeletedItems()},outcome191{r.repo.loadDeletedItems()});r.check()
 }
 @Test fun failedPersistenceStillLeavesOriginalMutation() {
  for(history in listOf(false,true)) {
   val r=Rig();r.fav.failWrite=true;r.oldFav.failWrite=true;r.settings.failWrite=true;r.oldSettings.failWrite=true;val c=record191(1)
   assertEquals(outcome191{if(history)r.old.addToWatchHistory(c)else r.old.toggleFavFor(c)},outcome191{if(history)r.library.addToWatchHistory(c)else r.library.toggleFavFor(c)});r.check()
  }
 }
 @Test fun preferencesSupplierIsLazyAndUsesCurrentStore() {
  val r=Rig();var calls=0;var current=r.settings.pref
  val store=SharedPreferencesPersonalLibraryStore191<ChannelRecord>({calls++;current},{calls++;current},object:TypeToken<List<ChannelRecord>>(){}.type)
  val repo=PersonalLibraryPreferences191(r.library,store)
  assertEquals(0,calls);repo.saveWatchHistory();assertEquals(1,calls);current=r.oldSettings.pref;repo.saveWatchHistory();assertEquals(2,calls);assertEquals(r.settings.values,r.oldSettings.values)
 }
 @Test fun hidingAndRestoringKeepReferencesDuplicatesAndModeTargets() {
  val r=Rig();val a=record191(1).also{it.isDeleted=false};val b=record191(2).also{it.isDeleted=false};val database=arrayListOf(a,b);val map=linkedMapOf("g1" to mutableListOf(a,a),"g2" to mutableListOf(b))
  r.library.deletedItems.add(a);r.library.hideGroupSnapshot("g1"){map};assertEquals(1,r.library.deletedItems.size);assertTrue(a.isDeleted)
  a.isDeleted=false;r.library.hideGroup("g1"){map};assertEquals(2,r.library.deletedItems.size)
  assertEquals(2,r.library.restoreGroup("g1"){database});assertTrue(r.library.deletedItems.isEmpty());assertFalse(a.isDeleted);assertTrue(r.library.deletedGroups.isEmpty())
  r.library.hideItem(b);r.library.restoreItem(b,{database},{"movie"},{map});assertSame(b,database.last());assertSame(b,map["g2"]!!.last());assertFalse(b.isDeleted)
  r.library.hideItem(a);r.library.deletedGroups.add("g1");r.library.restoreAll{database};assertFalse(a.isDeleted);assertTrue(r.library.deletedItems.isEmpty());assertTrue(r.library.deletedGroups.isEmpty())
 }
 @Test fun restorationHasSamePartialMutationOnSnapshotFailure() {
  val r=Rig();val c=record191(1);r.library.deletedItems.add(c);r.library.deletedGroups.add(c.g)
  assertEquals(IllegalStateException::class.java.name,outcome191{r.library.restoreGroup(c.g){throw IllegalStateException()}})
  assertFalse(c.isDeleted);assertTrue(r.library.deletedItems.isEmpty());assertTrue(r.library.deletedGroups.isEmpty());assertNull(r.library.restoreGroup(""){error("must not read")})
 }
 @Test fun separateScreensDoNotShareLibrary() {val a=Rig();val b=Rig();a.library.toggleFavFor(record191(1));assertTrue(b.library.favList.isEmpty());assertTrue(b.fav.values.isEmpty())}
}

private class FrozenPersonalLibrary191(private val settingsPref: SharedPreferences, private val favPref: SharedPreferences) {
var favList: MutableList<ChannelRecord> = ArrayList()
var watchHistory: MutableList<ChannelRecord> = ArrayList()
var deletedItems: MutableList<ChannelRecord> = ArrayList()
var deletedGroups: MutableList<String> = ArrayList()
fun addToWatchHistory(c: ChannelRecord) { if (c == null || c.u == null) return; for (i in (watchHistory.size-1) downTo 0) if (watchHistory.get(i).u != null && watchHistory.get(i).u.equals(c.u)) watchHistory.removeAt(i); var copy: ChannelRecord = ChannelRecord(); copy.n = c.n; copy.u = c.u; copy.g = c.g; copy.l = c.l; copy.id = c.id; copy.pid = c.pid; copy.isF = c.isF; copy.streamType = c.streamType; copy.streamId = c.streamId; copy.desc = c.desc; copy.rating = c.rating; copy.year = c.year; copy.movieId = c.movieId; copy.seasonId = c.seasonId; copy.cmd = c.cmd; copy.watchedAt = 123456789L; watchHistory.add(0, copy); if (watchHistory.size > 100) watchHistory = ArrayList(watchHistory.subList(0, 100)); saveWatchHistory(); }

fun favKey(c: ChannelRecord): String { if (c == null) return       ""      ; if (c.id != null && !c.id.isEmpty()) return c.id; if (c.u != null && !c.u.isEmpty()) return       "u:"       + c.u; if (c.n != null) return       "n:"       + c.n; return       ""      ; }

fun isFav(c: ChannelRecord): Boolean { var k: String = favKey(c); if (k.isEmpty()) return false; for (f in favList) if (k.equals(favKey(f))) return true; return false; }

fun toggleFavFor(c: ChannelRecord): Boolean { if (c == null) return false; var added: Boolean = false; var k: String = favKey(c); var idx: Int = -1; for (i in 0 until favList.size) if (k.equals(favKey(favList.get(i)))) { idx = i; break; }; if (idx != -1) { favList.removeAt(idx); added = false; } else { var copy: ChannelRecord = ChannelRecord(); copy.n = c.n; copy.u =(if (c.u != null) c.u else     ""    ); copy.g = c.g; copy.l = c.l; copy.id = c.id; copy.pid = c.pid; copy.isF = c.isF; copy.streamType = c.streamType; copy.streamId = c.streamId; copy.desc = c.desc; copy.rating = c.rating; copy.year = c.year; copy.movieId = c.movieId; copy.seasonId = c.seasonId; copy.cmd = c.cmd; favList.add(copy); added = true; }; saveFavs(); return added; }

fun loadFavs() { var j: String = favPref.getString("f", "[]")!!; favList = Gson().fromJson(j, object : TypeToken<List<ChannelRecord>>() {}.getType()); if (favList == null) favList = ArrayList(); }

fun loadWatchHistory() { var j: String? = settingsPref.getString(      "watch_history"      ,       "[]"      ) ?:     ""    ; watchHistory = Gson().fromJson(j, object : TypeToken<List<ChannelRecord>>() {}.getType()); if (watchHistory == null) watchHistory = ArrayList(); }

fun saveFavs() { favPref.edit().putString(      "f"      , Gson().toJson(favList)).apply(); }

fun saveWatchHistory() { settingsPref.edit().putString(      "watch_history"      , Gson().toJson(watchHistory)).apply(); }

fun loadDeletedItems() { var json: String? = settingsPref.getString(      "deleted_items"      ,       "[]"      ) ?:     ""    ; deletedItems = Gson().fromJson(json, object : TypeToken<List<ChannelRecord>>() {}.getType()); if (deletedItems == null) deletedItems = ArrayList(); var groupsJson: String? = settingsPref.getString(      "deleted_groups"      ,       "[]"      ) ?:     ""    ; deletedGroups = Gson().fromJson(groupsJson, object : TypeToken<List<String>>() {}.getType()); if (deletedGroups == null) deletedGroups = ArrayList(); }

fun saveDeletedItems() { settingsPref.edit().putString(      "deleted_items"      , Gson().toJson(deletedItems)).putString(      "deleted_groups"      , Gson().toJson(deletedGroups)).apply(); }

}
