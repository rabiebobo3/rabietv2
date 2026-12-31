package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.stalker.PortalScreenPort191
import com.rabie.tv2.features.sources.stalker.PortalScreenSnapshot191
import com.rabie.tv2.portal.*
import org.junit.Assert.*
import org.junit.Test

class Ultimate187Host191Test {
    private fun owner(port: PortalScreenPort191) = Ultimate187Host(port, PortalMediaResolverFactory191 { _, _, _ ->
        object : PortalMediaResolver {
            override fun resolve(context: SessionContext, item: PortalItem,
                                 success: (ResolverResult) -> Unit, failure: (String) -> Unit) {
                failure("Resolver is not used by these session ownership tests")
            }
        }
    })

    private class Port : PortalScreenPort191 {
        var value: PortalScreenSnapshot191? = PortalScreenSnapshot191(
            SessionKey("source", "https://provider.example/portal.php", "00:11:22:33:44:55"), "token", 1)
        override fun snapshot() = value
        override fun post(action: () -> Unit) = action()
        override fun renew(valid: () -> Boolean, done: (Boolean) -> Unit) = done(false)
        override fun deliver(destination: PlaybackDestination, control: String, media: ResolvedMedia,
                             title: String, logo: String, kind: PortalMediaKind) { fail("Unexpected delivery") }
    }
    @Test fun synchronizationUsesOnlySnapshotAndRetainsMatchingLease() {
        val port = Port(); val owner = owner(port)
        owner.sync(port.value!!)
        val first = owner.sessions.current()!!
        owner.sync(port.value!!)
        assertSame(first, owner.sessions.current())
        assertEquals(port.value!!.key, first.lease.key)
    }
    @Test fun changedGenerationInvalidatesPreviousLease() {
        val port = Port(); val owner = owner(port)
        owner.sync(port.value!!)
        val first = owner.sessions.current()!!.lease
        port.value = port.value!!.copy(generation = 2)
        owner.sync(port.value!!)
        assertNotEquals(first, owner.sessions.current()!!.lease)
    }
    @Test fun changedTokenRefreshesSessionWithoutActivity() {
        val port = Port(); val owner = owner(port)
        owner.sync(port.value!!)
        port.value = port.value!!.copy(token = "new")
        owner.sync(port.value!!)
        assertEquals("Bearer new", owner.sessions.current()!!.apiHeaders()["Authorization"])
    }
    @Test fun cancellationReleasesSessionAndUnknownUrlsDoNotDispatch() {
        val port = Port(); val owner = owner(port)
        owner.sync(port.value!!); owner.cancel(); owner.cancel()
        assertNull(owner.sessions.current())
        assertNull(owner.headersFor("https://stream.example/unknown"))
        assertFalse(owner.handoffKnown("https://stream.example/unknown", PlaybackDestination.CAST))
    }
}
