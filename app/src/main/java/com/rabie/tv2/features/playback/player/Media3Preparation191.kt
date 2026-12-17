package com.rabie.tv2.features.playback.player

import android.content.Context;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import com.rabie.tv2.features.main.runtime.*

/** Android Media3 preparation boundary. No screen, widget, navigation or catalogue dependency.
 * Both primary/pending players share the same original prepare/fallback sequence. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
class Media3Preparation191(
    private val context: Context,
    private val input: Inputs,
    private val diagnostics: (Exception) -> Unit
) {
    interface Inputs {
        fun live(): Boolean
        fun stalker(): Boolean
        fun cookie(): String
        fun token(): String
        fun basePath(): String
        fun portalRoot(): String
        fun ownedHeaders(url: String): Map<String, String>?
        fun streamHttp(): androidx.media3.datasource.DefaultHttpDataSource.Factory?
        fun dataSource(): androidx.media3.datasource.DataSource.Factory?
    }
fun buildMediaItem(url: String): MediaItem {
if (url == null || url!!.trim()!!.isEmpty()) return MediaItem.fromUri(      ""      );
try {
var lower: String? = url!!.toLowerCase()
var mime: String? = null
if (lower!!.contains(      ".m3u8"      )) mime =       "application/x-mpegURL"      ;
else if (lower!!.contains(      ".mpd"      )) mime =       "application/dash+xml"      ;
else if (lower!!.contains(".ts") || lower!!.contains("extension=ts")) mime =       "video/mp2t"      ;
// For mp4/mkv/ts/rtmp/rtsp/mms let ExoPlayer auto-detect to avoid blocking
var builder: MediaItem.Builder = MediaItem.Builder().setUri(url)
if (mime != null) builder.setMimeType(mime);
return builder.build();
} catch (e: Exception) {
try { return MediaItem.fromUri(url); } catch (e: Exception) { return MediaItem.fromUri(      ""      ); }
}
}

fun prepare(pl: ExoPlayer?, url: String, resumePos: Long, autoPlay: Boolean = true) { try { var it0: MediaItem = buildMediaItem(url);
try {
if (input.live()) {
var lbP: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lbP.setTargetOffsetMs(12000L); lbP.setMinOffsetMs(6000L); lbP.setMaxOffsetMs(45000L); lbP.setMinPlaybackSpeed(0.96f); lbP.setMaxPlaybackSpeed(1.04f)
it0 = it0.buildUpon().setLiveConfiguration(lbP.build()).build()
}
} catch (eLVP: Exception) { diagnostics(eLVP) }
try { if (input.streamHttp() != null && input.stalker()) { input.streamHttp()!!.setUserAgent("Ultimate IPTV"); var hmapP: MutableMap<String, String> = java.util.HashMap(); hmapP.put("Accept", "*/*"); hmapP.put("Accept-Language", "ar,en;q=0.9"); hmapP.put("X-User-Agent", "Model: MAG322; Link: Ethernet"); if (input.cookie() != null && !input.cookie().isEmpty()) hmapP.put("Cookie", input.cookie()); if (input.basePath() != null && !input.basePath().isEmpty()) hmapP.put("Referer", input.portalRoot() + "/c/"); if (input.token() != null && !input.token().isEmpty()) hmapP.put("Authorization", "Bearer " + input.token()); input.streamHttp()!!.setDefaultRequestProperties(input.ownedHeaders(url) ?: hmapP) } } catch (eWIP: Exception) { diagnostics(eWIP) }
var loP: String = url.toLowerCase(); var stHP: MutableMap<String, String> = java.util.HashMap()
if (input.stalker()) { try { stHP.put("Accept", "*/*"); if (input.cookie() != null && !input.cookie().isEmpty()) stHP.put("Cookie", input.cookie()); stHP.put("X-User-Agent", "Model: MAG322; Link: Ethernet"); if (input.token() != null && !input.token().isEmpty()) stHP.put("Authorization", "Bearer " + input.token()) } catch (eH9P: Exception) { diagnostics(eH9P) } }
var stFP: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(8000).setReadTimeoutMs(8000).setAllowCrossProtocolRedirects(true).setUserAgent("Ultimate IPTV")
try { if (input.stalker() && !stHP.isEmpty()) stFP.setDefaultRequestProperties(input.ownedHeaders(url) ?: stHP) } catch (eH8P: Exception) { diagnostics(eH8P) }
var dsP: androidx.media3.datasource.DataSource.Factory = (if (input.stalker()) (androidx.media3.datasource.DefaultDataSource.Factory(context, stFP)) else (input.dataSource() ?: androidx.media3.datasource.DefaultDataSource.Factory(context))); if (loP.contains(".m3u8")) { var hfP: androidx.media3.exoplayer.hls.HlsMediaSource.Factory = androidx.media3.exoplayer.hls.HlsMediaSource.Factory(dsP); var msP: androidx.media3.exoplayer.source.MediaSource = hfP.createMediaSource(it0); if (resumePos > 0) pl!!.setMediaSource(msP, resumePos) else pl!!.setMediaSource(msP) } else { if (resumePos > 0) pl!!.setMediaItem(it0, resumePos) else pl!!.setMediaItem(it0) }; pl!!.prepare(); if (autoPlay) pl!!.play() else pl!!.playWhenReady = false } catch (e: Exception) { try { if (resumePos > 0) pl!!.setMediaItem(buildMediaItem(url), resumePos) else pl!!.setMediaItem(buildMediaItem(url)); pl!!.prepare(); if (autoPlay) pl!!.play() else pl!!.playWhenReady = false } catch (e2P: Exception) { diagnostics(e2P) } } }

}
