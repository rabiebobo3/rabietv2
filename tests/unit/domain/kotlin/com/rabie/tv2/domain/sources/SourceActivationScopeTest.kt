package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.failover.FailoverState

import com.rabie.tv2.domain.model.ServerRecord;
import org.junit.Assert.*;
import org.junit.Test;

class SourceActivationScopeTest {
    @Test fun freshLeaseIsValid() { assertTrue(SourceActivationScope().lease()()) }
    @Test fun invalidationRevokesCapturedLease() {
        val scope=SourceActivationScope();val lease=scope.lease();scope.invalidate();assertFalse(lease())
    }
    @Test fun laterLeaseDoesNotReviveEarlierLease() {
        val scope=SourceActivationScope();val old=scope.lease();scope.invalidate();val current=scope.lease()
        assertFalse(old());assertTrue(current())
    }
    @Test fun repeatedInvalidationCannotReviveIdentity() {
        val scope=SourceActivationScope();val old=scope.lease();repeat(100) {scope.invalidate()};assertFalse(old())
    }
    @Test fun screenOwnersAreIndependent() {
        val a=SourceActivationScope();val b=SourceActivationScope();val lease=b.lease();a.invalidate();assertTrue(lease())
    }
    @Test fun multipleRequestsShareActivationUntilInvalidated() {
        val scope=SourceActivationScope();val a=scope.lease();val b=scope.lease()
        assertTrue(a());assertTrue(b());scope.invalidate();assertFalse(a());assertFalse(b())
    }
    @Test fun failoverActivationRevokesSharedCatalogueLeaseWithoutResettingFlags() {
        val scope=SourceActivationScope();val state=FailoverState<ServerRecord>(scope)
        state.busy=true;state.silent=true;val catalogue=scope.lease();state.activationStarted(true)
        assertFalse(catalogue());assertTrue(state.busy);assertTrue(state.silent);assertTrue(scope.lease()())
    }
    @Test fun externalActivationRevokesSharedLeaseAndKeepsExistingFlagPolicy() {
        val scope=SourceActivationScope();val state=FailoverState<ServerRecord>(scope)
        val list=state.servers;state.busy=true;state.silent=true;state.earliestAt=99L
        val old=scope.lease();state.activationStarted(false)
        assertFalse(old());assertFalse(state.busy);assertFalse(state.silent)
        assertSame(list,state.servers);assertEquals(99L,state.earliestAt)
    }
    @Test fun lifecycleInvalidationAlsoRevokesCompatibilityReadinessLease() {
        val scope=SourceActivationScope();val state=FailoverState<ServerRecord>(scope)
        val old=state.readinessLease();scope.invalidate();assertFalse(old());assertTrue(state.readinessLease()())
    }
    @Test fun standaloneFailoverOwnersRemainIndependentAndCompatible() {
        val a=FailoverState<ServerRecord>();val b=FailoverState<ServerRecord>();val lease=b.readinessLease()
        a.invalidateReadiness();assertTrue(lease())
    }
    @Test fun directSourceChangeRevokesAllCapturedWork() {
        val scope=SourceActivationScope();val old=scope.lease();scope.sourceChanged("A","B");assertFalse(old())
    }
    @Test fun equalIdAssignmentDoesNotRevokeExistingActivation() {
        val scope=SourceActivationScope();val old=scope.lease();scope.sourceChanged("A","A");assertTrue(old())
    }
    @Test fun directRoundTripAndDeletionCannotReviveLeases() {
        val scope=SourceActivationScope();val a=scope.lease();scope.sourceChanged("A","B")
        val b=scope.lease();scope.sourceChanged("B","A");val next=scope.lease();scope.sourceChanged("A","")
        assertFalse(a());assertFalse(b());assertFalse(next())
    }
}
