package com.rabie.tv2

import com.rabie.tv2.data.sources.StalkerOrderedPagesTransport
import com.rabie.tv2.domain.sources.TextRequestTransport
import org.junit.Assert.*
import org.junit.Test
import org.json.JSONObject

class StalkerProgressivePages191Test {
    private class Deferred : TextRequestTransport {
        val pending = mutableListOf<Triple<String, (String) -> Unit, (String?) -> Unit>>()
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            pending.add(Triple(url, onSuccess, onError))
        }
    }
    private fun page(id: Int, total: Int = 2) =
        """{"js":{"total_items":$total,"max_page_items":1,"data":[{"id":"$id"}]}}"""

    @Test fun firstPageIsProvisionalAndCompletionWaitsForAllPages() {
        val transport = Deferred(); val pages = mutableListOf<String>(); var complete = 0; var errors = 0
        StalkerOrderedPagesTransport(transport).getProgressively("h?action=get_ordered_list&p=1", { pages.add(it) }, { complete++ }, { errors++ })
        transport.pending[0].second(page(1))
        assertEquals(1, pages.size); assertEquals(0, complete); assertEquals(2, transport.pending.size)
        transport.pending[1].second(page(2))
        assertEquals(2, pages.size); assertEquals(1, complete); assertEquals(0, errors)
        assertEquals("2", JSONObject(pages[1]).getJSONObject("js").getJSONArray("data").getJSONObject(0).getString("id"))
    }

    @Test fun failedSecondPageDoesNotMarkProvisionalDataComplete() {
        val transport = Deferred(); var pages = 0; var complete = 0; var errors = 0
        StalkerOrderedPagesTransport(transport).getProgressively("h?action=get_ordered_list&p=1", { pages++ }, { complete++ }, { errors++ })
        transport.pending[0].second(page(1)); transport.pending[1].third("offline")
        assertEquals(1, pages); assertEquals(0, complete); assertEquals(1, errors)
    }

    @Test fun inconsistentFinalTotalDoesNotPublishBadFinalPage() {
        val transport = Deferred(); var pages = 0; var complete = 0; var errors = 0
        StalkerOrderedPagesTransport(transport).getProgressively("h?action=get_ordered_list&p=1", { pages++ }, { complete++ }, { errors++ })
        transport.pending[0].second(page(1)); transport.pending[1].second(page(2, 3))
        assertEquals(1, pages); assertEquals(0, complete); assertEquals(1, errors)
    }
    @Test fun groupRepositoryPublishesIncrementalMappedPagesAndCompletesOnce() {
        val t = Deferred(); val pages = mutableListOf<List<com.rabie.tv2.domain.model.ChannelRecord>>()
        var complete = 0; var errors = 0
        com.rabie.tv2.data.sources.StalkerLiveGroupRepository(t, { it }, { com.rabie.tv2.domain.model.ChannelRecord() }, { true })
            .loadProgressively("h/portal.php", "7", "G", { true }, { pages.add(it) }, { complete++ }, { errors++ })
        t.pending[0].second(page(1)); assertEquals(1, pages.size); assertEquals(0, complete)
        t.pending[1].second(page(2)); assertEquals(2, pages.size); assertEquals(1, complete); assertEquals(0, errors)
        assertEquals(listOf("1", "2"), pages.flatten().map { it.id })
        assertTrue(pages.flatten().all { it.categoryId == "7" && it.g == "G" })
    }

    @Test fun groupRepositorySuppressesCallbacksAfterSourceRevoked() {
        val t = Deferred(); var valid = true; var pages = 0; var complete = 0; var errors = 0
        val scoped = com.rabie.tv2.domain.sources.ScopedTextTransport191(t) { valid }
        com.rabie.tv2.data.sources.StalkerLiveGroupRepository(scoped, { it }, { com.rabie.tv2.domain.model.ChannelRecord() }, { valid })
            .loadProgressively("h/portal.php", "7", "G", { true }, { pages++ }, { complete++ }, { errors++ })
        t.pending[0].second(page(1)); valid = false; t.pending[1].second(page(2))
        assertEquals(1, pages); assertEquals(0, complete); assertEquals(0, errors)
    }

    @Test fun groupRepositoryDeduplicatesIdsAcrossPages() {
        val t = Deferred(); val ids = mutableListOf<String>(); var complete = 0
        com.rabie.tv2.data.sources.StalkerLiveGroupRepository(t, { it }, { com.rabie.tv2.domain.model.ChannelRecord() }, { true })
            .loadProgressively("h/portal.php", "7", "G", { true }, { items -> ids.addAll(items.map { it.id }) }, { complete++ }, { fail(it) })
        t.pending[0].second(page(1)); t.pending[1].second(page(1))
        assertEquals(listOf("1"), ids); assertEquals(1, complete)
    }

    @Test fun malformedSecondPageReportsFailureWithoutCompletion() {
        val t = Deferred(); var pages = 0; var complete = 0; var failures = 0
        com.rabie.tv2.data.sources.StalkerLiveGroupRepository(t, { it }, { com.rabie.tv2.domain.model.ChannelRecord() }, { true })
            .loadProgressively("h/portal.php", "7", "G", { true }, { pages++ }, { complete++ }, { failures++ })
        t.pending[0].second(page(1)); t.pending[1].second("broken")
        assertEquals(1, pages); assertEquals(0, complete); assertEquals(1, failures)
    }

    @Test fun missingPaginationMetadataIsOnlyProvisionalNotProvenComplete() {
        val t = Deferred(); var verified: Boolean? = null; var pages = 0
        com.rabie.tv2.data.sources.StalkerLiveGroupRepository(t, { it }, { com.rabie.tv2.domain.model.ChannelRecord() }, { true })
            .loadProgressively("h/portal.php", "7", "G", { true }, { pages++ }, { verified = it }, { fail(it) })
        t.pending[0].second("""{"js":{"data":[{"id":"1"}]}}""")
        assertEquals(1, pages); assertEquals(false, verified)
    }

    @Test fun validatedMetadataMarksGroupComplete() {
        val t = Deferred(); var verified: Boolean? = null
        com.rabie.tv2.data.sources.StalkerLiveGroupRepository(t, { it }, { com.rabie.tv2.domain.model.ChannelRecord() }, { true })
            .loadProgressively("h/portal.php", "7", "G", { true }, {}, { verified = it }, { fail(it) })
        t.pending[0].second(page(1)); assertNull(verified)
        t.pending[1].second(page(2)); assertEquals(true, verified)
    }

}
