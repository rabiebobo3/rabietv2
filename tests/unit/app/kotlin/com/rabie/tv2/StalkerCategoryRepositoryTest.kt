package com.rabie.tv2

import com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.Kind;
import com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.sources.StalkerContentCoordinator
import com.rabie.tv2.domain.sources.StalkerReconnectTopUp
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*
class StalkerCategoryRepositoryTest {
    private class Transport : TextRequestTransport {
        var url = ""
        lateinit var success: (String) -> Unit
        lateinit var failure: (String?) -> Unit
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            this.url = url; success = onSuccess; failure = onError
        }
    }
    private fun compare(json: String): Map<Kind, Map<String,String>> {
        val results = linkedMapOf<Kind, Map<String,String>>()
        val legacy = LegacyStalkerCategories()
        for (kind in Kind.values()) {
            val before = linkedMapOf("preserved" to "existing")
            val after = linkedMapOf("preserved" to "existing")
            when (kind) {
                Kind.LIVE -> legacy.live(json) { before }
                Kind.MOVIE -> legacy.movie(json) { before }
                Kind.SERIES -> legacy.series(json) { before }
            }
            StalkerCategoryRepository(Transport()).decode(json, kind) { after }
            val direct = linkedMapOf("preserved" to "existing")
            StalkerCategoryRepository.decodeResponse(json, kind) { direct }
            assertEquals(before.toList(), direct.toList())
            assertEquals(before.toList(), after.toList())
            results[kind] = after
        }
        return results
    }
    @Test fun directArrayAndArabicNamesMatchLegacy() {
        compare("""{"js":[{"id":"1","title":"عربي"},{"id":"2","category_name":"آخر"}]}""")
    }
    @Test fun dataEnvelopeAndPrecedenceMatchLegacy() {
        compare("""{"js":{"data":[{"id":"1","title":"data"}],"categories":[{"id":"2","title":"ignored"}]}}""")
    }
    @Test fun categoriesEnvelopeRetainsLiveDifference() {
        val result = compare("""{"js":{"categories":[{"id":"1","title":"One"}]}}""")
        assertFalse(result[Kind.LIVE]!!.containsKey("1")); assertTrue(result[Kind.MOVIE]!!.containsKey("1"))
    }
    @Test fun titleFieldPrecedenceRemainsDifferentForSeries() {
        val result = compare("""{"js":[{"id":"1","title":"title","category_name":"category"}]}""")
        assertEquals("title", result[Kind.MOVIE]!!["1"]); assertEquals("category", result[Kind.SERIES]!!["1"])
    }
    @Test fun missingTitlesKeepOriginalDefaults() {
        val result = compare("""{"js":[{"id":"1"}]}""")
        assertEquals("عام", result[Kind.LIVE]!!["1"])
        assertEquals("قسم", result[Kind.MOVIE]!!["1"])
        assertEquals("مسلسلات", result[Kind.SERIES]!!["1"])
    }
    @Test fun malformedMissingAndEmptyIdsKeepPartialResults() {
        for (json in listOf("bad", "{}", "{\"js\":null}", """{"js":[{"id":"1"},{},{"id":"3"}]}""", """{"js":[{"id":""}]}""")) compare(json)
    }
    @Test fun duplicateIdUpdateKeepsMapOrder() {
        compare("""{"js":[{"id":"1","title":"old"},{"id":"2"},{"id":"1","title":"new"}]}""")
    }
    @Test fun requestUrlsRetainLegacyActions() {
        for (kind in Kind.values()) {
            val transport = Transport(); StalkerCategoryRepository(transport).load("http://portal", kind, { linkedMapOf() }, {})
            val action = if (kind == Kind.LIVE) "get_genres" else "get_categories"
            assertEquals("http://portal/server/load.php?type=${kind.type}&action=$action&JsHttpRequest=1-xml", transport.url)
        }
    }
    @Test fun parseFailureStillCallsCompletionOnce() {
        val transport = Transport(); var completed = 0
        StalkerCategoryRepository(transport).load("h", Kind.MOVIE, { linkedMapOf() }, { completed++ })
        assertEquals(0, completed); transport.success("bad"); assertEquals(1, completed)
    }
    @Test fun networkFailureStillCallsCompletionWithoutMapAccess() {
        val transport = Transport(); var completed = 0
        StalkerCategoryRepository(transport).load("h", Kind.SERIES, { fail("No map access expected"); linkedMapOf() }, { completed++ })
        transport.failure("error"); assertEquals(1, completed)
    }
    @Test fun inFlightResponseUsesLatestTargetMap() {
        val transport = Transport(); val old = linkedMapOf<String,String>(); var current = old
        StalkerCategoryRepository(transport).load("h", Kind.LIVE, { current }, {})
        current = linkedMapOf(); transport.success("""{"js":[{"id":"1","title":"One"}]}""")
        assertTrue(old.isEmpty()); assertEquals("One", current["1"])
    }

    @Test fun directDecodePreservesNullNumericBooleanIdsAndPartialFailures() {
        for (id in listOf("null", "1", "true", "\"\"", "{}", "[]")) {
            compare("""{"js":[{"id":"first","title":"الأول"},{"id":$id,"title":"قائمة"},{"id":"last"}]}""")
        }
    }
    @Test fun directDecodeNeverAccessesTargetWhenLeaseIsRevoked() {
        for (kind in Kind.values()) {
            StalkerCategoryRepository.decodeResponse("""{"js":[{"id":"1"}]}""", kind,
                valid = { false }, target = { fail("Revoked source touched map"); linkedMapOf() })
        }
    }

    @Test fun actualCategoryEntryAdaptersKeepExactUrlsAndCompleteOnceOnEitherOutcome() {
        for (kind in Kind.values()) for (base in listOf("http://fixture", "http://fixture/", "http://fixture/portal.php")) {
            val screen = CategoryScreen191();var done=0
            fun request() {
                when(kind) {
                    Kind.LIVE -> screen.fetchStalkerGenres(base, Runnable { done++ })
                    Kind.MOVIE -> screen.loadStalkerMovieCategories(base, Runnable { done++ })
                    Kind.SERIES -> screen.loadStalkerSeriesCategories(base, Runnable { done++ })
                }
            }
            val action=if(kind==Kind.LIVE) "get_genres" else "get_categories"
            request()
            assertEquals(base+"/server/load.php?type="+kind.type+"&action="+action+"&JsHttpRequest=1-xml",screen.wire.url)
            assertEquals(0,done)
            screen.wire.success("""{"js":[{"id":"1","title":"قسم"}]}""")
            assertEquals(1,done)
            val map=when(kind) { Kind.LIVE->screen.stalkerGenres;Kind.MOVIE->screen.stalkerMovieCategories;Kind.SERIES->screen.stalkerSeriesCategories }
            assertEquals("قسم",map["1"])
            request();screen.wire.success("bad-json");assertEquals(2,done)
            assertEquals("قسم",map["1"])
            request();screen.wire.failure("network failure");assertEquals(3,done)
            assertEquals("قسم",map["1"])
        }
    }
    @Test fun actualContentAdapterMatchesFrozen191RequestsCountersUiAndExceptions() {
        for(silent in listOf(false,true)) for(queued in listOf(false,true))
            for(items in listOf(0,2)) for(groups in listOf(0,1)) for(loaded in listOf(false,true))
            for(label in listOf(false,true)) for(failure in listOf(null,"save","mode","loading","stage","clean","empty","failover","genres","live","movies","series","post","later","ui")) {
                fun screen()=ContentScreen191(silent,queued,failure).apply {
                    loadedThisSession=loaded;isInit_catLoadLabel=label
                    if(items>0)live["Live"]=MutableList(items){it}
                    if(groups>0) {stalkerMovieCategories["m"]="Movie";stalkerSeriesCategories["s"]="Series"}
                }
                val before=screen();val after=screen()
                fun compare(a:()->Unit,b:()->Unit) {
                    val x=runCatching(a);val y=runCatching(b)
                    assertEquals(x.exceptionOrNull()?.javaClass,y.exceptionOrNull()?.javaClass)
                    assertEquals(before.snapshot(),after.snapshot())
                }
                compare({before.frozenContent191("http://fixture/","mac")},{after.actualContent191("http://fixture/","mac")})
                var steps=0
                while(before.pending()||after.pending()) {
                    assertTrue(++steps<20)
                    compare({before.tick()},{after.tick()})
                }
            }
    }
    @Test fun contentAdapterReadsCurrentSharedCounterAndSilentFlagAtQueuedCompletion() {
        val before=ContentScreen191(false,true,null);val after=ContentScreen191(false,true,null)
        before.frozenContent191("base","mac");after.actualContent191("base","mac")
        repeat(2) {before.tick();after.tick()}
        // Live response has queued completion; reset fields before it runs, as191 permits.
        before.loadingCounter.set(1);after.loadingCounter.set(1)
        before.failoverSilent=true;after.failoverSilent=true
        var steps=0
        while(before.pending()||after.pending()) {
            assertTrue(++steps<20)
            val a=runCatching {before.tick()};val b=runCatching {after.tick()}
            assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
            assertEquals(before.snapshot(),after.snapshot())
        }
    }

    @Test fun actualReconnectTopUpMatchesFrozen191RequestsUiAndFailureBoundaries() {
        for(mode in listOf("live","movie","series")) for(queued in listOf(false,true))
            for(empty in listOf(false,true)) for(rv in listOf(false,true)) for(adapter in listOf(false,true))
            for(sync in listOf(false,true)) for(failure in listOf(null,"clear","movies","series","ui","save","rebuildMode")) {
                fun screen()=ContentScreen191(false,queued,failure).apply {
                    currentMode=mode;isInit_rvG=rv;isInit_groupAdapter=adapter;synchronousRequests=sync
                    if(!empty)groupAdapter.groups.add("existing")
                }
                val old=screen();val now=screen()
                fun compare(a:()->Unit,b:()->Unit) {
                    val x=runCatching(a);val y=runCatching(b)
                    assertEquals(x.exceptionOrNull()?.javaClass,y.exceptionOrNull()?.javaClass)
                    assertEquals(old.snapshot(),now.snapshot());assertEquals(old.rebuildPending,now.rebuildPending)
                }
                compare({old.frozenTopUp191()},{now.actualTopUp191()})
                var steps=0
                while(old.pending()||now.pending()) {
                    assertTrue(++steps<10)
                    compare({old.tick()},{now.tick()})
                }
            }
    }
    @Test fun reconnectTopUpKeepsLateBaseReadsAndQueuedUiStateReads() {
        val old=ContentScreen191(false,false,null).apply {
            currentMode="movie";synchronousRequests=true;modeUrlChange="changed"
        }
        val now=ContentScreen191(false,false,null).apply {
            currentMode="movie";synchronousRequests=true;modeUrlChange="changed"
        }
        old.frozenTopUp191();now.actualTopUp191()
        assertEquals(old.snapshot(),now.snapshot())
        assertTrue(now.events.contains("movies:original"));assertTrue(now.events.contains("series:changed"))
        val before=ContentScreen191(false,true,null);val after=ContentScreen191(false,true,null)
        before.frozenTopUp191();after.actualTopUp191()
        before.tick();after.tick() // movie callback queues UI
        before.currentMode="series";after.currentMode="series"
        while(before.pending()||after.pending()) {
            before.tick();after.tick();assertEquals(before.snapshot(),after.snapshot())
            assertEquals(before.rebuildPending,after.rebuildPending)
        }
        assertTrue(after.rebuildPending)
    }

}

internal class CategoryScreen191 {
    val stalkerGenres=linkedMapOf<String,String>()
    val stalkerMovieCategories=linkedMapOf<String,String>()
    val stalkerSeriesCategories=linkedMapOf<String,String>()
    val wire=CategoryWire191()
}
internal class CategoryWire191 : TextRequestTransport {
    var url=""
    lateinit var success:(String)->Unit
    lateinit var failure:(String?)->Unit
    override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
        this.url=url;success=onSuccess;failure=onError
    }
}
private fun CategoryScreen191.legacyStalkerText191():TextRequestTransport=wire
internal fun CategoryScreen191.fetchStalkerGenres(basePath: String, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=itv&action=get_genres&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.decodeResponse(response, com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.Kind.LIVE) { stalkerGenres }; onComplete.run(); }, { error ->  onComplete.run() }) }

internal fun CategoryScreen191.loadStalkerMovieCategories(basePath: String?, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=vod&action=get_categories&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.decodeResponse(response, com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.Kind.MOVIE) { stalkerMovieCategories }; onComplete.run(); }, { error ->  onComplete.run() }) }

internal fun CategoryScreen191.loadStalkerSeriesCategories(basePath: String?, onComplete: Runnable) { var url: String = basePath +       "/server/load.php?type=series&action=get_categories&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.decodeResponse(response, com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.Kind.SERIES) { stalkerSeriesCategories }; onComplete.run(); }, { error ->  onComplete.run() }) }

internal class ContentScreen191(var failoverSilent:Boolean,val queueUi:Boolean,val fail:String?) {
    val events=mutableListOf<String>();val requests=linkedMapOf<String,Runnable>()
    val ui=mutableListOf<Runnable>();val posted=mutableListOf<()->Unit>()
    var stalkerBasePath="original";var currentMode="live";var rebuildPending=false
    var isInit_rvG=true;var isInit_groupAdapter=true;var synchronousRequests=false
    var modeUrlChange:String?=null
    val groupAdapter=object:ContentGroup191 {override val groups=mutableListOf<String>()}
    fun clearLinkCache() {event("clear")}
    fun setMode(mode:String) {event("rebuildMode:"+mode);modeUrlChange?.let {stalkerBasePath=it}}
    val loadingCounter=AtomicInteger(0);var loadedThisSession=false
    val stalkerSessionState=com.rabie.tv2.domain.sources.StalkerSessionState191().apply {pendingContent=loadingCounter}
    val live=linkedMapOf<String,MutableList<Int>>()
    val stalkerMovieCategories=linkedMapOf<String,String>();val stalkerSeriesCategories=linkedMapOf<String,String>()
    var isInit_catLoadLabel=true
    fun event(name:String) {events.add(name);if(name.substringBefore(':')==fail) throw IllegalStateException(name)}
    val catLoadLabel=object:ContentLabel191 {override fun setText(text:String) {event("stage:"+text)}}
    val handler=object:ContentHandler191 {
        override fun post(action:()->Unit) {event("post");posted.add(action)}
        override fun postDelayed(action:()->Unit,delay:Long) {event("later:"+delay);posted.add(action)}
    }
    fun runOnUiThread(action:Runnable) {event("ui");if(queueUi)ui.add(action) else action.run()}
    private fun request(kind:String,base:String,done:Runnable) {event(kind+":"+base);if(synchronousRequests)done.run() else requests[kind]=done}
    fun fetchStalkerGenres(base:String,done:Runnable)=request("genres",base,done)
    fun fetchStalkerLive(base:String,done:Runnable)=request("live",base,done)
    fun loadStalkerMovieCategories(base:String,done:Runnable)=request("movies",base,done)
    fun loadStalkerSeriesCategories(base:String,done:Runnable)=request("series",base,done)
    fun showLoading(visible:Boolean) {event("loading:"+visible)}
    fun saveSmartCache() {event("save")}
    fun cleanAllNames() {event("clean")}
    fun setModeAfterLoad() {event("mode")}
    fun emptyNotice191() {event("empty")}
    fun failoverNext(message:String) {event("failover:"+message)}
    fun catalogueSnapshot136(source:Map<String,MutableList<Int>>)=LinkedHashMap(source)
    fun tick() {
        when {
            requests.isNotEmpty()->{val key=requests.keys.first();requests.remove(key)!!.run()}
            ui.isNotEmpty()->ui.removeAt(0).run()
            posted.isNotEmpty()->posted.removeAt(0)()
        }
    }
    fun pending()=requests.isNotEmpty()||ui.isNotEmpty()||posted.isNotEmpty()
    fun snapshot():List<Any> = listOf(events.toList(),loadingCounter.get(),loadedThisSession,
        requests.keys.toList(),ui.size,posted.size)
}
internal interface ContentLabel191 {fun setText(text:String)}
internal interface ContentHandler191 {fun post(action:()->Unit);fun postDelayed(action:()->Unit,delay:Long)}
internal fun ContentScreen191.actualContent191(basePath: String, mac: String) {
    val names = arrayOf("جاري تحميل القنوات...", "جاري تحميل الأفلام...", "جاري تحميل المسلسلات...")
    val port = object : com.rabie.tv2.domain.sources.StalkerContentCoordinator.Port {
        override val silent: Boolean get() = failoverSilent
        override var loaded: Boolean
            get() = loadedThisSession
            set(value) { loadedThisSession = value }
        override fun setPending(count: Int) { stalkerSessionState.pendingContent.set(count) }
        override fun decrementPending(): Int = stalkerSessionState.pendingContent.decrementAndGet()
        override fun genres(base: String, done: () -> Unit) { fetchStalkerGenres(base, Runnable { done() }) }
        override fun live(base: String, done: () -> Unit) { fetchStalkerLive(base, Runnable { done() }) }
        override fun movies(base: String, done: () -> Unit) { loadStalkerMovieCategories(base, Runnable { done() }) }
        override fun series(base: String, done: () -> Unit) { loadStalkerSeriesCategories(base, Runnable { done() }) }
        override fun ui(action: () -> Unit) { runOnUiThread { action() } }
        override fun post(action: () -> Unit) { handler.post { action() } }
        override fun later(delay: Long, action: () -> Unit) { handler.postDelayed({ action() }, delay) }
        override fun hideLoading() { showLoading(false) }
        override fun save() { saveSmartCache() }
        override fun setMode() { setModeAfterLoad() }
        override fun cleanNames() { cleanAllNames() }
        override fun totalGroups(): Int = live.size + stalkerMovieCategories.size + stalkerSeriesCategories.size
        override fun liveItems(): Int {
            var count = 0
            synchronized(live) { for (items in catalogueSnapshot136(live).values) count += items.size }
            return count
        }
        override fun stage(index: Int) { if (index < 3 && isInit_catLoadLabel) catLoadLabel.setText(names[index]) }
        override fun emptyNotice() {
            emptyNotice191()
        }
        override fun failover() { failoverNext("السيرفر لا يعطي محتوى") }
    }
    // Always-valid here: do not introduce the historical repository's optional invalidation semantics.
    com.rabie.tv2.domain.sources.StalkerContentCoordinator(port).load(basePath)
}
internal fun ContentScreen191.frozenContent191(basePath: String, mac: String) {
if (failoverSilent) { loadingCounter.set(1); fetchStalkerGenres(basePath, { -> fetchStalkerLive(basePath, { -> runOnUiThread({ try { if (loadingCounter.decrementAndGet() == 0) { showLoading(false); try { saveSmartCache(); } catch (e: Exception) {}; loadedThisSession = true; setModeAfterLoad(); } } catch (e: Exception) {} }); handler.postDelayed({ try { saveSmartCache(); } catch (e: Exception) {}; loadStalkerMovieCategories(basePath, { -> handler.post({ try { saveSmartCache(); } catch (e: Exception) {}; loadStalkerSeriesCategories(basePath, { -> try { saveSmartCache(); } catch (e: Exception) {} }) }) }) }, 1500) }) }); return; }
var stStage: AtomicInteger = AtomicInteger(0); var stNames: Array<String> = arrayOf("جاري تحميل القنوات...","جاري تحميل الأفلام...","جاري تحميل المسلسلات..."); loadingCounter.set(3); var checkComplete: Runnable = Runnable { runOnUiThread({ -> try { var siS: Int = stStage.getAndIncrement(); if (siS < 3 && isInit_catLoadLabel) catLoadLabel.setText(stNames.get(siS)) } catch (eL9: Exception) {}; try { if (loadingCounter.decrementAndGet() == 0) { var total: Int = live.size + stalkerMovieCategories.size + stalkerSeriesCategories.size; showLoading(false); if (total > 0) { cleanAllNames(); saveSmartCache(); loadedThisSession = true; setModeAfterLoad();  } else { if (!failoverSilent) emptyNotice191(); failoverNext("السيرفر لا يعطي محتوى"); } } } catch (e: Exception) {} }) }; fetchStalkerGenres(basePath, { ->  fetchStalkerLive(basePath, { ->  try { saveSmartCache(); } catch (e: Exception) {}; try { var cntS116: Int = 0; synchronized (live) { for (l in catalogueSnapshot136(live).values) cntS116 += l.size }; if (cntS116 > 0 && !loadedThisSession) { loadedThisSession = true; runOnUiThread({ -> try { showLoading(false); } catch (eT32: Exception) {} }); setModeAfterLoad(); } } catch (eU116: Exception) {}; checkComplete.run(); loadStalkerMovieCategories(basePath, { ->  try { saveSmartCache(); } catch (e: Exception) {}; checkComplete.run(); loadStalkerSeriesCategories(basePath, { ->  checkComplete.run(); }); }); }); }); }

internal interface ContentGroup191 {val groups:MutableList<String>}

internal fun ContentScreen191.actualTopUp191() {
    com.rabie.tv2.domain.sources.StalkerReconnectTopUp.topUp191(
        clear = { clearLinkCache() },
        movies = { done -> loadStalkerMovieCategories(stalkerBasePath, Runnable { done() }) },
        series = { done -> loadStalkerSeriesCategories(stalkerBasePath, Runnable { done() }) },
        publish = { runOnUiThread { try { if ((currentMode.equals(      "movie"      ) || currentMode.equals(      "series"      )) && isInit_rvG && isInit_groupAdapter && groupAdapter.groups.isEmpty()) { rebuildPending = true; setMode(currentMode); }; saveSmartCache(); } catch (e: Exception) {} } }
    )
}
internal fun ContentScreen191.frozenTopUp191() { try { clearLinkCache(); var topUp: Runnable = Runnable { ->  try { loadStalkerMovieCategories(stalkerBasePath, { ->  runOnUiThread({ ->  try { if ((currentMode.equals(      "movie"      ) || currentMode.equals(      "series"      )) && isInit_rvG && isInit_groupAdapter && groupAdapter.groups.isEmpty()) { rebuildPending = true; setMode(currentMode); }; saveSmartCache(); } catch (e: Exception) {} }) }); loadStalkerSeriesCategories(stalkerBasePath, { ->  runOnUiThread({ ->  try { if ((currentMode.equals(      "movie"      ) || currentMode.equals(      "series"      )) && isInit_rvG && isInit_groupAdapter && groupAdapter.groups.isEmpty()) { rebuildPending = true; setMode(currentMode); }; saveSmartCache(); } catch (e: Exception) {} }) }); } catch (e: Exception) {} }; topUp.run(); } catch (e: Exception) {} }
