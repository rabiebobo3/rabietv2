package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DlnaHlsPlaylistPolicy191Test {
    @Test
    fun selectsFirstVariantFromMasterPlaylistAndResolvesRelativeUrl() {
        val master = """
            #EXTM3U
            #EXT-X-STREAM-INF:BANDWIDTH=1200000
            hd/index.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=600000
            sd/index.m3u8
        """.trimIndent()
        assertEquals(
            "https://cdn.example.com/live/hd/index.m3u8",
            DlnaHlsPlaylistPolicy191.selectVariant(master, "https://cdn.example.com/live/master.m3u8")
        )
        assertNull(DlnaHlsPlaylistPolicy191.selectVariant("#EXTM3U\n#EXTINF:4,\nseg1.ts", "https://cdn.example.com/live/index.m3u8"))
    }

    @Test
    fun parsesTargetDurationDeduplicatesSeenSegmentsAndDetectsEndlist() {
        val media = """
            #EXTM3U
            #EXT-X-TARGETDURATION:4
            #EXTINF:4.0,
            seg1.ts
            #EXTINF:4.0,
            /abs/seg2.ts
            #EXT-X-ENDLIST
        """.trimIndent()
        val seen = HashSet<String>()
        val first = DlnaHlsPlaylistPolicy191.parseMediaSegments(media, "http://edge.example.com:8080/ch1/index.m3u8", seen)
        assertEquals(4, first.targetDurationSeconds)
        assertTrue(first.ended)
        assertEquals(
            listOf("http://edge.example.com:8080/ch1/seg1.ts", "http://edge.example.com:8080/abs/seg2.ts"),
            first.segments
        )

        val second = DlnaHlsPlaylistPolicy191.parseMediaSegments(media, "http://edge.example.com:8080/ch1/index.m3u8", seen)
        assertTrue(second.segments.isEmpty())
        assertFalse(DlnaHlsPlaylistPolicy191.parseMediaSegments("#EXTM3U\n", "http://edge.example.com/a.m3u8", HashSet()).ended)
    }
}
