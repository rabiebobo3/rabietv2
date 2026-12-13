package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerRequestCandidates;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerRequestCandidatesTest {
    private fun tree(id: String, base: String = "https://portal/stalker_portal"): List<String> {
        val oldCalls = arrayListOf<String>(); val calls = arrayListOf<String>()
        val legacy = LegacyStalkerRequestCandidates { oldCalls.add(it); "ENC[$it]" }
        legacy.stalkerBasePath = base.trimEnd('/')
        legacy.fetchStalkerSeriesTree(id,"parent","genre","cover","name")
        val clean = id.replace("series_", "").trim()
        val result = StalkerRequestCandidates { calls.add(it); "ENC[$it]" }.seriesTree(base,clean)
        assertEquals(legacy.urls, result); assertEquals(oldCalls,calls)
        assertEquals(listOf(clean,"parent","genre","cover","name"),legacy.arguments)
        assertEquals(0, legacy.index)
        return result
    }
    private fun episodes(id: String, season: String, base: String = "https://portal/stalker_portal"): List<String> {
        val oldCalls = arrayListOf<String>(); val calls = arrayListOf<String>()
        val legacy = LegacyStalkerRequestCandidates { oldCalls.add(it); "ENC[$it]" }
        legacy.stalkerBasePath = base.trimEnd('/')
        legacy.fetchStalkerEpisodes(id,season," parent ","genre","cover","name",Runnable { fail("No completion before request") })
        val result = StalkerRequestCandidates { calls.add(it); "ENC[$it]" }.episodes(base,id.trim(),season.trim())
        assertEquals(legacy.urls,result); assertEquals(oldCalls,calls)
        assertEquals(listOf(id.trim(),season.trim(),"parent","genre","cover","name"),legacy.arguments)
        assertEquals(0,legacy.index)
        return result
    }
    @Test fun treeCandidatesPreserveTypeAndParameterOrder() {
        val urls = tree("series_42")
        assertEquals(3, urls.size)
        assertTrue(urls[0].contains("type=series&action=get_ordered_list&movie_id="))
        assertTrue(urls[1].contains("type=vod&action=get_ordered_list&movie_id="))
        assertTrue(urls[2].contains("type=series&action=get_ordered_list&series_id="))
        assertTrue(urls.all { it.endsWith("&p=1&force_ch_link_check=1&JsHttpRequest=1-xml") })
    }
    @Test fun treeRetainsRepeatedPrefixReplacementAndTrim() { tree(" series_series_42 ") }
    @Test fun treeArabicAndReservedCharactersUseInjectedEncoder() { tree("series_مسلسل /?&=+%") }
    @Test fun treeNormalizesTrailingSlashWithoutChangingCandidates() { tree("42","http://host:8080/portal/") }
    @Test fun episodesWithoutSeasonKeepColonFallback() {
        val urls = episodes("42","")
        assertEquals(2,urls.size); assertTrue(urls[1].contains("ENC[42:42]"))
    }
    @Test fun episodesWithSeasonKeepSeasonCandidateLast() {
        val urls = episodes("42","2")
        assertEquals(3, urls.size); assertTrue(urls.last().contains("&season_id=ENC[2]&p=1"))
    }
    @Test fun colonMovieSuppressesSyntheticCandidate() { assertEquals(2, episodes("42:42","2").size) }
    @Test fun colonMovieWithNoSeasonUsesOnlyOriginalCandidate() { assertEquals(1,episodes("42:42", "").size) }
    @Test fun episodeInputsTrimBeforeEncoding() { episodes(" 42 "," 2 ") }
    @Test fun episodeEmptySeasonStillCallsEncoder() { episodes("42","  ") }
    @Test fun episodeArabicAndReservedCharactersRetainEncoderBoundary() { episodes("مسلسل /?&=+%","موسم:2") }
    @Test fun episodeNormalizesBaseButPreservesColonPosition() { episodes(":42:","2","http://host:8080/portal/") }
    @Test fun selectedPortalEndpointIsNotTreatedAsDirectory() {
        val candidates = StalkerRequestCandidates { it }
        assertTrue(candidates.seriesTree("https://host/portal.php", "42").all { it.startsWith("https://host/portal.php?") })
        assertTrue(candidates.episodes("https://host/portal.php", "42", "2").all { it.startsWith("https://host/portal.php?") })
    }

}
