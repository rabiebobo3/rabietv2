package com.rabie.tv2.features.main.ui.MainUi

import com.rabie.tv2.R

import com.rabie.tv2.features.main.binding.MainUiScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.domain.compat.CatalogueSafety136
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.core.common.ui.getT

// ═══════════════════════════════════════════════════════════════════
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.initSidePanelFull() {
screenViews191.sidePanelFull = findViewById(R.id.side_panel_full);
screenViews191.rvFullSide = findViewById(R.id.rv_full_side_channels);
screenViews191.spinnerFullGroups = findViewById(R.id.spinner_full_groups);
screenViews191.btnCloseSidePanel = findViewById(R.id.btn_close_side_panel);
screenViews191.btnShowSidePanel = findViewById(R.id.btn_show_side_panel);
if (!screenViews191.ready_sidePanelFull) return;
screenViews191.sidePanelFull.setVisibility(View.GONE);
if (screenViews191.ready_rvFullSide) screenViews191.rvFullSide.setLayoutManager(LinearLayoutManager(this));
if (screenViews191.ready_spinnerFullGroups) {
screenViews191.spinnerFullGroups.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
 public override fun onItemSelected(p: AdapterView<*>, v: View, pos: Int, id: Long) {
try { var selected: String = p.getItemAtPosition(pos) as String; if (selected != null && !selected.equals(catalogueScreenState.category)) { catalogueScreenState.category = selected; refreshFullSideList(); } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
 public override fun onNothingSelected(p: AdapterView<*>) {}
});
}
if (screenViews191.ready_btnCloseSidePanel) screenViews191.btnCloseSidePanel.setOnClickListener({ v ->  hideSidePanelFull() });
if (screenViews191.ready_btnShowSidePanel) screenViews191.btnShowSidePanel.setOnClickListener({ v ->  if (screenViews191.sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else showSidePanelFull(); });
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.focusCurrentInFullSide() {
try {
if (!screenViews191.ready_rvFullSide) return;
var idx: Int = (if (playbackResources191.channelReady && screenViews191.ready_fullSideAdapter) screenViews191.fullSideAdapter.indexOf(playbackResources191.currentCh) else -1)
var pos: Int = (if (idx >= 0) idx else 0)
var lm = (if (screenViews191.rvFullSide.getLayoutManager() is androidx.recyclerview.widget.LinearLayoutManager) screenViews191.rvFullSide.getLayoutManager() as androidx.recyclerview.widget.LinearLayoutManager else null)
if (lm != null) lm.scrollToPositionWithOffset(pos,(if (screenViews191.rvFullSide.getHeight() > 0) screenViews191.rvFullSide.getHeight() / 3 else 200))
else screenViews191.rvFullSide.scrollToPosition(pos);
screenViews191.rvFullSide.postDelayed({ ->  try { var vh: RecyclerView.ViewHolder? = screenViews191.rvFullSide.findViewHolderForAdapterPosition(pos); if (vh != null) vh.itemView.requestFocus(); else screenViews191.rvFullSide.requestFocus(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }, 320);
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.showSidePanelFull() {
if (!screenViews191.ready_sidePanelFull) return;
navigationState191.sideExpandId = null;
refreshFullSideList();
focusCurrentInFullSide();
screenViews191.sidePanelFull.setVisibility(View.VISIBLE);
screenViews191.sidePanelFull.setAlpha(0f);
screenViews191.sidePanelFull.setTranslationX(400f);
screenViews191.sidePanelFull.animate().alpha(1f).translationX(0f).setDuration(280).setInterpolator(android.view.animation.DecelerateInterpolator()).start();
uiTasks191.handler.postDelayed({ ->  if (screenViews191.ready_rvFullSide) screenViews191.rvFullSide.requestFocus(); }, 300);
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.hideSidePanelFull() {
if (!screenViews191.ready_sidePanelFull) return;
screenViews191.sidePanelFull.animate().alpha(0f).translationX(400f).setDuration(220).withEndAction({ ->  screenViews191.sidePanelFull.setVisibility(View.GONE) }).start();
if (screenViews191.ready_fullCont) screenViews191.fullCont.requestFocus();
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.refreshFullSideList() { screenViews191.lists.transaction { refreshFullSideListUi191() } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
private fun MainUiScope191.refreshFullSideListUi191() {
try {
val currentChannel = playbackResources191.currentCh
val currentType = if (playbackResources191.channelReady && currentChannel.streamType != null && currentChannel.streamType.isNotEmpty()) currentChannel.streamType
    else if (!playbackResources191.channelReady) "live" else getT(currentChannel)
val projection = com.rabie.tv2.domain.catalogue.CatalogueSidePanelProjection191.project(
    channelReady = playbackResources191.channelReady,
    currentType = currentType,
    currentGroup = currentChannel.g,
    currentMovieId = currentChannel.movieId,
    expandedId = navigationState191.sideExpandId,
    mode = catalogueScreenState.mode,
    category = catalogueScreenState.category,
    parentId = catalogueScreenState.parentId,
    kidsMode = navigationState191.isKidsMode,
    deletedGroups = personalLibrary191.deletedGroups.toSet(),
    movieMap = { catalogueStore191.movie },
    seriesMap = { catalogueStore191.series },
    liveMap = { catalogueStore191.live },
    databaseSnapshot = { databaseSnapshot136() },
    expandedEpisodes = { rootId -> collectSideEpisodes(rootId) },
    snapshotGroup = { source -> CatalogueSafety136.snapshot(source) },
    getType = { channel -> getT(channel) },
    isAdultContent = { channel -> isAdultContent(channel) }
)
if (projection.clearExpandedId) navigationState191.sideExpandId = null
if (projection.deletedCategory) {
    if (screenViews191.ready_rvFullSide) screenViews191.lists.bind(
        screenViews191.rvFullSide,
        this@refreshFullSideListUi191.createFullSideAdapter191(ArrayList())
    )
    return
}
val list: MutableList<Ch> = ArrayList(projection.items)
if (screenViews191.ready_rvFullSide) {
    screenViews191.fullSideAdapter = this@refreshFullSideListUi191.createFullSideAdapter191(list)
    screenViews191.lists.bind(screenViews191.rvFullSide, screenViews191.fullSideAdapter)
}
if (screenViews191.ready_spinnerFullGroups) {
val groups = com.rabie.tv2.domain.catalogue.CatalogueSidePanelGroupPolicy191.groups(
    isStalker = isStalkerServer(),
    mode = catalogueScreenState.mode,
    kidsMode = navigationState191.isKidsMode,
    deletedGroups = personalLibrary191.deletedGroups.toSet(),
    stalkerMovieCategories = { catalogueStore191.stalkerMovieCategories.values },
    stalkerSeriesCategories = { catalogueStore191.stalkerSeriesCategories.values },
    movieMap = { catalogueStore191.movie },
    seriesMap = { catalogueStore191.series },
    liveMap = { catalogueStore191.live },
    snapshotKeys = { map -> catalogueSnapshot136(map).keys }
)
if (!groups.isEmpty()) {
var adapter: ArrayAdapter<String> = ArrayAdapter(this, android.R.layout.simple_spinner_item, groups)
adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
screenViews191.spinnerFullGroups.setAdapter(adapter);
var idx: Int = groups.indexOf(catalogueScreenState.category)
if (idx >=0) screenViews191.spinnerFullGroups.setSelection(idx);
}
}
} catch (e: Exception) { addDebug(      "refreshFullSideList error: "       + e.message); }
}
