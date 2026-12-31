package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieXmlPolicy191Test {
    @Test
    fun contentTypePreservesMp4FallbackOverTextAndNormalizesMkv() {
        assertEquals("video/mp4", MovieXmlPolicy191.contentType("text/plain; charset=utf-8", "video/mp4"))
        assertEquals("video/x-matroska", MovieXmlPolicy191.contentType("video/mkv", "video/mp4"))
        assertEquals("video/mp4", MovieXmlPolicy191.contentType("video/x-m4v", "application/octet-stream"))
    }

    @Test
    fun mimeAndExtensionMatchContainer() {
        assertEquals("video/mp4", MovieXmlPolicy191.mime("http://edge/film.mp4?token=1"))
        assertEquals("video/x-matroska", MovieXmlPolicy191.mime("http://edge/film.mkv"))
        assertEquals(".mp4", MovieXmlPolicy191.extension("video/mp4"))
        assertEquals(".mkv", MovieXmlPolicy191.extension("video/x-matroska"))
    }

    @Test
    fun metadataIncludesDlnaFeaturesAndOptionalSize() {
        val xml = MovieXmlPolicy191.metadata("Film", "http://192.168.1.5/film.mp4", "video/mp4", 12345L, true)
        assertTrue(xml.contains("DLNA.ORG_OP=01"))
        assertTrue(xml.contains("size=\"12345\""))
    }
}
