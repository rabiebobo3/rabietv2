package com.rabie.tv2.domain.playback

import org.junit.Assert.*;
import org.junit.Test;

class PlaybackLinkCache191Test {
 @Test fun cacheMapsAndMetadataAreOwnedByOneScreen() {
  val a=PlaybackLinkCache191<Any>();val b=PlaybackLinkCache191<Any>();val channel=Any()
  a.linkCacheUrl["key"]="url";a.linkCacheTime["key"]=123L;a.linkCacheUsed=true;a.linkCacheOriginCh=channel;a.linkCacheLastKey="key"
  assertTrue(b.linkCacheUrl.isEmpty());assertTrue(b.linkCacheTime.isEmpty());assertFalse(b.linkCacheUsed);assertNull(b.linkCacheOriginCh);assertNull(b.linkCacheLastKey)
  assertSame(channel,a.linkCacheOriginCh)
 }
 @Test fun clearPreservesSharedMapIdentity() {
  val a=PlaybackLinkCache191<String>();val urls=a.linkCacheUrl;val times=a.linkCacheTime
  urls["k"]="u";times["k"]=1;a.linkCacheUrl.clear();a.linkCacheTime.clear()
  assertSame(urls,a.linkCacheUrl);assertSame(times,a.linkCacheTime);assertTrue(urls.isEmpty());assertTrue(times.isEmpty())
 }
 @Test fun mapsRetainConcurrentImplementations() {
  val a=PlaybackLinkCache191<String>()
  assertTrue(a.linkCacheUrl is java.util.concurrent.ConcurrentHashMap<*,*>)
  assertTrue(a.linkCacheTime is java.util.concurrent.ConcurrentHashMap<*,*>)
 }
}
