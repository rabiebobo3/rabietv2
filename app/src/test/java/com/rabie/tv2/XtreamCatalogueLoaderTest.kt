package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.XtreamCatalogueLoadPort;
import com.rabie.tv2.domain.catalogue.XtreamCatalogueLoader;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.presentation.adapters.*

class XtreamCatalogueLoaderTest {
    private class Port : XtreamCatalogueLoadPort {
        val events = arrayListOf<String>()
        val success = linkedMapOf<String, (String?) -> Unit>()
        val failure = linkedMapOf<String, (String?) -> Unit>()
        override fun begin() { events.add("begin") }
        override fun fetch(action: String, success: (String?) -> Unit, error: (String?) -> Unit) {
            events.add("fetch:$action"); this.success[action] = success; failure[action] = error
        }
        override fun categories(kind: String, response: String?) { events.add("categories:$kind:$response") }
        override fun entries(kind: String, response: String?) { events.add("entries:$kind:$response") }
        override fun ready(kind: String) { events.add("ready:$kind") }
        override fun liveFailed() { events.add("liveFailed") }
    }
    @Test fun launchesIndependentCategoryRequestsInLegacyOrder() {
        val p = Port(); XtreamCatalogueLoader(p).start()
        assertEquals(listOf("begin", "fetch:get_live_categories", "fetch:get_vod_categories", "fetch:get_series_categories"), p.events)
    }
    @Test fun liveEntriesWaitForCategoriesThenParseBeforeReady() {
        val p = Port(); XtreamCatalogueLoader(p).start(); p.success["get_live_categories"]!!("cats")
        assertEquals(listOf("categories:live:cats", "fetch:get_live_streams"), p.events.takeLast(2))
        p.success["get_live_streams"]!!("items")
        assertEquals(listOf("entries:live:items", "ready:live"), p.events.takeLast(2))
    }
    @Test fun moviePipelineMayCompleteBeforeLive() {
        val p = Port(); XtreamCatalogueLoader(p).start(); p.success["get_vod_categories"]!!("cats"); p.success["get_vod_streams"]!!("items")
        assertTrue(p.events.contains("ready:movie")); assertFalse(p.events.contains("ready:live"))
    }
    @Test fun seriesPipelineUsesExistingActionsAndNullPassThrough() {
        val p = Port(); XtreamCatalogueLoader(p).start(); p.success["get_series_categories"]!!(null); p.success["get_series"]!!(null)
        assertEquals(listOf("entries:series:null", "ready:series"), p.events.takeLast(2))
    }
    @Test fun liveCategoryFailureNotifiesWithoutStartingEntries() {
        val p = Port(); XtreamCatalogueLoader(p).start(); p.failure["get_live_categories"]!!("error")
        assertEquals("liveFailed", p.events.last()); assertFalse(p.success.containsKey("get_live_streams"))
    }
    @Test fun liveEntryFailureNotifiesWithoutReady() {
        val p = Port(); XtreamCatalogueLoader(p).start(); p.success["get_live_categories"]!!("cats"); p.failure["get_live_streams"]!!("error")
        assertEquals("liveFailed", p.events.last()); assertFalse(p.events.contains("ready:live"))
    }
    @Test fun nonLiveFailuresRetainLegacySilentBehaviour() {
        val p = Port(); XtreamCatalogueLoader(p).start(); val before = p.events.toList()
        p.failure["get_vod_categories"]!!("error"); p.failure["get_series_categories"]!!("error")
        assertEquals(before, p.events)
        // Entry failure belongs to a separate request; success after terminal error is rejected.
        p.success["get_series_categories"]!!("late")
        assertFalse(p.success.containsKey("get_series"))
        val entry = Port(); XtreamCatalogueLoader(entry).start()
        entry.success["get_series_categories"]!!("cats"); val after = entry.events.toList()
        entry.failure["get_series"]!!("error"); assertEquals(after, entry.events)
    }
    @Test fun liveFirstDoesNotStartVodUntilLiveHasBeenParsed() {
        val p=Port();XtreamCatalogueLoader(p).start(liveFirst=true)
        assertEquals(listOf("begin","fetch:get_live_categories"),p.events)
        p.success.getValue("get_live_categories")("cats")
        assertFalse(p.success.containsKey("get_vod_categories"))
        p.success.getValue("get_live_streams")("channels")
        assertTrue(p.events.indexOf("ready:live") < p.events.indexOf("fetch:get_vod_categories"))
    }
    @Test fun failedLiveDoesNotConsumeSlotWithVod() {
        val p=Port();XtreamCatalogueLoader(p).start(liveFirst=true)
        p.failure.getValue("get_live_categories")("error")
        assertFalse(p.success.containsKey("get_vod_categories"));assertTrue(p.events.contains("liveFailed"))
    }
    @Test fun failedVodDoesNotPreventSeriesAfterLive() {
        val p=Port();XtreamCatalogueLoader(p).start(liveFirst=true)
        p.success.getValue("get_live_categories")("cats");p.success.getValue("get_live_streams")("channels")
        p.failure.getValue("get_vod_categories")("error")
        assertTrue(p.success.containsKey("get_series_categories"))
    }
}
