package com.rabie.tv2

import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.cast.live.LiveCast142
import com.rabie.tv2.features.main.runtime.*

class LiveCast142Test {
 @Test fun hlsAndMimeAgree() { val r=LiveCast142.sources("http://host/live/user/pass/1.ts"); assertEquals("http://host/live/user/pass/1.m3u8",r[0].url); assertEquals("application/x-mpegURL",r[0].mime); assertEquals("video/mp2t",r[1].mime) }
 @Test fun signedQueryUnchanged() { val r=LiveCast142.sources("https://host/live/u/p/1.ts?token=a%2Fb&sig=X+Y"); assertEquals("https://host/live/u/p/1.m3u8?token=a%2Fb&sig=X+Y",r[0].url) }
 @Test fun rescueUrlUntouched() { val u="https://host/channel.ts?token=abc"; val r=LiveCast142.sources(u); assertEquals(1,r.size); assertEquals(u,r[0].url) }
 @Test fun tokenContainingExtensionDoesNotChangeMime() { assertEquals("video/mp2t",LiveCast142.sources("http://host/stream?name=test.m3u8")[0].mime) }
 @Test fun hlsIsNotRewritten() { val u="http://host/live/u/p/1.m3u8"; assertEquals(listOf(LiveCast142.Source(u,"application/x-mpegURL")),LiveCast142.sources(u)) }
 @Test fun rejectUnresolvedCommand() { assertTrue(LiveCast142.sources("ffmpeg http://localhost/ch/1").isEmpty()); assertTrue(LiveCast142.sources("file:///video.ts").isEmpty()) }
 @Test fun dashMime() { assertEquals("application/dash+xml",LiveCast142.sources("https://host/a.mpd?x=1")[0].mime) }
}
