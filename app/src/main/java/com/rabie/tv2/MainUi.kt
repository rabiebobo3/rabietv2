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
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.initFloatingPermanent() {
floatingPermanent = findViewById(R.id.floating_permanent);
floatingPermanentTitle = findViewById(R.id.floating_permanent_title);
if (isInit_floatingPermanent) {
floatingPermanent.setVisibility(View.VISIBLE);
floatingPermanent.setAlpha(0.6f);
if (isInit_floatingPermanentTitle) floatingPermanentTitle.setText(      "Rabie Pro"      );
floatingPermanent.setOnClickListener({ v ->  if (isInit_sidePanelFull && sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else showSidePanelFull(); });
floatingPermanent.setFocusable(false);
}
}

internal fun MainActivity.updateFloatingPermanent() {
if (isInit_floatingPermanentTitle) floatingPermanentTitle.setText(      "Rabie Pro"      );
if (isInit_floatingPermanent) { floatingPermanent.setVisibility(View.VISIBLE); floatingPermanent.setAlpha(0.6f); }
}

internal fun MainActivity.applyBackground(bgName: String) {
if (!isInit_rootLayout) rootLayout = findViewById(R.id.root_layout);
var resId: Int = backgroundMap.get(bgName) ?: 0
if (resId != null) { rootLayout.setBackgroundResource(resId); settingsPref.edit().putString(      "background"      , bgName).apply(); }
}

internal fun MainActivity.startSplashAnimation() {
try {
if (!isInit_splash) return
splash.alpha = 1f
splash.findViewById<View>(R.id.splash_logo_card)?.apply { scaleX = 1f; scaleY = 1f }
splash.findViewById<View>(R.id.splash_title)?.apply { alpha = 1f; translationY = 0f }
} catch (_: Exception) {}
}

internal fun MainActivity.setupSmallPlayerFocus() {
if (!isInit_smallPlayerContainer) return;
smallPlayerContainer.setFocusable(true);
smallPlayerContainer.setClickable(true);
smallPlayerContainer.setOnClickListener({ v ->
if (isInit_currentCh) toggleFull(true);
else { Toast.makeText(this,       "اختر قناة أولاً"      , Toast.LENGTH_SHORT).show(); if (isInit_rvI) rvI.requestFocus(); }
});
smallPlayerContainer.setOnFocusChangeListener({ v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.04f else 1f)).scaleY((if (hasFocus) 1.04f else 1f)).setDuration(140).start();
if (isInit_smallPlayerFocusHint) smallPlayerFocusHint.setVisibility((if (hasFocus) View.VISIBLE else View.GONE));
});
if (isInit_smallPV) { smallPV.setOnClickListener({ v ->  if (isInit_currentCh) toggleFull(true); }); smallPV.setFocusable(false); }
}

internal fun MainActivity.initSidePanelFull() {
sidePanelFull = findViewById(R.id.side_panel_full);
rvFullSide = findViewById(R.id.rv_full_side_channels);
spinnerFullGroups = findViewById(R.id.spinner_full_groups);
btnCloseSidePanel = findViewById(R.id.btn_close_side_panel);
btnShowSidePanel = findViewById(R.id.btn_show_side_panel);
if (!isInit_sidePanelFull) return;
sidePanelFull.setVisibility(View.GONE);
if (isInit_rvFullSide) rvFullSide.setLayoutManager(LinearLayoutManager(this));
if (isInit_spinnerFullGroups) {
spinnerFullGroups.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
 public override fun onItemSelected(p: AdapterView<*>, v: View, pos: Int, id: Long) {
try { var selected: String = p.getItemAtPosition(pos) as String; if (selected != null && !selected.equals(currentCat)) { currentCat = selected; refreshFullSideList(); } } catch (e: Exception) {}
}
 public override fun onNothingSelected(p: AdapterView<*>) {}
});
}
if (isInit_btnCloseSidePanel) btnCloseSidePanel.setOnClickListener({ v ->  hideSidePanelFull() });
if (isInit_btnShowSidePanel) btnShowSidePanel.setOnClickListener({ v ->  if (sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else showSidePanelFull(); });
}

internal fun MainActivity.focusCurrentInFullSide() {
try {
if (!isInit_rvFullSide) return;
var idx: Int = (if (isInit_currentCh && isInit_fullSideAdapter) fullSideAdapter.indexOf(currentCh) else -1)
var pos: Int = (if (idx >= 0) idx else 0)
var lm = (if (rvFullSide.getLayoutManager() is androidx.recyclerview.widget.LinearLayoutManager) rvFullSide.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager else null)
if (lm != null) lm.scrollToPositionWithOffset(pos,(if (rvFullSide.getHeight() > 0) rvFullSide.getHeight() / 3 else 200));
else rvFullSide.scrollToPosition(pos);
rvFullSide.postDelayed({ ->  try { var vh: RecyclerView.ViewHolder? = rvFullSide.findViewHolderForAdapterPosition(pos); if (vh != null) vh.itemView.requestFocus(); else rvFullSide.requestFocus(); } catch (e: Exception) {} }, 320);
} catch (e: Exception) {}
}

internal fun MainActivity.showSidePanelFull() {
if (!isInit_sidePanelFull) return;
sideExpandId = null;
refreshFullSideList();
focusCurrentInFullSide();
sidePanelFull.setVisibility(View.VISIBLE);
sidePanelFull.setAlpha(0f);
sidePanelFull.setTranslationX(400f);
sidePanelFull.animate().alpha(1f).translationX(0f).setDuration(280).setInterpolator(android.view.animation.DecelerateInterpolator()).start();
handler.postDelayed({ ->  if (isInit_rvFullSide) rvFullSide.requestFocus(); }, 300);
}

internal fun MainActivity.hideSidePanelFull() {
if (!isInit_sidePanelFull) return;
sidePanelFull.animate().alpha(0f).translationX(400f).setDuration(220).withEndAction({ ->  sidePanelFull.setVisibility(View.GONE) }).start();
if (isInit_fullCont) fullCont.requestFocus();
}

internal fun MainActivity.refreshFullSideList() {
try {
var list: MutableList<Ch> = ArrayList()
var ctS: String = (if ((isInit_currentCh && currentCh.streamType != null && !currentCh.streamType.isEmpty())) currentCh.streamType else ((if (!isInit_currentCh)     "live"     else getT(currentCh))))
var vodSide: Boolean = isInit_currentCh && (      "movie"      .equals(ctS) ||       "episode"      .equals(ctS) ||       "series"      .equals(ctS))
if (vodSide) {
if (sideExpandId != null) { var epsX: MutableList<Ch>? = collectSideEpisodes(sideExpandId!!); if (!epsX!!.isEmpty()) list.addAll(epsX); else sideExpandId = null; }
if (list.isEmpty() &&       "episode"      .equals(ctS) && currentCh.movieId != null && !currentCh.movieId.isEmpty()) { for (c in databaseSnapshot136()) if (      "episode"      .equals(c.streamType) && currentCh.movieId.equals(c.movieId) && !c.isDeleted && (!isKidsMode || !isAdultContent(c))) list.add(c); }
if (list.isEmpty()) { var srcV: MutableList<Ch>? = ((if (    "movie"      .equals(ctS)) movie else series)).get(currentCh.g); if (srcV != null) for (c in CatalogueSafety136.snapshot(srcV)) if (!c.isDeleted && (!isKidsMode || !isAdultContent(c))) list.add(c); if (list.isEmpty()) for (c in databaseSnapshot136()) if (c.g != null && c.g.equals(currentCh.g) && !c.isDeleted && ((if (    "movie"      .equals(ctS))     "movie"      .equals(c.streamType) else     "series"      .equals(c.streamType))) && (!isKidsMode || !isAdultContent(c))) list.add(c); }
}
else if (!currentPid.equals(      "root"      )) { for (c in databaseSnapshot136()) if (c.pid.equals(currentPid) && !c.isDeleted && (!isKidsMode || !isAdultContent(c))) list.add(c); }
else {
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
if (deletedGroups.contains(currentCat)) { if (isInit_rvFullSide) rvFullSide.setAdapter(this@refreshFullSideList.FullSideAdapter(ArrayList())); return; }
var src: MutableList<Ch> = target.get(currentCat) ?: ArrayList<Ch>()
if (src != null) for (c in src) if (!isKidsMode || !isAdultContent(c)) list.add(c);
if (list.isEmpty()) for (c in databaseSnapshot136()) if (c.g.equals(currentCat) && c.pid.equals(      "root"      ) && !c.isDeleted && getT(c).equals(currentMode) && (!isKidsMode || !isAdultContent(c))) list.add(c);
}
Collections.sort(list, { a,b ->  Integer.compare(a!!.order,b.order) });
if (isInit_rvFullSide) { fullSideAdapter = this@refreshFullSideList.FullSideAdapter(list); rvFullSide.setAdapter(fullSideAdapter); }
if (isInit_spinnerFullGroups) {
var groups: MutableList<String> = ArrayList()
if (isStalkerServer()) {
if (currentMode.equals(      "movie"      )) { for (v in stalkerMovieCategories.values) if (!deletedGroups.contains(v)) groups.add(v); }
else if (currentMode.equals(      "series"      )) { for (v in stalkerSeriesCategories.values) if (!deletedGroups.contains(v)) groups.add(v); }
else { for (k in catalogueSnapshot136(live).keys) if (!deletedGroups.contains(k)) groups.add(k); }
} else {
var target: Map<String, MutableList<Ch>> = (if (currentMode.equals(      "movie"      )) movie else ((if (currentMode.equals(      "series"      )) series else live)))
for (k in catalogueSnapshot136(target).keys) if (!deletedGroups.contains(k)) groups.add(k);
}
if (isKidsMode) { var filteredGroups: MutableList<String> = ArrayList(); for (g in groups) { var hasAdult: Boolean = false; for (kw in arrayOf<String>(      "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      )) if (g.toLowerCase().contains(kw)) { hasAdult = true; break; }; if (!hasAdult) filteredGroups.add(g); }; groups = filteredGroups; }
if (!groups.isEmpty()) {
var adapter: ArrayAdapter<String> = ArrayAdapter(this, android.R.layout.simple_spinner_item, groups)
adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
spinnerFullGroups.setAdapter(adapter);
var idx: Int = groups.indexOf(currentCat)
if (idx >=0) spinnerFullGroups.setSelection(idx);
}
}
} catch (e: Exception) { addDebug(      "refreshFullSideList error: "       + e.message); }
}

internal fun MainActivity.zapCardShow116(nm: String, logo: String) {
// v134 — البطاقة الغاطسة تلغت نهائيا: التبديل فوق الفيديو الحي بلا غطاء
}

internal fun MainActivity.zapCardHide116() { try { handler.removeCallbacks(zapHideRun116); if (zapCard116 != null) zapCard116!!.setVisibility(android.view.View.GONE) } catch (eZH2: Exception) {} }

internal fun MainActivity.initializeUI() {
splash = findViewById(R.id.splash_screen);
mainUI = findViewById(R.id.main_ui_container);
leftSide = findViewById(R.id.left_side_container);
fullChLogo = findViewById(R.id.full_ch_logo);
tFullChName = findViewById(R.id.full_ch_name);
tFullDesc = findViewById(R.id.full_ch_desc);
fullFavBtn = findViewById(R.id.full_fav_btn);
smallPV = findViewById(R.id.small_player);
try { smallPV.setKeepContentOnPlayerReset(false); smallPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) {}
catLoadOverlay = findViewById(R.id.cat_loading_overlay);
try { var btT: android.widget.TextView = findViewById(R.id.btn_tools); if (btT != null) btT.setOnClickListener({ v -> try { showToolsDialog() } catch (eTT: Exception) {} }) } catch (eBT: Exception) {}
try { var btQ: android.widget.TextView = findViewById(R.id.btn_quality); if (btQ != null) btQ.setOnClickListener({ v -> try { showQualityDialog() } catch (eTQ: Exception) {} }) } catch (eBQ: Exception) {}
buildToolsButton();
try { dataSaver = settingsPref.getBoolean("data_saver", false); if (dataSaver) smartQLevel = 3 } catch (eDS: Exception) {}
try { userQ = settingsPref.getInt("user_q", -1); if (userQ >= 0) smartQLevel = userQ } catch (eUQ: Exception) {}
catLoadLabel = findViewById(R.id.txt_cat_load_label); catLoadPct = findViewById(R.id.txt_cat_load_pct); catLoadBar = findViewById(R.id.bar_cat_load); if (isInit_catLoadOverlay) catLoadOverlay.setVisibility(View.GONE);
fullPV = findViewById(R.id.full_player); fullPV.setPlayer(null);
try { fullPV.setKeepContentOnPlayerReset(false); fullPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) {}
try { smallPV.setKeepContentOnPlayerReset(false); smallPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) {}
fullCont = findViewById(R.id.full_container);
overlay = findViewById(R.id.overlay_full);
tTime = findViewById(R.id.txt_time);
seekBar = findViewById(R.id.full_seekbar);
vodControls = findViewById(R.id.vod_controls);
ps = findViewById(R.id.loading_s);
pf = findViewById(R.id.loading_f);
btnPP = findViewById(R.id.btn_play_pause);
rvG = findViewById(R.id.rv_groups);
try { rvG.setItemAnimator(null); rvG.setHasFixedSize(true); rvG.setItemViewCacheSize(14); } catch (e: Exception) {}
rvI = findViewById(R.id.rv_items);
try { rvI.setItemAnimator(null); rvI.setHasFixedSize(true); rvI.setItemViewCacheSize(16); } catch (e: Exception) {}
tTitle = findViewById(R.id.txt_title);
tDesc = findViewById(R.id.txt_description);
tRating = findViewById(R.id.txt_rating);
tYear = findViewById(R.id.txt_year);
tResumeInfo = findViewById(R.id.txt_resume_info);
tFullResume = findViewById(R.id.full_resume_text);
floatingText = findViewById(R.id.floating_text);
rootLayout = findViewById(R.id.root_layout);
edtSearchMain = findViewById(R.id.edt_search_main);
smallPlayerContainer = findViewById(R.id.small_player_container);
smallPlayerFocusHint = findViewById(R.id.small_player_focus_hint);
btnClearSearch = findViewById(R.id.btn_clear_search);
if (isInit_rvG) rvG.setLayoutManager(LinearLayoutManager(this));
}

internal fun MainActivity.setupEventListeners() {
if (isInit_seekBar) {
seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
 public override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {if (fromUser && isInit_currentCh && !getT(currentCh).equals(      "live"      )) { if (exoPlayer != null) exoPlayer!!.seekTo(progress.toLong()); } }
 public override fun onStartTrackingTouch(seekBar: SeekBar) {handler.removeCallbacks(hideOverlayRunnable); }
 public override fun onStopTrackingTouch(seekBar: SeekBar) {showOverlay(); }
});
seekBar.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
if (event.getAction() != KeyEvent.ACTION_DOWN) return@OnKeyListener true;
if (!isInit_currentCh || getT(currentCh).equals(      "live"      )) return@OnKeyListener true;
var curr: Long = (if (exoPlayer != null) exoPlayer!!.getCurrentPosition() else 0)
if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { seek(-10000); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { seek(10000); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { togglePlay(); showOverlay(); return@OnKeyListener true; }
if (keyCode == KeyEvent.KEYCODE_DPAD_UP) { if (isInit_btnPP) btnPP.requestFocus(); showOverlay(); return@OnKeyListener true; }
return@OnKeyListener false;
});
}
var settingsBtn: View = findViewById(R.id.btn_settings); if (settingsBtn != null) settingsBtn.setOnClickListener({ v ->  showSettingsMenu() })
if (isInit_btnPP) btnPP.setOnClickListener({ v ->  togglePlay(); showOverlay(); });
var btnRew: View = findViewById(R.id.btn_rew); if (btnRew != null) btnRew.setOnClickListener({ v ->  seek(-10000); showOverlay(); })
var btnFfwd: View = findViewById(R.id.btn_ffwd); if (btnFfwd != null) btnFfwd.setOnClickListener({ v ->  seek(10000); showOverlay(); })
var btnNext: View = findViewById(R.id.btn_next_item); if (btnNext != null) btnNext.setOnClickListener({ v ->  playNext(); showOverlay(); })
var btnPrev: View = findViewById(R.id.btn_prev_item); if (btnPrev != null) btnPrev.setOnClickListener({ v ->  playPrev(); showOverlay(); })
var btnDlna: View = findViewById(R.id.btn_dlna); if (btnDlna != null) btnDlna.setOnClickListener({ v ->  if (isInit_currentCh) try { if (isInit_currentCh && !currentCh.u.isEmpty()) dlnaDiscoverAndPlay(currentCh.u, currentCh.n) else Toast.makeText(this, "اختر قناة أولاً", Toast.LENGTH_SHORT).show() } catch (eDL: Exception) {} })
var btnAspect: View = findViewById(R.id.btn_aspect); if (btnAspect != null) btnAspect.setOnClickListener({ v ->  cycleAspect() })
if (isInit_fullCont) fullCont.setOnClickListener({ v ->  if (isInit_sidePanelFull && sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else { showOverlay(); } });
if (isInit_fullFavBtn) fullFavBtn.setOnClickListener({ v ->  toggleFav(); showOverlay(); });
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
if (isInit_rvI) rvI.setNextFocusLeftId(R.id.rv_groups);
if (isInit_rvG) rvG.setNextFocusRightId(R.id.rv_items);
} catch (e: Exception) {}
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

internal fun MainActivity.hideSystemUI() { try { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN); } catch (e: Exception) {} }

internal fun MainActivity.showLoading(show: Boolean) { if(!show && primaryLive151() && liveGate151.since>=0) return; if (!show) finishCatLoading(); runOnUiThread({ ->  try { if (isInit_ps) ps.setVisibility((if (show) View.VISIBLE else View.GONE)); if (isInit_pf) pf.setVisibility((if (show) View.VISIBLE else View.GONE)); } catch (e: Exception) {} }); }

internal fun MainActivity.startCatLoading(label: String) { runOnUiThread({ ->  try { if (!isInit_catLoadOverlay) return@runOnUiThread; if (isInit_catLoadLabel) catLoadLabel.setText(label); loadShownPct = 0; loadTargetCap = 32; loadBumps = 0; if (isInit_catLoadBar) catLoadBar.setProgress(0); if (isInit_catLoadPct) catLoadPct!!.setText(      "0%"      ); catLoadOverlay.setVisibility(View.VISIBLE); startLoadTicker(); } catch (e: Exception) {} }); }

internal fun MainActivity.bumpCatLoading() { loadBumps++; loadTargetCap = Math.min(92, 32 + loadBumps * 12); }

internal fun MainActivity.finishCatLoading() { if (!isInit_catLoadOverlay) return; runOnUiThread({ ->  try { if (catLoadOverlay.getVisibility() != View.VISIBLE) return@runOnUiThread; stopLoadTicker(); loadShownPct = 100; if (isInit_catLoadPct) catLoadPct!!.setText(      "100%"      ); if (isInit_catLoadBar) catLoadBar.setProgress(100); handler.postDelayed({ ->  try { if (isInit_catLoadOverlay) catLoadOverlay.setVisibility(View.GONE); } catch (e: Exception) {} }, 260); } catch (e: Exception) {} }); }

internal fun MainActivity.startLoadTicker() { stopLoadTicker(); loadPctTicker = object : Runnable {override fun run() { try { if (!isInit_catLoadOverlay || catLoadOverlay.getVisibility() != View.VISIBLE) return; if (loadShownPct < loadTargetCap) { loadShownPct += Math.max(1, (loadTargetCap - loadShownPct) / 5); if (loadShownPct > loadTargetCap) loadShownPct = loadTargetCap; if (isInit_catLoadPct) catLoadPct!!.setText(loadShownPct.toString() +       "%"      ); if (isInit_catLoadBar) catLoadBar.setProgress(loadShownPct); }; handler.postDelayed(loadPctTicker!!, 140); } catch (e: Exception) {} } }; handler.postDelayed(loadPctTicker!!, 140); }

internal fun MainActivity.stopLoadTicker() { try { if (loadPctTicker != null) handler.removeCallbacks(loadPctTicker!!); } catch (e: Exception) {} }

internal fun MainActivity.startFloatingTextTimer() { stopFloatingTextTimer(); handler.postDelayed(floatingTextLoop, 20 * 60 * 1000); }

internal fun MainActivity.stopFloatingTextTimer() { handler.removeCallbacks(floatingTextLoop); handler.removeCallbacks(hideFloatingTextRunnable); if (isInit_floatingText) { floatingText.setVisibility(View.GONE); floatingText.setAlpha(0f); } }

internal fun MainActivity.showFloatingText() { if (!isInit_floatingText || !isInit_fullCont || fullCont.getVisibility() != View.VISIBLE) return; handler.removeCallbacks(hideFloatingTextRunnable); floatingText.setVisibility(View.VISIBLE); floatingText.setAlpha(0f); floatingText.setScaleX(0.6f); floatingText.setScaleY(0.6f); floatingText.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).setInterpolator(android.view.animation.OvershootInterpolator(1.2f)).withEndAction({ ->  handler.postDelayed(hideFloatingTextRunnable, 10000) }).start(); }
