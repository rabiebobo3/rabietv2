package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;

class StalkerSessionValidityTest {
    private class Fixture : StalkerSessionPort {
        override val maxRetries=5
        var valid=true
        val urls=mutableListOf<String>()
        val timeouts=mutableListOf<Int>()
        val tasks=mutableListOf<()->Unit>()
        var reads=0;var accepted=0;var completed=0;var failures=0
        var afterRead:()->Unit={};var afterAccept:()->Unit={}
        lateinit var success:(String)->Unit
        lateinit var error:()->Unit
        override fun request(url:String,timeoutMillis:Int,success:(String)->Unit,error:()->Unit) {
            urls.add(url);timeouts.add(timeoutMillis);this.success=success;this.error=error
        }
        override fun later(delayMillis:Long,action:()->Unit) { assertEquals(500L,delayMillis);tasks.add(action) }
        override fun acceptToken(token:String) {accepted++;afterAccept()}
        override fun complete(base:String,mac:String) {completed++}
        override fun failed() {failures++}
        val coordinator=StalkerSessionCoordinator(this,{reads++;afterRead();it.takeIf { t->t.isNotEmpty() }},{valid})
        fun start() {coordinator.handshake("base","mac",0)}
    }
    @Test fun invalidHandshakeStartDoesNotRequestOrFail() {
        val f=Fixture();f.valid=false;f.start();f.coordinator.handshake("b","m",5)
        assertTrue(f.urls.isEmpty());assertEquals(0,f.failures)
    }
    @Test fun revokedHandshakeDoesNotDecodeOrInstallToken() {
        val f=Fixture();f.start();f.valid=false;f.success("token")
        assertEquals(0,f.reads);assertEquals(0,f.accepted);assertEquals(1,f.urls.size)
    }
    @Test fun revokedHandshakeErrorDoesNotScheduleRetry() {
        val f=Fixture();f.start();f.valid=false;f.error();assertTrue(f.tasks.isEmpty())
    }
    @Test fun scheduledRetryChecksOriginalValidityWhenRun() {
        val f=Fixture();f.start();f.error();assertEquals(1,f.tasks.size)
        f.valid=false;f.tasks.single()();assertEquals(1,f.urls.size);assertEquals(0,f.failures)
    }
    @Test fun tokenDecoderReentryCannotInstallToken() {
        val f=Fixture();f.afterRead={f.valid=false};f.start();f.success("token")
        assertEquals(0,f.accepted);assertEquals(1,f.urls.size)
    }
    @Test fun acceptTokenReentryCannotStartProfile() {
        val f=Fixture();f.afterAccept={f.valid=false};f.start();f.success("token")
        assertEquals(1,f.accepted);assertEquals(1,f.urls.size)
    }
    @Test fun revokedProfileSuccessDoesNotStartSettings() {
        val f=Fixture();f.coordinator.profile("b","m",0);f.valid=false;f.success("profile")
        assertEquals(1,f.urls.size)
    }
    @Test fun revokedProfileErrorDoesNotTryAnotherPath() {
        val f=Fixture();f.coordinator.profile("b","m",0);f.valid=false;f.error()
        assertEquals(1,f.urls.size)
    }
    @Test fun revokedFinalProfileErrorDoesNotFallThroughToSettings() {
        val f=Fixture();f.coordinator.profile("b","m",2);f.valid=false;f.error()
        assertEquals(1,f.urls.size)
    }
    @Test fun revokedSettingsSuccessAndErrorDoNotComplete() {
        val f=Fixture();f.coordinator.settings("b","m");f.valid=false;f.success("settings");f.error()
        assertEquals(0,f.completed)
    }
    @Test fun invalidDirectProfileAndSettingsStartsDoNotRequest() {
        val f=Fixture();f.valid=false;f.coordinator.profile("b","m",0);f.coordinator.settings("b","m")
        assertTrue(f.urls.isEmpty())
    }
    @Test fun currentSessionPreservesThreeStepSequenceAndTimeouts() {
        val f=Fixture();f.start();f.success("token");f.success("profile");f.success("settings")
        assertEquals(1,f.accepted);assertEquals(1,f.completed)
        assertEquals(listOf(15000,15000,15000),f.timeouts)
        assertTrue(f.urls[0].contains("action=handshake"));assertTrue(f.urls[1].contains("action=get_profile"))
        assertTrue(f.urls[2].contains("type=account_info&action=get_main_info"))
    }
}
