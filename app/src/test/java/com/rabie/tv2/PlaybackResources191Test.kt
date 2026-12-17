package com.rabie.tv2
import com.rabie.tv2.features.playback.session.MainPlaybackResources191

import org.junit.Assert.*;
import org.junit.Test;

class PlaybackResources191Test {
 @Test fun resourcesBelongToOneScreenAndRetainDefaults() {
  val a=MainPlaybackResources191();val b=MainPlaybackResources191()
  assertNull(a.exoPlayer);assertNull(a.streamHttpF);assertNull(a.smartWake);assertNull(a.smartWifi);assertNull(a.smartHud)
  assertFalse(a.stayFull);assertFalse(a.savedIsPlaying);assertEquals(0L,a.savedPosition)
  a.stayFull=true;a.savedPosition=5000;a.swapN9=3;a.noRelinkUntil9=9000
  assertFalse(b.stayFull);assertEquals(0L,b.savedPosition);assertEquals(0,b.swapN9);assertEquals(0L,b.noRelinkUntil9)
 }
 @Test fun pureCoordinatorStateNumbersMatchMedia3() {
  assertEquals(2,androidx.media3.common.Player.STATE_BUFFERING)
  assertEquals(3,androidx.media3.common.Player.STATE_READY)
  assertEquals(0,android.view.View.VISIBLE);assertEquals(8,android.view.View.GONE)
 }
}
