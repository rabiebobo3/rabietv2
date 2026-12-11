package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;

class LiveErrorDispatchTest {
    @Test fun portalErrorReachesPortalHandlerBeforeGenericLiveRecovery() {
        var portal=0;var generic=0
        assertTrue(LiveErrorDispatch.handle(true,{portal++},{generic++;true}))
        assertEquals(1,portal);assertEquals(0,generic)
    }
    @Test fun otherLiveStreamsRetainGenericRecovery() {
        var portal=0;var generic=0
        assertTrue(LiveErrorDispatch.handle(false,{portal++},{generic++;true}))
        assertEquals(0,portal);assertEquals(1,generic)
    }
    @Test fun unhandledNonLiveErrorCanContinueToExistingVodHandling() {
        assertFalse(LiveErrorDispatch.handle(false,{fail()},{false}))
    }
    @Test fun pendingPortalRecoveryIsNotOverwrittenByEagerGenericReprepare() {
        assertFalse(LiveErrorDispatch.immediatePrimaryRetry(true))
    }
    @Test fun genericLiveEagerRetryRemainsAvailable() {
        assertTrue(LiveErrorDispatch.immediatePrimaryRetry(false))
    }
}
