package com.rabie.tv2.domain.playback

import org.junit.Assert.*;
import org.junit.Test;

class PlaybackStartCoordinator191Test {
    private class Host : PlaybackStartCoordinator191.Port<String> {
        val events = arrayListOf<String>(); var live = false; var player = true; var cast = false; var saved = 20000L
        var failSeek = false; var failPrepare = false; var failMetadata = false; var sticky = false
        override fun resetNova() { events.add("reset") }
        override fun inspectOrigin(channel: String) { events.add("origin") }
        override fun loading() { events.add("loading") }
        override fun quieten() { events.add("quiet") }
        override fun freeze() { events.add("freeze") }
        override fun deferFailover() { events.add("defer") }
        override fun savePrevious() { events.add("save") }
        override fun assign(channel: String) { events.add("assign") }
        override fun history(channel: String) { events.add("history") }
        override fun floating() { events.add("floating") }
        override fun info(channel: String) { events.add("info") }
        override fun logo(channel: String) { events.add("logo") }
        override fun favoriteIcons() { events.add("favorites") }
        override fun isLive(channel: String) = live
        override fun needsMetadata(channel: String) = true
        override fun metadata(channel: String) { events.add("metadata"); if (failMetadata) throw IllegalArgumentException("metadata failure") }
        override fun epgAvailable() = true
        override fun epg(channel: String) { events.add("epg") }
        override fun savedPosition(channel: String): Long { events.add("saved"); return saved }
        override fun resumeBadges(position: Long, live: Boolean) { events.add("badge:$position:$live") }
        override fun hasPlayer() = player
        override fun alignSurface(doubleClick: Boolean) { events.add("align") }
        override fun seekPolicy(live: Boolean) { events.add("seek:$live"); if (failSeek) throw IllegalStateException() }
        override fun prepare(channel: String, position: Long) { events.add("prepare:$position"); if (failPrepare) throw IllegalArgumentException() }
        override fun bindSurface(doubleClick: Boolean) { events.add("bind") }
        override fun hasCast() = cast
        override fun cast() { events.add("cast") }
        override fun play() { events.add("play") }
        override fun heartbeat() { events.add("heartbeat") }
        override fun hud() { events.add("hud") }
        override fun stayFull() = sticky
        override fun fullscreen() { events.add("full") }
        override fun error(error: Exception) { events.add("error") }
    }
    private fun start(h: Host, forced: Long = 0, double: Boolean = false) = PlaybackStartCoordinator191(h).start("channel", double, forced)
    @Test fun vodRetainsCompleteEffectOrder() {
        val h = Host(); start(h)
        assertEquals(listOf("reset", "origin", "loading", "quiet", "freeze", "defer", "save", "assign", "history", "floating", "info", "logo", "favorites", "metadata", "saved", "badge:20000:false", "align", "seek:false", "prepare:20000", "bind", "play", "heartbeat", "hud", "full"), h.events)
    }
    @Test fun liveFetchesEpgAndPreparesAtZeroWithoutForcingFull() { val h = Host(); h.live = true; start(h); assertTrue(h.events.contains("epg")); assertTrue(h.events.contains("prepare:0")); assertFalse(h.events.contains("metadata")); assertFalse(h.events.contains("full")) }
    @Test fun forcedResumeAvoidsSavedLookup() { val h = Host(); start(h, 40000); assertFalse(h.events.contains("saved")); assertTrue(h.events.contains("prepare:40000")) }
    @Test fun castRunsAfterPrepareAndBindInsteadOfLocalPlay() { val h = Host(); h.cast = true; start(h); assertTrue(h.events.indexOf("bind") < h.events.indexOf("cast")); assertFalse(h.events.contains("play")) }
    @Test fun absentPlayerStillUpdatesHeartbeatAndScreen() { val h = Host(); h.player = false; start(h); assertFalse(h.events.contains("align")); assertTrue(h.events.contains("heartbeat")); assertTrue(h.events.contains("full")) }
    @Test fun seekFailureDoesNotPreventPrepare() { val h = Host(); h.failSeek = true; start(h); assertTrue(h.events.contains("error")); assertTrue(h.events.contains("prepare:20000")); assertTrue(h.events.contains("play")) }
    @Test fun prepareFailureSkipsBindAndCastButKeepsHeartbeat() { val h = Host(); h.failPrepare = true; start(h); assertFalse(h.events.contains("bind")); assertFalse(h.events.contains("play")); assertTrue(h.events.contains("heartbeat")) }
    @Test fun doubleClickOrStayFullForcesLiveFullScreen() { for (double in listOf(true, false)) { val h = Host(); h.live = true; h.sticky = !double; start(h, double = double); assertTrue(h.events.contains("full")) } }
    @Test fun resumePolicyPreservesThresholdsAndNearEndRule() {
        assertNull(PlaybackResumePolicy191.offer(true, 20000, 100000))
        assertNull(PlaybackResumePolicy191.offer(false, 10000, 100000))
        assertNull(PlaybackResumePolicy191.offer(false, 90000, 100000))
        assertEquals(85000L, PlaybackResumePolicy191.offer(false, 85000, 100000))
        assertEquals(20000L, PlaybackResumePolicy191.offer(false, 20000, 0))
    }
    @Test fun metadataFailureDoesNotPreventPlayback() {
        val h = Host(); h.failMetadata = true; start(h)
        assertTrue(h.events.contains("metadata")); assertTrue(h.events.contains("error"))
        assertTrue(h.events.contains("prepare:20000")); assertTrue(h.events.contains("play"))
    }
}
