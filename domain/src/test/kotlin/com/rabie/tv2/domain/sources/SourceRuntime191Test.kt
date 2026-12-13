package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;
import org.junit.Assert.*;
import org.junit.Test;

class SourceRuntime191Test {
    @Test fun assignmentPreservesCancellationReentryFailureAndSharedLeaseRevocation() {
        for(mode in 0..3) {
            val events=arrayListOf<String>();var entered=false
            lateinit var runtime: SourceRuntime191<ServerRecord>
            runtime=SourceRuntime191 {
                events.add(runtime.activeServerId)
                if(!entered){entered=true
                    if(mode==1)runtime.activeServerId="inner"
                    if(mode==2)throw IllegalStateException("cancel")
                    if(mode==3)throw AssertionError("cancel")
                }
            }
            val lease=runtime.activationScope.lease();val readiness=runtime.failover.readinessLease()
            try{runtime.activeServerId="next"}catch(_:Throwable){}
            if(mode>=2){assertEquals("",runtime.activeServerId);assertTrue(lease());assertTrue(readiness())}
            else{assertEquals("next",runtime.activeServerId);assertFalse(lease());assertFalse(readiness())}
            assertEquals(if(mode==1)listOf("","")else listOf(""),events)
            val current=runtime.activationScope.lease();val calls=events.size
            runtime.activeServerId=runtime.activeServerId;assertEquals(calls,events.size);assertTrue(current())
        }
    }
    @Test fun sourceRoundTripAndFailoverKeepFlagsAndListIdentityAndIndependentLifetimes() {
        val a=SourceRuntime191<ServerRecord>{};val b=SourceRuntime191<ServerRecord>{}
        val old=a.activationScope.lease();val other=b.activationScope.lease();val list=arrayListOf(ServerRecord())
        a.failover.servers=list;a.failover.busy=true;a.failover.silent=true;a.failover.attempts=7
        a.activeServerId="A";a.activeServerId="B";a.activeServerId="A"
        assertFalse(old());assertTrue(other());assertSame(list,a.failover.servers);assertTrue(a.failover.busy);assertTrue(a.failover.silent);assertEquals(7,a.failover.attempts)
        val lease=a.activationScope.lease();a.failover.activationStarted(true);assertFalse(lease());assertTrue(a.failover.busy)
        a.failover.activationStarted(false);assertFalse(a.failover.busy);assertFalse(a.failover.silent);assertSame(list,a.failover.servers)
        assertEquals("",b.activeServerId);assertTrue(b.failover.servers.isEmpty())
    }
    @Test fun nestedSourceAssignmentReadsLatestValueAfterCancellationBeforeInvalidation() {
        lateinit var runtime: SourceRuntime191<ServerRecord>;var nested=false;var innerLease:(()->Boolean)?=null
        runtime=SourceRuntime191 {if(!nested){nested=true;runtime.activeServerId="target";innerLease=runtime.activationScope.lease()}}
        runtime.activeServerId="target"
        assertEquals("target",runtime.activeServerId);assertTrue(innerLease!!())
        // If the outer setter used its stale pre-cancel field, it would incorrectly revoke this lease.
    }
    @Test fun lateSuccessAndFailureFromAAfterBDoNotPublishOrClearBLoading() {
        val runtime = SourceRuntime191<ServerRecord> { }
        runtime.activeServerId = "A"
        val leaseA = runtime.activationScope.lease()
        val published = arrayListOf<String>()
        var loadingOwner = "A"
        var error = ""
        runtime.activeServerId = "B"
        loadingOwner = "B"
        val leaseB = runtime.activationScope.lease()
        fun success(source: String, lease: () -> Boolean) {
            if (lease() && runtime.activeServerId == source) published.add("success:$source")
        }
        fun failure(source: String, lease: () -> Boolean) {
            if (lease() && runtime.activeServerId == source) { loadingOwner = ""; error = source }
        }
        success("A", leaseA); failure("A", leaseA)
        success("B", leaseB)
        assertEquals(listOf("success:B"), published)
        assertEquals("B", loadingOwner)
        assertEquals("", error)
    }

    @Test fun rapidABAActivationDoesNotReviveFirstALease() {
        val runtime = SourceRuntime191<ServerRecord> { }
        runtime.activeServerId = "A"; val firstA = runtime.activationScope.lease()
        runtime.activeServerId = "B"; val leaseB = runtime.activationScope.lease()
        runtime.activeServerId = "A"; val secondA = runtime.activationScope.lease()
        assertFalse(firstA()); assertFalse(leaseB()); assertTrue(secondA())
    }

}
