package com.rabie.tv2
import com.rabie.tv2.features.playback.session.MainRecoverySession191

import com.rabie.tv2.domain.screen.*;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*

class MainRecoverySession191Test {
 @Test fun sessionsKeepIndependentMutableRecoveryState() {
  val a=MainRecoverySession191();val b=MainRecoverySession191()
  assertNotSame(a.liveGate151,b.liveGate151);assertNotSame(a.liveErrors136,b.liveErrors136)
  a.backupUrls116.add("http://one");a.recoveryEvents135.add(100L);a.liveGate151.fail("channel",100,100)
  assertTrue(b.backupUrls116.isEmpty());assertTrue(b.recoveryEvents135.isEmpty());assertEquals(-1L,b.liveGate151.since)
  assertFalse(b.liveForeground151);assertEquals(-1L,b.liveLastPos151);assertEquals(0L,b.videoFrameAt135)
  assertNull(b.freezeRun9);assertEquals(-1L,b.freezePos9)
 }
 @Test fun videoFrameBackingFieldIsStillVolatile() {
  assertTrue(java.lang.reflect.Modifier.isVolatile(MainRecoverySession191::class.java.getDeclaredField("videoFrameAt135").modifiers))
 }
 @Test fun media3StateNumbersMatchPureWatchPolicy() {
  assertEquals(2,androidx.media3.common.Player.STATE_BUFFERING)
  assertEquals(3,androidx.media3.common.Player.STATE_READY)
  assertEquals(4,androidx.media3.common.Player.STATE_ENDED)
 }
}
