package com.rabie.tv2.domain.downloads

import org.junit.Assert.*;
import org.junit.Test;


class OfflinePolicy148Test {
    private fun mp4():ByteArray = byteArrayOf(0,0,0,24)+"ftypisom".toByteArray()+ByteArray(20)
    @Test fun directMp4Accepted(){assertEquals("mp4",OfflinePolicy148.format("https://example.org/video","video/mp4",mp4()))}
    @Test fun mkvAccepted(){assertEquals("mkv",OfflinePolicy148.format("","",byteArrayOf(0x1a,0x45,0xdf.toByte(),0xa3.toByte())))}
    @Test fun tsAccepted(){val b=ByteArray(512);b[0]=0x47;b[188]=0x47;assertEquals("ts",OfflinePolicy148.format("","",b))}
    @Test fun aviAccepted(){assertEquals("avi",OfflinePolicy148.format("","","RIFF0000AVI ".toByteArray()))}
    private fun rejects(url:String="",mime:String="",body:ByteArray){try{OfflinePolicy148.format(url,mime,body);fail("Must reject")}catch(_:java.io.IOException){}}
    @Test fun rejectHlsByPath(){rejects("https://e.org/movie.m3u8?token=x",body=mp4())}
    @Test fun rejectHlsByMime(){rejects(mime="application/vnd.apple.mpegurl",body=mp4())}
    @Test fun rejectPlaylistDisguisedAsMp4(){rejects("https://e.org/movie.mp4",body="\n#EXTM3U\n#EXTINF:5\na.ts".toByteArray())}
    @Test fun rejectDash(){rejects(body="<?xml version=\"1.0\"?><MPD/>".toByteArray())}
    @Test fun rejectHtmlAndJson(){rejects(body="<!DOCTYPE html><html>Login</html>".toByteArray());rejects(body="{\"error\":\"expired\"}".toByteArray())}
    @Test fun rejectUnknownOrEmpty(){rejects(body=byteArrayOf());rejects(body="not a video".toByteArray())}
    @Test fun downloadEligibilityPreservesMovieEpisodeAndSeriesRules(){
        assertTrue(OfflinePolicy148.canDownload("0", "movie", "movie", "root"))
        assertTrue(OfflinePolicy148.canDownload("0", "episode", "series", "root"))
        assertTrue(OfflinePolicy148.canDownload("0", "", "series", "season-1"))
        assertFalse(OfflinePolicy148.canDownload("0", "", "series", "root"))
        assertFalse(OfflinePolicy148.canDownload("1", "movie", "movie", "root"))
        assertFalse(OfflinePolicy148.canDownload("0", "", "live", "root"))
    }
    @Test fun allowOnlyHttp(){assertTrue(OfflinePolicy148.http("https://example.org/video.mp4"));assertTrue(OfflinePolicy148.http("http://example.org/x"));assertFalse(OfflinePolicy148.http("file:///etc/passwd"));assertFalse(OfflinePolicy148.http("javascript:alert(1)"));assertFalse(OfflinePolicy148.http("http://"))}
    @Test fun accountIdentityPartition(){assertNotEquals(OfflinePolicy148.key("a|movie|1"),OfflinePolicy148.key("b|movie|1"));assertEquals(64,OfflinePolicy148.key("a").length)}
    @Test fun diskSpaceUsesExpectedSizeAndReserve(){assertFalse(OfflinePolicy148.enoughSpace(100_000_000,100_000_000));assertTrue(OfflinePolicy148.enoughSpace(200_000_000,100_000_000))}
    @Test fun unknownSizeRequiresReserve(){assertFalse(OfflinePolicy148.enoughSpace(20_000_000,-1));assertTrue(OfflinePolicy148.enoughSpace(110_000_000,-1))}
}
