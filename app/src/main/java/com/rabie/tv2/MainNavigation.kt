package com.rabie.tv2
import android.content.Context.INPUT_METHOD_SERVICE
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
// MainNavigation.kt — التنقل: الأوضاع، المعرض، المجلدات، الرجوع، الريموت
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.handleHomeIntent() {
try {
var it: Intent = getIntent()
if (it == null) return;
var mode: String? = it.getStringExtra(      "home_mode"      )
var action: String? = it.getStringExtra(      "home_action"      )
if (mode != null && !mode!!.trim()!!.isEmpty()) pendingHomeMode = mode!!.trim();
if (action != null && !action!!.trim()!!.isEmpty()) {
pendingHomeAction = action!!.trim();
if(pendingHomeAction=="refresh_cache151" || pendingHomeAction=="refresh_network151" || pendingHomeAction=="refresh") {
val network=pendingHomeAction!="refresh_cache151"
handler.postDelayed({refreshFromHome151(network)},400)
} else if (pendingHomeAction.equals(      "settings"      )) {
handler.postDelayed({ ->  try { showSettingsMenu(); } catch (e: Exception) {} }, 2300);
} else if (pendingHomeAction.equals(      "servers"      ) || pendingHomeAction.equals(      "cloud"      )) {
handler.postDelayed({ ->  try { showCloudServersDialog(); } catch (e: Exception) {} }, 2300);
}
}
try { it.removeExtra(      "home_mode"      ); it.removeExtra(      "home_action"      ); } catch (e: Exception) {}
} catch (e: Exception) {}
}

internal fun MainActivity.clearDisplayedContent() { try { synchronized(database) { database.clear() }; synchronized(live) { live.clear() }; synchronized(movie) { movie.clear() }; synchronized(series) { series.clear() }; try { setModeAfterLoad() } catch (eS: Exception) {} } catch (e: Exception) {} }

internal fun MainActivity.setupRemoteControl() {
var tabDownListener: View.OnKeyListener = View.OnKeyListener { v, keyCode, event ->
if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
if (isInit_smallPlayerContainer && smallPlayerContainer.getVisibility() == View.VISIBLE) { smallPlayerContainer.requestFocus(); return@OnKeyListener true; }
if (isInit_rvG) rvG.requestFocus(); return@OnKeyListener true;
}
return@OnKeyListener false;
};
var tl: View = findViewById(R.id.tab_live); if (tl != null) tl.setOnKeyListener(tabDownListener)
var tm: View = findViewById(R.id.tab_movie); if (tm != null) tm.setOnKeyListener(tabDownListener)
var ts: View = findViewById(R.id.tab_series); if (ts != null) ts.setOnKeyListener(tabDownListener)
// Improve VOD controls focus
try {
var focusScale: View.OnFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.15f else 1f)).scaleY((if (hasFocus) 1.15f else 1f)).setDuration(120).start();
if (hasFocus) showOverlay();
};
var allControlIds: IntArray = intArrayOf(R.id.btn_play_pause, R.id.btn_rew, R.id.btn_ffwd, R.id.btn_prev_item, R.id.btn_next_item, R.id.btn_dlna, R.id.btn_aspect, R.id.full_fav_btn, R.id.btn_show_side_panel, R.id.media_route_button, R.id.full_seekbar, R.id.btn_close_side_panel)
for (id in allControlIds) { var b: View = findViewById(id!!); if (b != null) { b.setFocusable(true); b.setOnFocusChangeListener(focusScale); } }
} catch (e: Exception) {}
}

internal fun MainActivity.setupVodRemoteControl() {
try {
if (isInit_seekBar) {
seekBar.setFocusable(true);
seekBar.setOnFocusChangeListener({ v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.05f else 1f)).scaleY((if (hasFocus) 1.05f else 1f)).setDuration(100).start();
if (hasFocus) showOverlay();
});
}
} catch (e: Exception) {}
}

internal fun MainActivity.setupBackPress() {
onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
    override fun handleOnBackPressed() { handleBack154() }
})
}

internal fun MainActivity.handleBack154() {
try {
    if (itemDragPos != -1) { itemDragPos = -1; rvI.adapter?.notifyDataSetChanged(); return }
    if (groupDragPos != -1 && isInit_groupAdapter) { groupDragPos = -1; groupAdapter.notifyDataSetChanged(); return }
    val side154 = isInit_sidePanelFull && sidePanelFull.visibility == View.VISIBLE
    val full154 = isInit_fullCont && fullCont.visibility == View.VISIBLE
    val controls154 = full154 && isInit_overlay && overlay.visibility == View.VISIBLE
    when (BackRoute154.choose(side154, full154, controls154, !historyStack.isEmpty())) {
        BackRoute154.Action.HIDE_SIDE_PANEL -> hideSidePanelFull()
        BackRoute154.Action.HIDE_CONTROLS -> overlay.visibility = View.GONE
        BackRoute154.Action.LEAVE_FULLSCREEN -> toggleFull(false)
        BackRoute154.Action.PARENT_FOLDER -> renderGallery(historyStack.pop())
        BackRoute154.Action.CONFIRM_NAVIGATION -> showRootNavigation154()
    }
} catch (_: Exception) {
    Toast.makeText(this, "تعذّر الرجوع — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show()
}
}

internal fun MainActivity.hasChildren(id: String): Boolean { if (id == null || id!!.isEmpty()) return false; for (item in databaseSnapshot136()) if (id!!.equals(item.pid)) return true; return false; }

internal fun MainActivity.findChById(id: String): Ch? { if (id == null || id!!.isEmpty()) return null; synchronized (database) { for (c in databaseSnapshot136()) if (id!!.equals(c.id)) return c; }; return null; }

internal fun MainActivity.openFolder(c: Ch) { if (c == null || c.id == null) return; if (      "fav"      .equals(currentMode) ||       "history"      .equals(currentMode)) setMode((if (getT(c).equals(      "movie"      ))     "movie"     else     "series"    )); currentCat =(if (c.g != null) c.g else currentCat); historyStack.push((if (c.pid == null)     "root"     else c.pid)); renderGallery(c.id); if (hasChildren(c.id)) return; var server: Server? = getActiveServer(); if (server == null || server.type == null) return; var seriesId: String = getSeriesId(c); if (server.type!!.equals(getString(R.string.server_xtream))) { if (seriesId.isEmpty()) return; showLoading(true); var apiBase: String = (if (server.url!!.endsWith(      "/"      )) server.url else server.url +       "/"    ); var parentId: String = (if (    "season"      .equals(c.streamType)) ((if (c.pid != null) c.pid else c.id)) else c.id); fetchXtreamSeriesInfo(apiBase, server.username, server.password, seriesId, parentId, c.g, c.l); } else if (server.type!!.equals(getString(R.string.server_mac))) { if (stalkerBasePath == null || stalkerBasePath.isEmpty() || seriesId.isEmpty()) return; showLoading(true); if (      "season"      .equals(c.streamType)) { var seasonId: String = (if ((c.streamId != null && !c.streamId.isEmpty())) c.streamId else c.id); fetchStalkerEpisodes(seriesId, seasonId, c.id, c.g, c.l, c.n, { ->  runOnUiThread({ ->  showLoading(false); if (currentMode.equals(      "series"      )) renderGallery(c.id); }) }); } else fetchStalkerSeriesTree(seriesId, c.id, c.g, c.l, c.n); } }

internal fun MainActivity.rvOf(v: View): RecyclerView? { try { var pp: android.view.ViewParent = v.getParent(); while (pp != null) { if (pp is RecyclerView) return pp as RecyclerView; pp = pp.getParent(); } } catch (e: Exception) {}; return null; }

internal fun MainActivity.moveListFocus(rv: RecyclerView, dir: Int): Boolean { try { if (rv == null || rv.getAdapter()!! == null) return false; var f: View = rv.getFocusedChild(); if (f == null) return false; var pos: Int = rv.getChildAdapterPosition(f); if (pos == RecyclerView.NO_POSITION) return false; var target: Int = pos + dir; var count: Int = rv.getAdapter()!!.getItemCount(); if (target < 0 || target >= count) return false; var vh: RecyclerView.ViewHolder? = rv.findViewHolderForAdapterPosition(target); if (vh != null) { vh.itemView.requestFocus(); } else { rv.scrollToPosition(target); var ft: Int = target; rv.postDelayed({ ->  try { var v2: RecyclerView.ViewHolder? = rv.findViewHolderForAdapterPosition(ft); if (v2 != null) v2.itemView.requestFocus(); } catch (e: Exception) {} }, 90); }; return true; } catch (e: Exception) { return false; } }

internal fun MainActivity.setMode(m: String) {
var wasSame: Boolean = m!!.equals(currentMode) && isInit_groupAdapter && isInit_rvG && rvG.getAdapter()!! == groupAdapter
currentMode = m;
if (wasSame && !rebuildPending) return; // نفس القسم: عودة فورية بلا أي إعادة رسم
rebuildPending = false;
historyStack.clear(); itemDragPos = -1; groupDragPos = -1; isSearchActive = false; originalItemsForSearch.clear();
if (isInit_edtSearchMain) edtSearchMain.setText(      ""      );
var params: LinearLayout.LayoutParams = rvI.getLayoutParams() as LinearLayout.LayoutParams
if (m!!.equals(      "live"      )) {
if (isInit_leftSide) leftSide.setVisibility(View.VISIBLE);
params.weight = 0.35f;
if (isInit_rvI) rvI.setLayoutManager(LinearLayoutManager(this));
} else {
if (isInit_leftSide) leftSide.setVisibility(View.GONE);
params.weight = 0.60f;
if (isInit_rvI) rvI.setLayoutManager(GridLayoutManager(this, 4));
}
if (isInit_rvI) rvI.setLayoutParams(params);
if (m!!.equals(      "fav"      )) {
var filteredFav: MutableList<Ch> = ArrayList()
for (c in favList) { if (!isKidsMode || !isAdultContent(c)) filteredFav.add(c); }
currentItems = filteredFav!!;
if (isInit_rvG) rvG.setVisibility(View.GONE);
rvI.setAdapter(this@setMode.ItemAdapter(currentItems));
return;
}
if (m!!.equals(      "history"      )) {
var filteredHist: MutableList<Ch> = ArrayList()
for (c in watchHistory) { if (!isKidsMode || !isAdultContent(c)) filteredHist.add(c); }
currentItems = filteredHist!!;
if (isInit_rvG) rvG.setVisibility(View.GONE);
rvI.setAdapter(this@setMode.ItemAdapter(currentItems));
return;
}
if (isInit_rvG) rvG.setVisibility(View.VISIBLE);
var groups: MutableList<String> = ArrayList()
if (isStalkerServer()) {
if (m!!.equals(      "movie"      )) {
if (!stalkerMovieCategories.isEmpty()) { for (e1 in stalkerMovieCategories.entries) { if (!deletedGroups.contains(e1.value)) groups.add(e1.value); } } else { for (g0 in catalogueSnapshot136(movie).keys) { if (!deletedGroups.contains(g0)) groups.add(g0); } }
} else if (m!!.equals(      "series"      )) {
if (!stalkerSeriesCategories.isEmpty()) { for (e2 in stalkerSeriesCategories.entries) { if (!deletedGroups.contains(e2.value)) groups.add(e2.value); } } else { for (g0 in catalogueSnapshot136(series).keys) { if (!deletedGroups.contains(g0)) groups.add(g0); } }
} else {
var d: Map<String, MutableList<Ch>> = live
for (g in catalogueSnapshot136(d).keys) { if (!deletedGroups.contains(g)) groups.add(g); }
}
} else {
var d: Map<String, MutableList<Ch>> = (if (m!!.equals(      "movie"      )) movie else ((if (m!!.equals(      "series"      )) series else live)))
for (g in catalogueSnapshot136(d).keys) { if (!deletedGroups.contains(g)) groups.add(g); }
}
if (isKidsMode) {
var filteredGroups: MutableList<String> = ArrayList()
for (g in groups) {
var adult: Boolean = false
for (kw in arrayOf<String>(      "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      ,      "اباحي"      )) {
if (g.toLowerCase().contains(kw)) { adult = true; break; }
}
if (!adult) filteredGroups.add(g);
}
groups = filteredGroups;
}
val savedGroups156 = readOrder156("gorder_" + m)
val sortedGroups156 = OrderPolicy156.apply(groups, savedGroups156)
groups.clear(); groups.addAll(sortedGroups156)
groupAdapter = this@setMode.GroupAdapter(groups);
if (isInit_rvG) rvG.setAdapter(groupAdapter);
try {
var cf: View? = getCurrentFocus()
if (cf is EditText) {
try { var imm: android.view.inputmethod.InputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager; if (imm != null) imm.hideSoftInputFromWindow(cf.getWindowToken(), 0); } catch (e: Exception) {}
if (isInit_edtSearchMain) edtSearchMain.clearFocus();
}
if (!isSearchActive && isInit_rvG && rvG.getVisibility() == View.VISIBLE) {
var lg: String? = settingsPref.getString(      "last_group_"       + m,       ""      ) ?:     ""  
var gi: Int = (if (lg!!.isEmpty()) -1 else groups.indexOf(lg))
if (gi > 0) {
var fgi: Int = gi
if (rvG.getLayoutManager() is androidx.recyclerview.widget.LinearLayoutManager) (rvG.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager).scrollToPositionWithOffset(fgi,(if (rvG.getHeight() > 0) rvG.getHeight() / 3 else 300));
else rvG.scrollToPosition(fgi);
rvG.postDelayed({ ->  try { var vh: RecyclerView.ViewHolder? = rvG.findViewHolderForAdapterPosition(fgi); if (vh != null) vh.itemView.requestFocus(); } catch (e: Exception) {} }, 160);
} else rvG.requestFocus();
}
} catch (e: Exception) {}
if (!groups.isEmpty()) {
var lgM: String? = settingsPref.getString(      "last_group_"       + m,       ""      ) ?:     ""  
currentCat =(if ((!lgM!!.isEmpty() && groups.contains(lgM))) lgM else groups.get(0));
if (isStalkerServer()) {
if (m!!.equals(      "movie"      )) {
var preM: MutableList<Ch> = movie.get(currentCat) ?: ArrayList<Ch>()
if (preM != null && !preM.isEmpty()) { showLoading(false); renderGallery(      "root"      ); }
else { var catId: String? = findCategoryId(stalkerMovieCategories, currentCat); if (catId != null) loadStalkerMoviesInCategory(catId, currentCat); else renderGallery(      "root"      ); }
} else if (m!!.equals(      "series"      )) {
var preS1: MutableList<Ch> = series.get(currentCat) ?: ArrayList<Ch>()
if (preS1 != null && !preS1.isEmpty()) { showLoading(false); renderGallery(      "root"      ); }
else { var catId: String? = findCategoryId(stalkerSeriesCategories, currentCat); if (catId != null) loadStalkerSeriesInCategory(catId, currentCat); else renderGallery(      "root"      ); }
} else renderGallery(      "root"      );
} else renderGallery(      "root"      );
}
}

internal fun MainActivity.renderGallery(pid: String) {
currentPid = pid; itemDragPos = -1; if (isSearchActive) return;
if (deletedGroups.contains(currentCat)) { currentItems = ArrayList(); if (isInit_rvI) rvI.setAdapter(this@renderGallery.ItemAdapter(currentItems)); return; }
var filtered: MutableList<Ch> = ArrayList()
var expectedType: String = currentMode
for (i in databaseSnapshot136()) {
var itemType: String = getT(i)
if (itemType.equals(expectedType) && i.g.equals(currentCat) && i.pid.equals(pid) && !i.isDeleted) {
if (isKidsMode && isAdultContent(i)) continue;
filtered.add(i);
}
}
val order156 = readOrder156("corder_" + currentMode + "_" + currentCat + "_" + pid)
if (order156.isNotEmpty()) {
    val ranks156 = order156.withIndex().associate { it.value to it.index }
    // Stable sort keeps server order for newly discovered entries.
    filtered.sortWith(compareBy<Ch> { ranks156[itemOrderKey156(it)] ?: Int.MAX_VALUE })
} else Collections.sort(filtered, { a, b -> Integer.compare(a.order, b.order) })
currentItems = filtered!!;
if (isInit_rvI) rvI.setAdapter(this@renderGallery.ItemAdapter(currentItems));
var savedPos: Int = 0
if (savedPos >= 0 && savedPos < currentItems.size && isInit_rvI && rvI.getLayoutManager() != null) handler.postDelayed({ ->
try { rvI.scrollToPosition(savedPos); var v: View? = rvI.getLayoutManager()!!.findViewByPosition(savedPos); if (v != null) v.requestFocus(); } catch (e: Exception) {}
}, 100);
}

internal fun MainActivity.findCategoryId(categories: MutableMap<String, String>, categoryName: String): String? { for (eCat in categories.entries) if (eCat.value.equals(categoryName)) return eCat.key!!; return null; }

internal fun MainActivity.returnToHome() {
if (refreshActive151 || refreshSettling156) {
    traceRefresh156("home_blocked_during_refresh")
    Toast.makeText(this, "تحديث القائمة جارٍ — ابقَ في الشاشة حتى يكتمل", Toast.LENGTH_SHORT).show()
    return
}
traceRefresh156("home_explicit")
try {
var h: Intent = Intent(this, HomeActivity::class.java)
h.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP);
startActivity(h);
try { overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } catch (e: Exception) {}
} catch (e: Exception) { Toast.makeText(this, "تعذّر فتح الرئيسية — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show() }
}
