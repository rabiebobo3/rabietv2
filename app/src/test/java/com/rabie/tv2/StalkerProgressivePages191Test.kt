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
}
