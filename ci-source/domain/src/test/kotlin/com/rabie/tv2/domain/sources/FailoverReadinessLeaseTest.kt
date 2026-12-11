package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;
import org.junit.Assert.*;
import org.junit.Test;

class FailoverReadinessLeaseTest {
    @Test fun currentLeaseStartsValid() { assertTrue(FailoverState<ServerRecord>().readinessLease()()) }
    @Test fun revocationIsPermanentAndNewLeaseIsValid() {
        val s=FailoverState<ServerRecord>(); val old=s.readinessLease(); s.invalidateReadiness()
        assertFalse(old()); assertTrue(s.readinessLease()()); s.invalidateReadiness(); assertFalse(old())
    }
    @Test fun instancesDoNotInvalidateEachOther() {
        val a=FailoverState<ServerRecord>(); val b=FailoverState<ServerRecord>(); val lease=b.readinessLease()
        a.invalidateReadiness(); assertTrue(lease())
    }
    @Test fun externalActivationReleasesPreviousAttemptFlagsButNotListOrDeadline() {
        val s=FailoverState<ServerRecord>(); val list=s.servers; s.busy=true; s.silent=true; s.earliestAt=900L
        val lease=s.readinessLease(); s.activationStarted(false)
        assertFalse(lease()); assertFalse(s.busy); assertFalse(s.silent)
        assertSame(list,s.servers); assertEquals(900L,s.earliestAt)
    }
    @Test fun failoverActivationKeepsOwnedFlagsWhileRevokingOlderLease() {
        val s=FailoverState<ServerRecord>(); s.busy=true; s.silent=true; val old=s.readinessLease()
        s.activationStarted(true); assertFalse(old()); assertTrue(s.busy); assertTrue(s.silent)
    }
    @Test fun nestedOrSameServerActivationCannotRevivePreviouslyCapturedLease() {
        val s=FailoverState<ServerRecord>(); s.activationStarted(true); val outer=s.readinessLease()
        s.activationStarted(true); val inner=s.readinessLease()
        assertFalse(outer()); assertTrue(inner())
    }
}
