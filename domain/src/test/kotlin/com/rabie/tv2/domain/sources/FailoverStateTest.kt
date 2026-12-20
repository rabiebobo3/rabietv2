package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;
import org.junit.Assert.*;
import org.junit.Test;

class FailoverStateTest {
    private fun server(id: String) = ServerRecord().also { it.id=id }
    @Test fun defaultsMatchLegacyRuntimeFields() {
        val s=FailoverState<ServerRecord>()
        assertTrue(s.servers.isEmpty()); assertEquals(0,s.index)
        assertFalse(s.busy); assertFalse(s.silent)
        assertEquals(0L,s.earliestAt); assertEquals(0L,s.quietUntil)
        assertEquals(0,s.attempts); assertEquals(0L,s.lastAttempt)
    }
    @Test fun screenInstancesDoNotShareFlags() {
        val a=FailoverState<ServerRecord>(); val b=FailoverState<ServerRecord>()
        a.busy=true; a.silent=true; assertFalse(b.busy); assertFalse(b.silent)
    }
    @Test fun screenInstancesDoNotShareDefaultLists() {
        val a=FailoverState<ServerRecord>(); val b=FailoverState<ServerRecord>()
        a.servers.add(server("a")); assertTrue(b.servers.isEmpty()); assertNotSame(a.servers,b.servers)
    }
    @Test fun listReplacementRetainsCallerIdentity() {
        val s=FailoverState<ServerRecord>(); val values=arrayListOf(server("a"))
        s.servers=values; assertSame(values,s.servers)
    }
    @Test fun externalListMutationStillVisibleAsBefore() {
        val s=FailoverState<ServerRecord>(); val values=arrayListOf(server("a"))
        s.servers=values; values.add(server("b")); assertEquals(2,s.servers.size)
    }
    @Test fun stateListMutationStillVisibleToCaller() {
        val s=FailoverState<ServerRecord>(); val values=arrayListOf(server("a"))
        s.servers=values; s.servers.clear(); assertTrue(values.isEmpty())
    }
    @Test fun listReplacementDoesNotResetCounterOrFlags() {
        val s=FailoverState<ServerRecord>(); s.index=7; s.busy=true; s.silent=true
        s.servers=arrayListOf(); assertEquals(7,s.index); assertTrue(s.busy); assertTrue(s.silent)
    }
    @Test fun flagsRemainIndependentNotAnInventedNewStateMachine() {
        val s=FailoverState<ServerRecord>(); s.busy=false; s.silent=true
        assertFalse(s.busy); assertTrue(s.silent)
    }
    @Test fun deadlinesHaveNoAddedClockNormalization() {
        val s=FailoverState<ServerRecord>(); s.earliestAt=-1; s.quietUntil=Long.MAX_VALUE
        assertEquals(-1L,s.earliestAt); assertEquals(Long.MAX_VALUE,s.quietUntil)
    }
    @Test fun attemptFieldsRemainIndependent() {
        val s=FailoverState<ServerRecord>(); s.attempts=3; s.lastAttempt=1000
        s.attempts++; assertEquals(4,s.attempts); assertEquals(1000L,s.lastAttempt)
    }
    @Test fun indexIsNotClampedWithoutAnExplicitBehaviorChange() {
        val s=FailoverState<ServerRecord>(); s.index=-2; assertEquals(-2,s.index)
        s.index=99; assertEquals(99,s.index)
    }
    @Test fun serverObjectsAreNotClonedOrRemapped() {
        val s=FailoverState<ServerRecord>(); val value=server("a"); s.servers.add(value)
        assertSame(value,s.servers.first()); value.url="changed"; assertEquals("changed",s.servers.first().url)
    }
}
