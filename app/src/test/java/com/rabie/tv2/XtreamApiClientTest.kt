package com.rabie.tv2

import com.rabie.tv2.data.sources.xtream.XtreamApiClient;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*

class XtreamApiClientTest {
    private class Transport : TextRequestTransport {
        var requests = 0
        var lastUrl = ""
        var success: ((String) -> Unit)? = null
        var failure: ((String?) -> Unit)? = null
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            requests++; lastUrl = url; success = onSuccess; failure = onError
        }
    }
    private class Fixture {
        val transport = Transport()
        val cache = hashMapOf<String, String>()
        val times = hashMapOf<String, Long>()
        val successes = arrayListOf<String>()
        val errors = arrayListOf<String?>()
        var online = true
        var now = 1000L
        val client = XtreamApiClient(transport, cache, times, 100L, { online }, { now })
        fun fetch() = client.fetch({ "url" }, { successes.add(it) }, { errors.add(it) })
    }
    @Test fun offlineStopsBeforeAddressAndTransport() {
        val f = Fixture(); f.online = false
        f.client.fetch({ fail("Address must not be built"); "" }, { fail() }, { f.errors.add(it) })
        assertEquals(listOf("No Internet"), f.errors); assertEquals(0, f.transport.requests)
    }
    @Test fun freshCachedResponseReturnsSynchronously() {
        val f = Fixture(); f.cache["url"] = "cached"; f.times["url"] = 901L; f.fetch()
        assertEquals(listOf("cached"), f.successes); assertEquals(0, f.transport.requests)
    }
    @Test fun expiryBoundaryFetchesNetwork() {
        val f = Fixture(); f.cache["url"] = "old"; f.times["url"] = 900L; f.fetch()
        assertEquals(1, f.transport.requests); assertTrue(f.successes.isEmpty())
    }
    @Test fun cacheWithoutTimestampDoesNotBypassNetwork() {
        val f = Fixture(); f.cache["url"] = "old"; f.fetch(); assertEquals(1, f.transport.requests)
    }
    @Test fun emptyCachedResponseStillCountsAsHit() {
        val f = Fixture(); f.cache["url"] = ""; f.times["url"] = f.now; f.fetch()
        assertEquals(listOf(""), f.successes); assertEquals(0, f.transport.requests)
    }
    @Test fun responseIsCachedAtDeliveryTime() {
        val f = Fixture(); f.fetch(); assertTrue(f.successes.isEmpty())
        f.now = 2000L; f.transport.success!!("[]")
        assertEquals("[]", f.cache["url"]); assertEquals(2000L, f.times["url"])
        assertEquals(listOf("[]"), f.successes)
    }
    @Test fun fileBackedResponsesArePassedThroughButNotMemoryCached() {
        for (response in listOf("@catalogue135:/fixture", "@catalogue145:/fixture")) {
            val f = Fixture(); f.fetch(); f.transport.success!!(response)
            assertTrue(f.cache.isEmpty()); assertEquals(listOf(response), f.successes)
        }
    }
    @Test fun oversizedResponseNotCached() {
        val f = Fixture(); f.fetch(); val response = "x".repeat(262144); f.transport.success!!(response)
        assertTrue(f.cache.isEmpty()); assertEquals(listOf(response), f.successes)
    }
    @Test fun inactiveProviderAccountStillRejected() {
        val f = Fixture(); f.fetch(); f.transport.success!!("""{"user_info":{"status":"Expired"}}""")
        assertEquals(listOf("Account status: expired"), f.errors); assertTrue(f.cache.isEmpty()); assertTrue(f.successes.isEmpty())
    }
    @Test fun validProviderStatusAccepted() {
        for (status in listOf("Active", "VALID", "")) {
            val f = Fixture(); f.fetch(); f.transport.success!!("""{"user_info":{"status":"$status"}}""")
            assertEquals(1, f.successes.size); assertTrue(f.errors.isEmpty())
        }
    }
    @Test fun knownProviderMessagePreservesExactError() {
        val f = Fixture(); f.fetch(); f.transport.success!!("""{"message":"Invalid Password: rejected"}""")
        assertEquals(listOf("Invalid Password: rejected"), f.errors); assertTrue(f.successes.isEmpty())
    }
    @Test fun malformedAndArrayResponsesRetainLegacyPassThrough() {
        for (response in listOf("not-json", "[]", "null")) {
            val f = Fixture(); f.fetch(); f.transport.success!!(response)
            assertEquals(listOf(response), f.successes); assertTrue(f.errors.isEmpty())
        }
    }
    @Test fun transportFailureForwardedWithoutCaching() {
        val f = Fixture(); f.fetch(); f.transport.failure!!(null)
        assertEquals(listOf<String?>(null), f.errors); assertTrue(f.cache.isEmpty()); assertTrue(f.successes.isEmpty())
    }
    @Test fun offlineDoesNotUseEvenFreshCacheAsBefore() {
        val f = Fixture(); f.cache["url"] = "cached"; f.times["url"] = f.now; f.online = false; f.fetch()
        assertEquals(listOf("No Internet"), f.errors); assertTrue(f.successes.isEmpty())
    }
}
