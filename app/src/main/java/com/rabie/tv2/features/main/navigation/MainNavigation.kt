package com.rabie.tv2.features.main.navigation

import com.rabie.tv2.R

import com.rabie.tv2.features.main.binding.MainNavigationScope191

import android.content.Context.INPUT_METHOD_SERVICE;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.navigation.BackRoute154
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.application.composition.home.HomeActivityEntryPoint191
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.core.common.ui.getT
import com.rabie.tv2.features.player.player.MainPlayer.showOverlay

// ═══════════════════════════════════════════════════════════════════
// MainNavigation.kt — التنقل: الأوضاع، المعرض، المجلدات، الرجوع، الريموت
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainNavigationScope191.handleHomeIntent() = screenInputRouter191.initial()

internal fun MainNavigationScope191.clearDisplayedContent() { try { synchronized(catalogueStore191.database) { catalogueStore191.database.clear() }; synchronized(catalogueStore191.live) { catalogueStore191.live.clear() }; synchronized(catalogueStore191.movie) { catalogueStore191.movie.clear() }; synchronized(catalogueStore191.series) { catalogueStore191.series.clear() }; try { setModeAfterLoad() } catch (eS: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eS) } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }

internal fun MainNavigationScope191.setupRemoteControl() {
var tabDownListener: View.OnKeyListener = View.OnKeyListener { v, keyCode, event ->
if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
if (screenViews191.ready_smallPlayerContainer && screenViews191.smallPlayerContainer.getVisibility() == View.VISIBLE) { screenViews191.smallPlayerContainer.requestFocus(); return@OnKeyListener true; }
if (screenViews191.ready_rvG) screenViews191.rvG.requestFocus(); return@OnKeyListener true;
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
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainNavigationScope191.setupVodRemoteControl() {
try {
if (screenViews191.ready_seekBar) {
screenViews191.seekBar.setFocusable(true);
screenViews191.seekBar.setOnFocusChangeListener({ v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.05f else 1f)).scaleY((if (hasFocus) 1.05f else 1f)).setDuration(100).start();
if (hasFocus) showOverlay();
});
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainNavigationScope191.setupBackPress() {
onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
    override fun handleOnBackPressed() { handleBack154() }
})
}

internal fun MainNavigationScope191.handleBack154() {
try {
    if (navigationState191.itemDragPos != -1) { navigationState191.itemDragPos = -1; screenViews191.rvI.adapter?.notifyDataSetChanged(); return }
    if (navigationState191.groupDragPos != -1 && screenViews191.lists.groupReady) { navigationState191.groupDragPos = -1; screenViews191.lists.groupAdapter.notifyDataSetChanged(); return }
    val side154 = screenViews191.ready_sidePanelFull && screenViews191.sidePanelFull.visibility == View.VISIBLE
    val full154 = screenViews191.ready_fullCont && screenViews191.fullCont.visibility == View.VISIBLE
    val controls154 = full154 && screenViews191.ready_overlay && screenViews191.overlay.visibility == View.VISIBLE
    when (BackRoute154.choose(side154, full154, controls154, !catalogueScreenState.history.isEmpty())) {
        BackRoute154.Action.HIDE_SIDE_PANEL -> hideSidePanelFull()
        BackRoute154.Action.HIDE_CONTROLS -> screenViews191.overlay.visibility = View.GONE
        BackRoute154.Action.LEAVE_FULLSCREEN -> toggleFull(false)
        BackRoute154.Action.PARENT_FOLDER -> renderGallery(catalogueScreenState.history.pop())
        BackRoute154.Action.CONFIRM_NAVIGATION -> showRootNavigation154()
    }
} catch (_: Exception) {
    Toast.makeText(this, "تعذّر الرجوع — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show()
}
}

internal fun MainNavigationScope191.hasChildren(id: String): Boolean =
    com.rabie.tv2.domain.catalogue.CatalogueLookupPolicy191.hasChildren(id) { databaseSnapshot136() }

internal fun MainNavigationScope191.findChById(id: String): Ch? =
    com.rabie.tv2.domain.catalogue.CatalogueLookupPolicy191.findById(id, catalogueStore191.database) { databaseSnapshot136() }

internal fun MainNavigationScope191.openFolder(c: Ch) {
    if (c == null || c.id == null) return
    val entry = com.rabie.tv2.domain.catalogue.CatalogueFolderNavigationPolicy191.enter(
        currentMode = catalogueScreenState.mode,
        contentType = { getT(c) },
        category = c.g,
        parentId = c.pid,
    )
    entry.modeAfterEnter?.let { setMode(it) }
    entry.categoryToSelect?.let { catalogueScreenState.category = it }
    catalogueScreenState.history.push(entry.parentIdToPush)
    renderGallery(c.id)
    if (hasChildren(c.id)) return

    val server = getActiveServer() ?: return
    if (server.type == null) return
    val seriesId = getSeriesId(c)
    val action = com.rabie.tv2.domain.catalogue.CatalogueFolderPlaybackPolicy191.decide(
        serverType = server.type,
        xtreamType = getString(R.string.server_xtream),
        stalkerType = getString(R.string.server_mac),
        stalkerSessionReady = stalkerSessionState.basePath != null && !stalkerSessionState.basePath.isEmpty(),
        seriesId = seriesId,
        channelId = c.id,
        parentId = c.pid,
        streamType = c.streamType,
        streamId = c.streamId
    )
    when (action) {
        is com.rabie.tv2.domain.catalogue.CatalogueFolderPlaybackAction191.XtreamSeriesInfo -> {
            showLoading(true)
            val apiBase = if (server.url!!.endsWith("/")) server.url else server.url + "/"
            fetchXtreamSeriesInfo(apiBase, server.username, server.password, action.seriesId, action.parentId, c.g, c.l)
        }
        is com.rabie.tv2.domain.catalogue.CatalogueFolderPlaybackAction191.StalkerEpisodes -> {
            showLoading(true)
            fetchStalkerEpisodes(action.seriesId, action.seasonId, c.id, c.g, c.l, c.n, {
                runOnUiThread {
                    showLoading(false)
                    if (catalogueScreenState.mode.equals("series")) renderGallery(c.id)
                }
            })
        }
        is com.rabie.tv2.domain.catalogue.CatalogueFolderPlaybackAction191.StalkerSeriesTree -> {
            showLoading(true)
            fetchStalkerSeriesTree(action.seriesId, c.id, c.g, c.l, c.n)
        }
        com.rabie.tv2.domain.catalogue.CatalogueFolderPlaybackAction191.None -> Unit
    }
}


internal fun MainNavigationScope191.moveListFocus(rv: RecyclerView, dir: Int): Boolean { try { if (rv == null || rv.getAdapter()!! == null) return false; var f: View = rv.getFocusedChild(); if (f == null) return false; var pos: Int = rv.getChildAdapterPosition(f); if (pos == RecyclerView.NO_POSITION) return false; var target: Int = pos + dir; var count: Int = rv.getAdapter()!!.getItemCount(); if (target < 0 || target >= count) return false; var vh: RecyclerView.ViewHolder? = rv.findViewHolderForAdapterPosition(target); if (vh != null) { vh.itemView.requestFocus(); } else { rv.scrollToPosition(target); var ft: Int = target; rv.postDelayed({ ->  try { var v2: RecyclerView.ViewHolder? = rv.findViewHolderForAdapterPosition(ft); if (v2 != null) v2.itemView.requestFocus(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }, 90); }; return true; } catch (e: Exception) { return false; } }

internal fun MainNavigationScope191.setMode(m: String) { screenViews191.lists.transaction { setModeUi191(m) } }

private fun MainNavigationScope191.setModeUi191(m: String) {
searchSession191.invalidate()
var wasSame: Boolean = m!!.equals(catalogueScreenState.mode) && screenViews191.lists.groupReady && screenViews191.ready_rvG && screenViews191.rvG.getAdapter()!! == screenViews191.lists.groupAdapter
catalogueScreenState.mode = m;
if (wasSame && !navigationState191.rebuildPending) return; // نفس القسم: عودة فورية بلا أي إعادة رسم
navigationState191.rebuildPending = false;
catalogueScreenState.history.clear(); navigationState191.itemDragPos = -1; navigationState191.groupDragPos = -1; catalogueScreenState.clearSearch();
if (screenViews191.ready_edtSearchMain) screenViews191.edtSearchMain.setText(      ""      );
var params: LinearLayout.LayoutParams = screenViews191.rvI.getLayoutParams() as LinearLayout.LayoutParams
if (m!!.equals(      "live"      )) {
if (screenViews191.ready_leftSide) screenViews191.leftSide.setVisibility(View.VISIBLE);
params.weight = 0.35f;
if (screenViews191.ready_rvI) screenViews191.rvI.setLayoutManager(LinearLayoutManager(this));
} else {
if (screenViews191.ready_leftSide) screenViews191.leftSide.setVisibility(View.GONE);
params.weight = 0.60f;
if (screenViews191.ready_rvI) screenViews191.rvI.setLayoutManager(GridLayoutManager(this, 4));
}
if (screenViews191.ready_rvI) screenViews191.rvI.setLayoutParams(params);
if (m!!.equals(      "fav"      )) {
val filteredFav = browseProjection191().personal(personalLibrary191.favList)
catalogueScreenState.items = filteredFav!!;
if (screenViews191.ready_rvG) screenViews191.rvG.setVisibility(View.GONE);
screenViews191.lists.bind(screenViews191.rvI, this@setModeUi191.createItemAdapter191(catalogueScreenState.items));
return;
}
if (m!!.equals(      "history"      )) {
val filteredHist = browseProjection191().personal(personalLibrary191.watchHistory)
catalogueScreenState.items = filteredHist!!;
if (screenViews191.ready_rvG) screenViews191.rvG.setVisibility(View.GONE);
screenViews191.lists.bind(screenViews191.rvI, this@setModeUi191.createItemAdapter191(catalogueScreenState.items));
return;
}
if (screenViews191.ready_rvG) screenViews191.rvG.setVisibility(View.VISIBLE);
val groups = browseProjection191().groups(m)
screenViews191.lists.groupAdapter = this@setModeUi191.createGroupAdapter191(groups);
if (screenViews191.ready_rvG) screenViews191.lists.bind(screenViews191.rvG, screenViews191.lists.groupAdapter);
try {
var cf: View? = getCurrentFocus()
if (cf is EditText) {
try { var imm: android.view.inputmethod.InputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager; if (imm != null) imm.hideSoftInputFromWindow(cf.getWindowToken(), 0); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
if (screenViews191.ready_edtSearchMain) screenViews191.edtSearchMain.clearFocus();
}
if (!catalogueScreenState.searchActive && screenViews191.ready_rvG && screenViews191.rvG.getVisibility() == View.VISIBLE) {
var lg: String? = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "last_group_" + m, "")
var gi: Int = (if (lg!!.isEmpty()) -1 else groups.indexOf(lg))
if (gi > 0) {
var fgi: Int = gi
if (screenViews191.rvG.getLayoutManager() is androidx.recyclerview.widget.LinearLayoutManager) (screenViews191.rvG.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager).scrollToPositionWithOffset(fgi,(if (screenViews191.rvG.getHeight() > 0) screenViews191.rvG.getHeight() / 3 else 300));
else screenViews191.rvG.scrollToPosition(fgi);
screenViews191.rvG.postDelayed({ ->  try { var vh: RecyclerView.ViewHolder? = screenViews191.rvG.findViewHolderForAdapterPosition(fgi); if (vh != null) vh.itemView.requestFocus(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }, 160);
} else screenViews191.rvG.requestFocus();
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
if (!groups.isEmpty()) {
var lgM: String? = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "last_group_" + m, "")
catalogueScreenState.category = com.rabie.tv2.domain.catalogue.CatalogueLookupPolicy191.selectCategory(groups, lgM) ?: return
val isStalker = isStalkerServer()
val cachedCount = when (m) {
    "movie" -> catalogueStore191.movie[catalogueScreenState.category]?.size ?: 0
    "series" -> catalogueStore191.series[catalogueScreenState.category]?.size ?: 0
    else -> 0
}
val categoryMap = when (m) {
    "movie" -> catalogueStore191.stalkerMovieCategories
    "series" -> catalogueStore191.stalkerSeriesCategories
    else -> null
}
val categoryId = if (isStalker && cachedCount == 0 && categoryMap != null) findCategoryId(categoryMap, catalogueScreenState.category) else null
when (com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191.decide(
    isStalkerServer = isStalker,
    mode = m,
    cachedItemCount = cachedCount,
    categoryIdAvailable = categoryId != null,
    renderRootWhenCategoryMissing = true,
    openStalkerLiveGroup = true,
)) {
    com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191.Action.SHOW_CACHED_ROOT -> { showLoading(false); renderGallery("root") }
    com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191.Action.LOAD_STALKER_MOVIES -> loadStalkerMoviesInCategory(categoryId!!, catalogueScreenState.category)
    com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191.Action.LOAD_STALKER_SERIES -> loadStalkerSeriesInCategory(categoryId!!, catalogueScreenState.category)
    com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191.Action.OPEN_STALKER_LIVE -> openStalkerLiveGroup186(catalogueScreenState.category)
    com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191.Action.RENDER_ROOT -> renderGallery("root")
    com.rabie.tv2.domain.catalogue.CatalogueGroupSelectionPolicy191.Action.NO_OP -> Unit
}
}
}

internal fun MainNavigationScope191.renderGallery(pid: String) { screenViews191.lists.transaction { renderGalleryUi191(pid) } }

private fun MainNavigationScope191.renderGalleryUi191(pid: String) {
catalogueScreenState.parentId = pid; navigationState191.itemDragPos = -1; if (catalogueScreenState.searchActive) return;
if (personalLibrary191.isGroupDeleted(catalogueScreenState.category)) { catalogueScreenState.items = ArrayList(); if (screenViews191.ready_rvI) screenViews191.lists.bind(screenViews191.rvI, this@renderGalleryUi191.createItemAdapter191(catalogueScreenState.items)); return; }
val filtered = browseProjection191().gallery(pid, { catalogueScreenState.mode }, { catalogueScreenState.category })
catalogueScreenState.items = filtered!!;
if (screenViews191.ready_rvI) screenViews191.lists.bind(screenViews191.rvI, this@renderGalleryUi191.createItemAdapter191(catalogueScreenState.items));
var savedPos: Int = 0
if (savedPos >= 0 && savedPos < catalogueScreenState.items.size && screenViews191.ready_rvI && screenViews191.rvI.getLayoutManager() != null) uiTasks191.handler.postDelayed({ ->
try { screenViews191.rvI.scrollToPosition(savedPos); var v: View? = screenViews191.rvI.getLayoutManager()!!.findViewByPosition(savedPos); if (v != null) v.requestFocus(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}, 100);
}

internal fun MainNavigationScope191.findCategoryId(categories: MutableMap<String, String>, categoryName: String): String? =
    com.rabie.tv2.domain.catalogue.CatalogueLookupPolicy191.findCategoryId(categories, categoryName)

internal fun MainNavigationScope191.returnToHome() {
if (catalogueRefreshState191.active || navigationState191.refreshSettling156) {
    traceRefresh156("home_blocked_during_refresh")
    Toast.makeText(this, "تحديث القائمة جارٍ — ابقَ في الشاشة حتى يكتمل", Toast.LENGTH_SHORT).show()
    return
}
traceRefresh156("home_explicit")
try {
HomeActivityEntryPoint191.open(this, reuseExisting = true)
try { overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
} catch (e: Exception) { Toast.makeText(this, "تعذّر فتح الرئيسية — بقيت في الشاشة الحالية", Toast.LENGTH_SHORT).show() }
}
