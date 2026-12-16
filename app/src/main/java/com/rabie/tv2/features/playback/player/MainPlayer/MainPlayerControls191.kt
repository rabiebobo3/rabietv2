package com.rabie.tv2.features.playback.player.MainPlayer

import com.rabie.tv2.R

import com.rabie.tv2.features.playback.binding.MainPlayerScope191

import android.content.DialogInterface;
import android.os.*;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.android.gms.cast.framework.*;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.rabie.tv2.core.contracts.XtreamCallback191;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import org.json.JSONArray;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.core.ui.getT

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.togglePlay() {
    try {
        val player = playbackResources191.exoPlayer ?: return
        // While create_link is pending the player has no item and playWhenReady is
        // not a reliable record of intent; the first press must still mean pause.
        val waitingLocalLink = novaSession191.novaOn9 && !castConnected191 &&
            novaLinkFlight9.pending(novaSession191.novaSeq9)
        val pause = if (waitingLocalLink) !novaSession191.localUserPaused191 else player.playWhenReady
        if (primaryLive151()) recoverySession191.liveUserPaused151 = pause
        if (novaSession191.novaOn9) novaSession191.localUserPaused191 = pause
        if (pause) player.pause() else {
            player.play()
            if (waitingLocalLink) novaLinkFlight9.resumeDeferred()
        }
    } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.seek(ms: Long) { if (playbackResources191.channelReady && getT(playbackResources191.currentCh).equals(      "live"      )) return; try { if (playbackResources191.exoPlayer != null) { var cur: Long = playbackResources191.exoPlayer!!.getCurrentPosition(); var dur: Long = playbackResources191.exoPlayer!!.getDuration(); var target: Long = cur + ms; if (target < 0) target = 0; if (dur > 0 && target > dur) target = dur - 1000; playbackResources191.exoPlayer!!.seekTo(target); } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.updateProgress() { var dur: Long = 0; var pos: Long = 0; try { if (playbackResources191.exoPlayer != null) { dur = playbackResources191.exoPlayer!!.getDuration(); pos = playbackResources191.exoPlayer!!.getCurrentPosition(); }; if (dur > 0 && playbackResources191.channelReady && !getT(playbackResources191.currentCh).equals(      "live"      )) { if (screenViews191.ready_seekBar) { screenViews191.seekBar.setMax(dur.toInt()); screenViews191.seekBar.setProgress(pos.toInt()); }; if (screenViews191.ready_tTime) screenViews191.tTime.setText(formatTime(pos) +       " / "       + formatTime(dur)); } } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; uiTasks191.handler.postDelayed(Runnable { updateProgress() }, 1000); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.formatTime(ms: Long): String { var s: Long = (ms / 1000) % 60; var m: Long = (ms / 60000) % 60; var h: Long = (ms / 3600000); var loc: java.util.Locale = java.util.Locale.US; return(if (h > 0) String.format(loc,       "%02d:%02d:%02d"      , h, m, s) else String.format(loc,       "%02d:%02d"      , m, s)); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.playNext() { var i: Int = catalogueScreenState.items.indexOf(playbackResources191.currentCh); if (i != -1 && i < catalogueScreenState.items.size - 1) playChannel(catalogueScreenState.items.get(i + 1), i + 1, true); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.playPrev() { var i: Int = catalogueScreenState.items.indexOf(playbackResources191.currentCh); if (i > 0) playChannel(catalogueScreenState.items.get(i - 1), i - 1, true); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.showOverlay() { if (!screenViews191.ready_overlay) return; screenViews191.overlay.setVisibility(View.VISIBLE); var isLive: Boolean = playbackResources191.channelReady && getT(playbackResources191.currentCh).equals(      "live"      ); var vis: Int = (if (isLive) View.GONE else View.VISIBLE); if (screenViews191.ready_vodControls) screenViews191.vodControls.setVisibility(vis); if (screenViews191.ready_seekBar) screenViews191.seekBar.setVisibility(vis); var btnRew: View = findViewById(R.id.btn_rew); if (btnRew != null) btnRew.setVisibility(vis); var btnFfwd: View = findViewById(R.id.btn_ffwd); if (btnFfwd != null) btnFfwd.setVisibility(vis); var btnPrev: View = findViewById(R.id.btn_prev_item); if (btnPrev != null) btnPrev.setVisibility(vis); var btnNext: View = findViewById(R.id.btn_next_item); if (btnNext != null) btnNext.setVisibility(vis); if (screenViews191.ready_tTime) screenViews191.tTime.setVisibility(vis); uiTasks191.handler.removeCallbacks(uiTasks191.hideOverlayRunnable); uiTasks191.handler.postDelayed(uiTasks191.hideOverlayRunnable, 6000); }
