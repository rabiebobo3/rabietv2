package com.rabie.tv2.features.main.ui.MainUi
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.core.ui.getT
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.features.dlna.live.dlnaDiscoverAndPlay
import com.rabie.tv2.features.library.toggleFav
import com.rabie.tv2.features.main.binding.MainUiScope191
import com.rabie.tv2.features.main.navigation.setMode
import com.rabie.tv2.features.main.navigation.setupVodRemoteControl
import com.rabie.tv2.features.main.ui.showSettingsMenu
import com.rabie.tv2.features.playback.player.MainPlayer.cycleAspect
import com.rabie.tv2.features.playback.player.MainPlayer.playNext
import com.rabie.tv2.features.playback.player.MainPlayer.playPrev
import com.rabie.tv2.features.playback.player.MainPlayer.seek
import com.rabie.tv2.features.playback.player.MainPlayer.showOverlay
import com.rabie.tv2.features.playback.player.MainPlayer.togglePlay
import com.rabie.tv2.R
import java.io.*;
import java.util.*;

// ═══════════════════════════════════════════════════════════════════
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.setupEventListeners() {
if (screenViews191.ready_seekBar) {
screenViews191.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
 public override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {if (fromUser && playbackResources191.channelReady && !getT(playbackResources191.currentCh).equals(      "live"      )) { if (playbackResources191.exoPlayer != null) playbackResources191.exoPlayer!!.seekTo(progress.toLong()); } }
 public override fun onStartTrackingTouch(seekBar: SeekBar) {uiTasks191.handler.removeCallbacks(uiTasks191.hideOverlayRunnable); }
 public override fun onStopTrackingTouch(seekBar: SeekBar) {showOverlay(); }
});
screenViews191.seekBar.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
if (event.getAction() != KeyEvent.ACTION_DOWN) return@OnKeyListener true;
if (!playbackResources191.channelReady || getT(playbackResources191.currentCh).equals(      "live"      )) return@OnKeyListener true;
var curr: Long = (if (playbackResources191.exoPlayer != null) playbackResources191.exoPlayer!!.getCurrentPosition() else 0)
if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { seek(-10000); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { seek(10000); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { togglePlay(); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_UP) { if (screenViews191.ready_btnPP) screenViews191.btnPP.requestFocus(); showOverlay(); return@OnKeyListener true; }
return@OnKeyListener false;
});
}
var settingsBtn: View = findViewById(R.id.btn_settings); if (settingsBtn != null) settingsBtn.setOnClickListener({ v ->  showSettingsMenu() })
if (screenViews191.ready_btnPP) screenViews191.btnPP.setOnClickListener({ v ->  togglePlay(); showOverlay(); })
var btnRew: View = findViewById(R.id.btn_rew); if (btnRew != null) btnRew.setOnClickListener({ v ->  seek(-10000); showOverlay(); })
var btnFfwd: View = findViewById(R.id.btn_ffwd); if (btnFfwd != null) btnFfwd.setOnClickListener({ v ->  seek(10000); showOverlay(); })
var btnNext: View = findViewById(R.id.btn_next_item); if (btnNext != null) btnNext.setOnClickListener({ v ->  playNext(); showOverlay(); })
var btnPrev: View = findViewById(R.id.btn_prev_item); if (btnPrev != null) btnPrev.setOnClickListener({ v ->  playPrev(); showOverlay(); })
var btnDlna: View = findViewById(R.id.btn_dlna); if (btnDlna != null) btnDlna.setOnClickListener({ v ->  if (playbackResources191.channelReady) try { if (playbackResources191.channelReady && !playbackResources191.currentCh.u.isEmpty()) dlnaDiscoverAndPlay(playbackResources191.currentCh.u, playbackResources191.currentCh.n) else Toast.makeText(this, "اختر قناة أولاً", Toast.LENGTH_SHORT).show() } catch (eDL: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eDL) } })
var btnAspect: View = findViewById(R.id.btn_aspect); if (btnAspect != null) btnAspect.setOnClickListener({ v ->  cycleAspect() })
if (screenViews191.ready_fullCont) screenViews191.fullCont.setOnClickListener({ v ->  if (screenViews191.ready_sidePanelFull && screenViews191.sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else { showOverlay(); } })
if (screenViews191.ready_fullFavBtn) screenViews191.fullFavBtn.setOnClickListener({ v ->  toggleFav(); showOverlay(); })
var btnToggleFav: View = findViewById(R.id.btn_toggle_fav); if (btnToggleFav != null) btnToggleFav.setOnClickListener({ v ->  toggleFav() })
// تثبيت الفوكس: مسار حتمي بين القوائم والمشغل الصغير والمفضلة (بلا قفزات)
try {
var smallCont: View = findViewById(R.id.small_player_container)
if (smallCont != null) {
smallCont.setNextFocusDownId(R.id.btn_toggle_fav);
smallCont.setNextFocusUpId(R.id.rv_items);
smallCont.setNextFocusRightId(R.id.rv_items);
}
if (btnToggleFav != null) {
btnToggleFav.setNextFocusUpId(R.id.small_player_container);
btnToggleFav.setNextFocusDownId(R.id.btn_toggle_fav);
btnToggleFav.setNextFocusRightId(R.id.rv_items);
btnToggleFav.setNextFocusLeftId(R.id.btn_toggle_fav);
}
if (screenViews191.ready_rvI) screenViews191.rvI.setNextFocusLeftId(R.id.rv_groups);
if (screenViews191.ready_rvG) screenViews191.rvG.setNextFocusRightId(R.id.rv_items);
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
var tabLive: View = findViewById(R.id.tab_live); if (tabLive != null) tabLive.setOnClickListener({ v ->  setMode(      "live"      ) })
var tabMovie: View = findViewById(R.id.tab_movie); if (tabMovie != null) tabMovie.setOnClickListener({ v ->  setMode(      "movie"      ) })
var tabSeries: View = findViewById(R.id.tab_series); if (tabSeries != null) tabSeries.setOnClickListener({ v ->  setMode(      "series"      ) })
var tabFav: View = findViewById(R.id.tab_fav); if (tabFav != null) tabFav.setOnClickListener({ v ->  setMode(      "fav"      ) })
var tabHistory: View = findViewById(R.id.tab_history); if (tabHistory != null) tabHistory.setOnClickListener({ v ->  setMode(      "history"      ) })
var ctrlFocus: View.OnFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->  v.animate().scaleX((if (hasFocus) 1.15f else 1f)).scaleY((if (hasFocus) 1.15f else 1f)).setDuration(120).start(); if (hasFocus) showOverlay(); }
var ctrlIds: IntArray = intArrayOf(R.id.btn_play_pause, R.id.btn_rew, R.id.btn_ffwd, R.id.btn_prev_item, R.id.btn_next_item, R.id.btn_dlna, R.id.btn_aspect, R.id.full_fav_btn, R.id.btn_show_side_panel, R.id.media_route_button, R.id.full_seekbar)
for (id in ctrlIds) { var b: View = findViewById(id!!); if (b != null) { b.setFocusable(true); b.setOnFocusChangeListener(ctrlFocus); } }
setupVodRemoteControl();
}
