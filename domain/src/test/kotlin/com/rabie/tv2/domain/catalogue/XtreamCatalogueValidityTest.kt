package com.rabie.tv2.domain.catalogue

import org.junit.Assert.*;
import org.junit.Test;
class XtreamCatalogueValidityTest {
    private class Fake : XtreamCatalogueLoadPort {
        var valid=true
        val events=mutableListOf<String>()
        val successes=linkedMapOf<String,(String?)->Unit>()
        val errors=linkedMapOf<String,(String?)->Unit>()
        var afterBegin:()->Unit={}; var afterCategories:()->Unit={}; var afterEntries:()->Unit={}
        override fun begin() { events.add("begin"); afterBegin() }
        override fun fetch(action:String,success:(String?)->Unit,error:(String?)->Unit) {
            events.add(action); successes[action]=success; errors[action]=error
        }
        override fun categories(kind:String,response:String?) { events.add("categories:$kind"); afterCategories() }
        override fun entries(kind:String,response:String?) { events.add("entries:$kind"); afterEntries() }
        override fun ready(kind:String) { events.add("ready:$kind") }
        override fun liveFailed() { events.add("failed") }
        fun start() { XtreamCatalogueLoader(this) { valid }.start() }
    }
    @Test fun invalidStartHasNoEffects() { val p=Fake(); p.valid=false; p.start(); assertTrue(p.events.isEmpty()) }
    @Test fun invalidationDuringBeginPreventsAllRequests() {
        val p=Fake(); p.afterBegin={p.valid=false}; p.start(); assertEquals(listOf("begin"),p.events)
    }
    @Test fun staleCategoryResponsesNeitherParseNorLaunchEntries() {
        val p=Fake(); p.start(); val before=p.events.toList(); p.valid=false
        p.successes.values.toList().forEach { it("[]") }; assertEquals(before,p.events)
    }
    @Test fun staleEntryResponsesNeitherParseNorMarkReady() {
        val p=Fake(); p.start(); p.successes.values.toList().forEach { it("[]") }
        val before=p.events.toList(); p.valid=false
        p.successes.filterKeys { it.endsWith("streams") || it=="get_series" }.values.forEach { it("[]") }
        assertEquals(before,p.events)
    }
    @Test fun staleErrorsDoNotHideNewSessionLoading() {
        val p=Fake(); p.start(); val before=p.events.toList(); p.valid=false
        p.errors.values.toList().forEach { it("error") }; assertEquals(before,p.events)
    }
    @Test fun categoryReentryRevokesFollowupRequest() {
        val p=Fake(); p.start(); p.afterCategories={p.valid=false}; p.successes.getValue("get_live_categories")("[]")
        assertFalse(p.successes.containsKey("get_live_streams"))
    }
    @Test fun entryReentryRevokesReadyEffect() {
        val p=Fake(); p.start(); p.successes.getValue("get_live_categories")("[]")
        p.afterEntries={p.valid=false}; p.successes.getValue("get_live_streams")("[]")
        assertTrue(p.events.contains("entries:live")); assertFalse(p.events.contains("ready:live"))
    }
    @Test fun currentSessionKeepsThreeLanesAndOrder() {
        val p=Fake(); p.start()
        assertEquals(listOf("begin","get_live_categories","get_vod_categories","get_series_categories"),p.events)
        p.successes.getValue("get_live_categories")("[]"); p.successes.getValue("get_live_streams")("[]")
        assertEquals(listOf("categories:live","get_live_streams","entries:live","ready:live"),p.events.takeLast(4))
    }
    @Test fun repeatedStartOnSameLoaderDoesNotDuplicateRequests() {
        val p = Fake(); val loader = XtreamCatalogueLoader(p) { p.valid }
        loader.start(); val first = p.events.toList(); loader.start()
        assertEquals(first, p.events)
    }

    @Test fun duplicateCategorySuccessStartsEntryRequestOnlyOnce() {
        val p = Fake(); p.start(); val callback = p.successes.getValue("get_live_categories")
        callback("first"); callback("second")
        assertEquals(1, p.events.count { it == "get_live_streams" })
        assertEquals(1, p.events.count { it == "categories:live" })
    }

    @Test fun successAndErrorRaceHasOnlyOneWinner() {
        val p = Fake(); p.start()
        val success = p.successes.getValue("get_live_categories")
        val error = p.errors.getValue("get_live_categories")
        val gate = java.util.concurrent.CountDownLatch(1)
        val a = Thread { gate.await(); success("[]") }
        val b = Thread { gate.await(); error("late error") }
        a.start(); b.start(); gate.countDown(); a.join(); b.join()
        val parsed = p.events.count { it == "categories:live" }
        val failed = p.events.count { it == "failed" }
        val followUp = p.events.count { it == "get_live_streams" }
        assertEquals(1, parsed + failed)
        assertEquals(parsed, followUp)
    }

    @Test fun duplicateEntrySuccessMarksReadyOnlyOnce() {
        val p = Fake(); p.start(); p.successes.getValue("get_live_categories")("[]")
        val callback = p.successes.getValue("get_live_streams")
        callback("[]"); callback("[]")
        assertEquals(1, p.events.count { it == "entries:live" })
        assertEquals(1, p.events.count { it == "ready:live" })
    }

    @Test fun synchronousFetchDispatchFailureUsesFailurePathOnce() {
        val events = mutableListOf<String>()
        val port = object : XtreamCatalogueLoadPort {
            override fun begin() { events.add("begin") }
            override fun fetch(action: String, success: (String?) -> Unit, error: (String?) -> Unit) {
                if (action == "get_live_categories") throw IllegalStateException("dispatch")
            }
            override fun categories(kind: String, response: String?) { events.add("categories") }
            override fun entries(kind: String, response: String?) { events.add("entries") }
            override fun ready(kind: String) { events.add("ready") }
            override fun liveFailed() { events.add("failed") }
        }
        XtreamCatalogueLoader(port).start()
        assertEquals(listOf("begin", "failed"), events)
    }

}
