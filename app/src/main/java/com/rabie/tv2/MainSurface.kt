package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import com.rabie.tv2.MainActivity.Ch
import com.rabie.tv2.MainActivity.Server
import com.rabie.tv2.MainActivity.XtreamCallback
import com.rabie.tv2.MainActivity.ServerItem
import com.rabie.tv2.MainActivity.RefreshView156
import com.rabie.tv2.MainActivity.FullSideAdapter
import com.rabie.tv2.MainActivity.GroupAdapter
import com.rabie.tv2.MainActivity.ItemAdapter
import com.rabie.tv2.MainActivity.ManageAdapter
import com.rabie.tv2.MainActivity.ServerAdapter

// ═══════════════════════════════════════════════════════════════════
// MainSurface.kt — تبديل الشاشة الصغيرة/الكبيرة وربط السطح
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.applyBoxN(v: androidx.media3.ui.PlayerView, rm: Int, ratio: Float) {
try {
try { v.setResizeMode(rm) } catch (eA0: Exception) {}
var par: android.view.View? = try { v.getParent() as? android.view.View } catch (eA1: Exception) { null }
var lp: android.widget.FrameLayout.LayoutParams? = try { v.getLayoutParams() as? android.widget.FrameLayout.LayoutParams } catch (eA2: Exception) { null }
if (lp == null) return
if (ratio <= 0f) {
try { lp.width = android.widget.FrameLayout.LayoutParams.MATCH_PARENT; lp.height = android.widget.FrameLayout.LayoutParams.MATCH_PARENT; v.setLayoutParams(lp) } catch (eA3: Exception) {}
try { v.requestLayout(); v.invalidate() } catch (eA4: Exception) {}
return
}
var pw: Int = try { par!!.getWidth() } catch (eA5: Exception) { 0 }
var ph: Int = try { par!!.getHeight() } catch (eA6: Exception) { 0 }
if (pw <= 0 || ph <= 0) { pw = getResources().getDisplayMetrics().widthPixels; ph = getResources().getDisplayMetrics().heightPixels }
var nw: Int = pw; var nh: Int = pw
try { nh = (pw / ratio).toInt() } catch (eA7: Exception) {}
if (nh > ph) { nh = ph; nw = (ph * ratio).toInt() }
try { lp.width = nw; lp.height = nh; v.setLayoutParams(lp) } catch (eA8: Exception) {}
try { v.requestLayout(); v.invalidate() } catch (eA9: Exception) {}
} catch (eAB: Exception) {}
}

internal fun MainActivity.applyResizeN() {
try {
var rm: Int = aspectMode()
try { applyBoxN(smallPV, rm, 0f) } catch (eAA: Exception) {}
try { applyBoxN(fullPV, rm, 0f) } catch (eAB2: Exception) {}
} catch (eAR: Exception) {}
}

internal fun MainActivity.surfaceOK(pvv: androidx.media3.ui.PlayerView?): Boolean {
try {
if (pvv == null) return false
var sv: android.view.TextureView? = pvv.getVideoSurfaceView() as? android.view.TextureView
if (sv != null) return sv.isAvailable()
} catch (eSR: Exception) {}
return false
}

internal fun MainActivity.surfaceReadyN(v: androidx.media3.ui.PlayerView?): Boolean { try { if (v == null) return false; var sv: android.view.TextureView? = v.getVideoSurfaceView() as? android.view.TextureView; if (sv != null) return sv.isAvailable() } catch (eSR: Exception) {}; return false }

// نقل NovaPlay حرفياً: switchTargetView فوري + إعادة تأكيد ×4 كل 150ms (كل إعادة تُصلح ما فات)
internal fun MainActivity.moveSurfaceN(toFull: Boolean) {
try {
if (exoPlayer == null || !isInit_smallPV || !isInit_fullPV) return
var pp: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var from: androidx.media3.ui.PlayerView = (if (toFull) smallPV else fullPV)
var to: androidx.media3.ui.PlayerView = (if (toFull) fullPV else smallPV)
try {
var bound: Boolean = false
try { bound = (to.getPlayer() === pp) } catch (eB0: Exception) {}
if (bound) { try { to.requestLayout() } catch (eR0: Exception) {}; return }
try { androidx.media3.ui.PlayerView.switchTargetView(pp!!, from, to) } catch (eSW: Exception) { try { to.setPlayer(pp) } catch (eT1: Exception) {}; try { from.setPlayer(null) } catch (eT2: Exception) {} }
} catch (eM: Exception) {
try { to.setPlayer(pp) } catch (eT3: Exception) {}
try { from.setPlayer(null) } catch (eT4: Exception) {}
}
try { to.requestLayout() } catch (eR1: Exception) {}
try { to.invalidate() } catch (eR2: Exception) {}
try { applyBoxN(to, aspectMode(), 0f) } catch (eR3: Exception) {}
} catch (eO: Exception) {}
}

internal fun MainActivity.moveWhenReadyN(toFull: Boolean, tries: Int) {
try {
moveSurfaceN(toFull)
try { ((if (toFull) fullPV else smallPV)).invalidate() } catch (eI0: Exception) {}
if (tries < 3) handler.postDelayed({ -> try { moveWhenReadyN(toFull, tries + 1) } catch (eM1: Exception) {} }, 150)
} catch (eM2: Exception) {}
}

// rebind8465 حرفياً: ربط السطح مباشرة بتجاوز PlayerView
internal fun MainActivity.rebindN(why: String): Boolean {
return try {
if (exoPlayer == null) return false
var pp: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var v: androidx.media3.ui.PlayerView = (if (stayFull || (isInit_fullPV && fullPV.getVisibility() == View.VISIBLE)) fullPV else smallPV)
try { pp!!.setVideoSurface(null) } catch (eS0: Exception) {}
var bound: Boolean = false
try {
var sv: android.view.TextureView? = v.getVideoSurfaceView() as? android.view.TextureView
if (sv != null) { pp!!.setVideoTextureView(sv); bound = true }
} catch (eS1: Exception) {}
try { v.requestLayout(); v.invalidate() } catch (eS2: Exception) {}
try { applyBoxN(v, aspectMode(), 0f) } catch (eS3: Exception) {}
bound
} catch (eR9: Exception) { false }
}

internal fun MainActivity.swapWatchN(tag: String) {
try {
if (exoPlayer == null) return
var pp: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var my: Int = ++swapN9
handler.postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp) return@postDelayed
if (pp == null || !pp!!.isPlaying() || pp!!.getPlaybackState() != androidx.media3.common.Player.STATE_READY) return@postDelayed
var pos1: Long = 0
try { pos1 = pp!!.getCurrentPosition() } catch (eP0: Exception) {}
handler.postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp) return@postDelayed
if (pp == null || !pp!!.isPlaying() || pp!!.getPlaybackState() != androidx.media3.common.Player.STATE_READY) return@postDelayed
var adv: Long = 0
try { adv = pp!!.getCurrentPosition() - pos1 } catch (eP1: Exception) {}
if (adv >= 120L) return@postDelayed
rebindN(tag + " (لا تقدم " + adv + "ms)")
handler.postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp || pp == null) return@postDelayed
if (pp!!.isPlaying() && pp!!.getPlaybackState() == androidx.media3.common.Player.STATE_READY) { var adv2: Long = 0; try { adv2 = pp!!.getCurrentPosition() - pos1 } catch (eP2: Exception) {}; if (adv2 < 200L) { if (System.currentTimeMillis() < noRelinkUntil9) { try { rebindN(tag + " (تثبيت بعد التبديل)") } catch (eR1: Exception) {} } else { try { reprepareCurrent() } catch (eR1: Exception) {} } } }
} catch (eE2: Exception) {}
}, 2500)
} catch (eE1: Exception) {}
}, 1600)
} catch (eE0: Exception) {}
}, 400)
} catch (eW: Exception) {}
}

internal fun MainActivity.toggleSwapN(toFull: Boolean) {
try {
switchQuietUntil = System.currentTimeMillis() + 2600L
noRelinkUntil9 = System.currentTimeMillis() + 12000L
try { stallCount = 0; stallStage = 0; bufferingStartTime = 0; smartLowStreak = 0 } catch (eQ0: Exception) {}
} catch (eQ9: Exception) {}
bridge9(toFull, "تبديل")
}

internal fun MainActivity.toggleFull(full: Boolean) {
if (full) {
stayFull = true; try { if (toolsBtn != null) toolsBtn!!.setVisibility(View.VISIBLE); if (speedChip != null) speedChip!!.setVisibility(View.VISIBLE) } catch (eT1: Exception) {}
startFloatingTextTimer(); startHeartbeat();
if (exoPlayer != null) { savedPosition = exoPlayer!!.getCurrentPosition(); savedIsPlaying = exoPlayer!!.isPlaying(); }
if (isInit_mainUI) mainUI.setVisibility(View.GONE);

try { if (android.os.Build.VERSION.SDK_INT >= 30) { getWindow().setDecorFitsSystemWindows(false); var icW: android.view.WindowInsetsController? = getWindow().getInsetsController(); if (icW != null) { icW.hide(android.view.WindowInsets.Type.systemBars()); icW.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE) } } else { var dv: View = getWindow().getDecorView(); dv.setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION) } } catch (eIm: Exception) {}
if (isInit_fullCont) fullCont.setVisibility(View.VISIBLE);
try { if (isInit_fullPV) fullPV.setVisibility(View.VISIBLE) } catch (eFV: Exception) {}
toggleSwapN(true)
try { if (isInit_fullPV) fullPV.setResizeMode(aspectMode()) } catch (e: Exception) {}
if (exoPlayer != null) { exoPlayer!!.play() }
showOverlay(); refreshFullSideList(); if (isInit_fullCont) fullCont.requestFocus();
} else {
stayFull = false; try { if (toolsBtn != null) toolsBtn!!.setVisibility(View.GONE); if (speedChip != null) speedChip!!.setVisibility(View.GONE) } catch (eT2: Exception) {}
stopFloatingTextTimer();
if (exoPlayer != null) { savedPosition = exoPlayer!!.getCurrentPosition(); savedIsPlaying = exoPlayer!!.isPlaying(); }
if (isInit_fullCont) fullCont.setVisibility(View.GONE);
if (isInit_mainUI) mainUI.setVisibility(View.VISIBLE);
if (isInit_sidePanelFull) sidePanelFull.setVisibility(View.GONE);
toggleSwapN(false)
if (exoPlayer != null) { if (savedIsPlaying) exoPlayer!!.play(); }
if (isInit_rvI) handler.postDelayed({ ->
try {
if (lastPlayedChannelId != null && !lastPlayedChannelId.isEmpty()) {
for (idx in 0 until currentItems.size) if (lastPlayedChannelId.equals(currentItems.get(idx).id)) { rvI.scrollToPosition(idx); var v: View? = rvI.getLayoutManager()!!.findViewByPosition(idx); if (v != null) v.requestFocus(); break; }
} else rvI.requestFocus();
} catch (e: Exception) {}
}, 200);
}
}
