package com.rabie.tv2.domain.catalogue

import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.account.*
class CatalogueRefreshState191Test {
    private class Frozen {
        var active=false;var provider=false;var server="";var generation=0
        var rollback:(()->Unit)?=null;var commit:(()->Unit)?=null
        val expected=hashSetOf<String>();val done=hashSetOf<String>()
        fun valid(captured:Int,current:()->String,finishing:()->Boolean)=active && captured==generation && current()==server && !finishing()
        fun record(part:String,delivered:()->Boolean,data:()->Boolean,finish:(Boolean)->Unit) {
            if(part.isNotEmpty()) {
                if(!delivered())finish(false)
                else {done.add(part);if(done.containsAll(expected))finish(data())}
            }
        }
        fun finish(success:Boolean,current:()->String,clear:()->Unit,trace:(String)->Unit,ok:()->Unit,bad:((()->Unit)?)->Unit) {
            if(!active)return
            val same=server==current()
            active=false;provider=false;generation++
            val saved=rollback;rollback=null
            val panel=commit;commit=null
            if(!same){clear();return}
            trace(if(success)"network_success" else "network_failed_rollback")
            if(success){panel?.invoke();ok()}else bad(saved)
        }
    }
    private class Item191(var name:String)
    private class SnapshotFixture191(val actual:Boolean,val fault:Int=0,val fatal:Boolean=false) {
        val events=mutableListOf<String>();var steps=0;var restoring=false
        val item=Item191("original")
        fun step(name:String){events.add(name);steps++;if(steps==fault){if(fatal)throw AssertionError(name)else throw IllegalStateException(name)}}
        inner class Rows(val label:String):ArrayList<Item191>() {
            override fun clear(){if(restoring){assertTrue(Thread.holdsLock(this));step("clear:$label")};super.clear()}
            override fun addAll(elements:Collection<Item191>):Boolean {if(restoring){assertTrue(Thread.holdsLock(this));step("append:$label")};return super.addAll(elements)}
        }
        inner class Groups(val label:String):LinkedHashMap<String,MutableList<Item191>>() {
            override fun clear(){if(restoring){assertTrue(Thread.holdsLock(this));step("clear:$label")};super.clear()}
            override fun put(key:String,value:MutableList<Item191>):MutableList<Item191>? {if(restoring){assertTrue(Thread.holdsLock(this));step("put:$label:$key");assertTrue(value is ArrayList<*>)};return super.put(key,value)}
        }
        inner class Auxiliary(val label:String):LinkedHashMap<String,Item191>() {
            override fun clear(){if(restoring){assertTrue(Thread.holdsLock(this));step("clear:$label")};super.clear()}
            override fun putAll(from:Map<out String,Item191>){if(restoring){assertTrue(Thread.holdsLock(this));step("putAll:$label")};super.putAll(from)}
        }
        var database=Rows("database").apply{add(item)}
        var live=Groups("live").apply{put("l",arrayListOf(item))}
        var movie=Groups("movie").apply{put("m",arrayListOf(item))}
        var series=Groups("series").apply{put("s",arrayListOf(item))}
        val originalAux=(0..2).map{Auxiliary("aux$it").apply{put("original",item)}}
        var aux=originalAux.toList()
        val owner=CatalogueRefreshState191()
        fun db():MutableList<Item191>{step("database-ref");return database}
        fun l():MutableMap<String,MutableList<Item191>>{step("live-ref");return live}
        fun m():MutableMap<String,MutableList<Item191>>{step("movie-ref");return movie}
        fun s():MutableMap<String,MutableList<Item191>>{step("series-ref");return series}
        fun snapshotDb():List<Item191>{step("snapshot-database");return synchronized(database){database.toList()}}
        fun snapshotGroups(map:Map<String,MutableList<Item191>>):Map<String,List<Item191>> {
            step("snapshot:"+(map as Groups).label)
            return synchronized(map){map.mapValues{(_,v)->synchronized(v){v.toList()}}}
        }
        fun maps():List<()->Unit> = aux.map{map->
            step("capture:"+map.label)
            if(actual)owner.snapshotMap191(map)else {
                val copy=synchronized(map){LinkedHashMap(map)}
                val restore:()->Unit={synchronized(map){map.clear();map.putAll(copy)}};restore
            }
        }
        fun capture():()->Unit {
            if(actual)return owner.captureCatalogue191(::db,::snapshotDb,::l,::m,::s,::snapshotGroups,::maps)
            val oldDatabase=snapshotDb()
            val oldLive=snapshotGroups(l());val oldMovie=snapshotGroups(m());val oldSeries=snapshotGroups(s())
            val restores=maps()
            return {
                synchronized(db()){db().clear();db().addAll(oldDatabase)}
                synchronized(l()){l().clear();for((k,v)in oldLive)l()[k]=ArrayList(v)}
                synchronized(m()){m().clear();for((k,v)in oldMovie)m()[k]=ArrayList(v)}
                synchronized(s()){s().clear();for((k,v)in oldSeries)s()[k]=ArrayList(v)}
                restores.forEach{it()}
            }
        }
        fun result(reassign:Boolean,empty:Boolean):List<Any?> {
            if(empty){database.clear();live.clear();movie.clear();series.clear();aux.forEach{it.clear()}}
            val result=runCatching {
                val undo=capture()
                item.name="edited-after-capture"
                database.add(Item191("late"));live["late"]=arrayListOf(Item191("late"))
                aux.forEach{it["late"]=Item191("late")}
                if(reassign){database=Rows("newDatabase").apply{add(Item191("new"))};live=Groups("newLive");movie=Groups("newMovie");series=Groups("newSeries")
                    aux=(0..2).map{Auxiliary("newAux$it").apply{put("new",Item191("new"))}}}
                restoring=true;undo()
            }
            fun groups(map:Groups)=map.mapValues{it.value.map{v->v.name}}
            return listOf(events.toList(),database.map{it.name},groups(live),groups(movie),groups(series),
                aux.map{it.mapValues{entry->entry.value.name}},originalAux.map{it.mapValues{entry->entry.value.name}},
                result.exceptionOrNull()?.javaClass?.name,result.exceptionOrNull()?.message)
        }
    }
    @Test fun catalogueRollbackSnapshotsKeepOrderShallowItemsCurrentCollectionsAndFailurePrefixes() {
        for(fault in 0..65)for(fatal in listOf(false,true))for(reassign in listOf(false,true))for(empty in listOf(false,true)) {
            assertEquals(SnapshotFixture191(false,fault,fatal).result(reassign,empty),SnapshotFixture191(true,fault,fatal).result(reassign,empty))
        }
    }
    @Test fun catalogueRollbackUsesFreshRowListsButCapturedAuxiliaryMapReferences() {
        val f=SnapshotFixture191(true)
        val oldLive=f.live;val oldRows=f.live["l"]!!;val undo=f.capture()
        f.item.name="shared-item-mutated"
        f.database=f.Rows("replacementDb");f.live=f.Groups("replacementLive");f.movie=f.Groups("replacementMovie");f.series=f.Groups("replacementSeries")
        f.aux=listOf(f.Auxiliary("replacementAux"))
        f.originalAux[0]["late"]=Item191("late")
        f.restoring=true;undo()
        assertEquals(listOf("shared-item-mutated"),f.database.map{it.name})
        assertTrue(f.live["l"] is ArrayList<*>);assertNotSame(oldRows,f.live["l"]);assertNotSame(oldLive,f.live)
        assertSame(f.item,f.live["l"]!![0]);assertFalse(f.originalAux[0].containsKey("late"));assertTrue(f.aux[0].isEmpty())
    }
    @Test fun failedCatalogueCaptureDoesNotReplaceExistingRollbackOrRunRestoration() {
        val state=CatalogueRefreshState191();var called=0;val previous:()->Unit={called++;Unit};state.rollback=previous
        val thrown=IllegalStateException("capture maps")
        val result=runCatching {
            state.rollback=state.captureCatalogue191({arrayListOf<String>()},{emptyList()},
                {linkedMapOf()},{linkedMapOf()},{linkedMapOf()},{emptyMap()},{throw thrown})
        }
        assertSame(thrown,result.exceptionOrNull());assertSame(previous,state.rollback);assertEquals(0,called)
    }
    @Test fun rollbackTransactionPreservesEveryCaptureAndRestoreFailureBoundary() {
        // Differential original local transaction vs owner: capture/undo failures and reentry.
        for (failure in -1..16) for (repeat in listOf(false, true)) {
            fun run(owner: Boolean): List<String> {
                val state = CatalogueRefreshState191()
                val events = arrayListOf<String>(); var step = 0; var source = 0
                fun effect(name: String) { events.add(name); if (step++ == failure) throw AssertionError("fault") }
                state.rollback = { events.add("previous") }
                val servers = arrayListOf("original")
                fun readServers(): MutableList<String> { effect("readServers"); return servers }
                fun active(): String { effect("active"); return "s" + source++ }
                fun read(key: String): Long { effect("read:" + key); return Long.MAX_VALUE }
                fun capture(name: String): () -> Unit { effect("capture:" + name); return { effect("undo:" + name) } }
                fun save(value: MutableList<String>) { effect("save:" + value.joinToString()); check(value === servers) }
                fun times(a: String, b: Long, c: String, d: Long) { effect("times:$a:$b:$c:$d"); check(state.rollback != null) }
                try {
                    val epoch = if (owner) state.captureRollback191(::readServers, ::active, ::read,
                        { capture("session") }, { capture("xtream") }, { capture("catalogue") }, ::save, ::times)
                    else {
                        val oldServers = readServers()
                        val pageKey = "stalker_page_epoch_" + active(); val pageTime = read(pageKey)
                        val indexKey = "stalker_index_time_" + active(); val indexTime = read(indexKey)
                        val session = capture("session"); val xtream = capture("xtream"); val catalogue = capture("catalogue")
                        state.rollback = { catalogue(); save(oldServers); times(pageKey, pageTime, indexKey, indexTime); session(); xtream() }
                        Pair(pageKey, pageTime)
                    }
                    events.add("epoch:" + epoch.first + ":" + (epoch.second + 1L))
                } catch (_: AssertionError) { events.add("capture_failed") }
                servers.add("mutated")
                try { state.rollback!!.invoke() } catch (_: AssertionError) { events.add("undo_failed") }
                if (repeat) try { state.rollback!!.invoke() } catch (_: AssertionError) { events.add("repeat_failed") }
                return events
            }
            org.junit.Assert.assertEquals("failure=$failure repeat=$repeat", run(false), run(true))
        }
    }

    @Test fun defaultsCallbacksAndCollectionIdentityArePerOwner() {
        val a=CatalogueRefreshState191();val b=CatalogueRefreshState191()
        assertFalse(a.active);assertFalse(a.providerStarted);assertEquals("",a.server);assertEquals(0,a.generation)
        assertNull(a.rollback);assertNull(a.panelCommit);assertTrue(a.expected.isEmpty());assertTrue(a.done.isEmpty())
        assertNotSame(a.expected,b.expected);assertNotSame(a.done,b.done)
        val callback={Unit};a.rollback=callback;a.panelCommit=callback
        assertSame(callback,a.rollback);assertSame(callback,a.panelCommit)
        a.expected.add("live");a.done.add("movie");assertTrue(b.expected.isEmpty());assertTrue(b.done.isEmpty())
        val expected=a.expected;val done=a.done;a.active=true
        a.finish191(true,{""},{fail("wrong source")},{},{},{fail("failure")})
        assertSame(expected,a.expected);assertSame(done,a.done)
        assertEquals(setOf("live"),a.expected);assertEquals(setOf("movie"),a.done)
    }
    @Test fun finishKeepsOriginalClearOrderSourceMismatchAndEveryFailureBoundary() {
        for(active in listOf(false,true))for(success in listOf(false,true))for(same in listOf(false,true))
        for(fatal in listOf(false,true))for(mutate in listOf(false,true))for(fault in 0..9) {
            fun run(actual:Boolean):List<Any?> {
                val now=CatalogueRefreshState191();val old=Frozen();val events=mutableListOf<String>();var steps=0
                now.active=active;old.active=active;now.providerStarted=true;old.provider=true
                now.server="source";old.server="source";now.generation=Int.MAX_VALUE;old.generation=Int.MAX_VALUE
                fun state():List<Any?> = if(actual)listOf(now.active,now.providerStarted,now.server,now.generation,now.rollback==null,now.panelCommit==null)
                    else listOf(old.active,old.provider,old.server,old.generation,old.rollback==null,old.commit==null)
                fun step(name:String){events.add(name+":"+state());steps++;if(steps==fault){if(fatal)throw AssertionError(name)else throw IllegalStateException(name)}}
                val rollback={step("rollback");Unit};val commit={step("commit");Unit}
                now.rollback=rollback;old.rollback=rollback;now.panelCommit=commit;old.commit=commit
                val current={step("source");if(mutate){now.server="changed";old.server="changed"};if(same)"source" else "other"}
                val clear={step("clearView");Unit};val trace={event:String->step(event)}
                val ok={step("loaded/watchdog");step("save");step("restoreView");step("successNotice")}
                val bad={saved:(()->Unit)?->step("cancel");step("incrementM3u");saved?.invoke();step("loaded/watchdog");step("hide");step("restoreView");step("failureNotice")}
                val result=runCatching {if(actual)now.finish191(success,current,clear,trace,ok,bad)else old.finish(success,current,clear,trace,ok,bad)}
                return listOf(events.toList(),state(),result.exceptionOrNull()?.javaClass?.name,result.exceptionOrNull()?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun validityKeepsShortCircuitLiveReadsAndOriginalNoDestroyedGate() {
        for(active in listOf(false,true))for(generation in listOf(0,1))for(server in listOf("source","other"))
        for(finishing in listOf(false,true))for(fault in 0..2)for(mutate in listOf(false,true)) {
            fun run(actual:Boolean):List<Any?> {
                val a=CatalogueRefreshState191();val b=Frozen();a.active=active;b.active=active
                a.server="source";b.server="source";a.generation=generation;b.generation=generation
                val events=mutableListOf<String>();var steps=0
                fun step(name:String){events.add(name);steps++;if(steps==fault)throw IllegalStateException(name)}
                val current={step("server");if(mutate){a.generation=9;b.generation=9};server}
                val isFinishing={step("finishing");finishing}
                val result=runCatching {if(actual)a.valid191(0,current,isFinishing)else b.valid(0,current,isFinishing)}
                return listOf(events,result.getOrNull(),result.exceptionOrNull()?.message,if(actual)a.generation else b.generation)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun partCompletionKeepsEmptyAndDuplicatePartsAndLazyDatabaseRead() {
        for(expected in listOf(emptySet(),setOf("live"),setOf("live","movie")))
        for(part in listOf("","live","movie"))for(delivered in listOf(false,true))for(data in listOf(false,true))for(fault in 0..3) {
            fun run(actual:Boolean):List<Any?> {
                val a=CatalogueRefreshState191();val b=Frozen();a.expected.addAll(expected);b.expected.addAll(expected)
                val events=mutableListOf<String>();var steps=0
                fun step(name:String){events.add(name);steps++;if(steps==fault)throw IllegalStateException(name)}
                val reply={step("delivered");delivered};val hasData={step("database");data};val finish={ok:Boolean->step("finish:$ok")}
                val result=runCatching {repeat(2){if(actual)a.recordPart191(part,reply,hasData,finish)else b.record(part,reply,hasData,finish)}}
                return listOf(events.toList(),if(actual)a.done.toSet()else b.done.toSet(),result.exceptionOrNull()?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun completionCapturesOldCallbacksClearsBeforeReentryAndKeepsNewCallbacks() {
        val state=CatalogueRefreshState191();state.active=true;state.server="source"
        var calls=0;val next={calls+=10};val oldRollback={calls+=100}
        state.rollback=oldRollback
        state.panelCommit={
            assertFalse(state.active);assertNull(state.rollback);assertNull(state.panelCommit)
            state.rollback=next;state.panelCommit=next
            state.finish191(false,{fail("inactive source read");""},{fail("clear")},{fail("trace")},{fail("success")},{fail("failed")})
            calls++
        }
        state.finish191(true,{"source"},{fail("clear")},{},{calls++},{fail("failed")})
        assertEquals(2,calls);assertSame(next,state.rollback);assertSame(next,state.panelCommit)
        assertEquals(1,state.generation)
    }
}
