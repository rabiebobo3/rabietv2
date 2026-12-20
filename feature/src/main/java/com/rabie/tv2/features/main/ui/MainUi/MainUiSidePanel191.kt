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
import com.rabie.tv2.features.sources.stalker.*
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
var list: MutableList<Ch> = ArrayList()
var ctS: String = (if ((playbackResources191.channelReady && playbackResources191.currentCh.streamType != null && !playbackResources191.currentCh.streamType.isEmpty())) playbackResources191.currentCh.streamType else ((if (!playbackResources191.channelReady)     "live"     else getT(playbackResources191.currentCh))))
var vodSide: Boolean = playbackResources191.channelReady && (      "movie"      .equals(ctS) ||       "episode"      .equals(ctS) ||       "series"      .equals(ctS))
if (vodSide) {
if (navigationState191.sideExpandId != null) { var epsX: MutableList<Ch>? = collectSideEpisodes(navigationState191.sideExpandId!!); if (!epsX!!.isEmpty()) list.addAll(epsX); else navigationState191.sideExpandId = null; }
if (list.isEmpty() &&       "episode"      .equals(ctS) && playbackResources191.currentCh.movieId != null && !playbackResources191.currentCh.movieId.isEmpty()) { for (c in databaseSnapshot136()) if (      "episode"      .equals(c.streamType) && playbackResources191.currentCh.movieId.equals(c.movieId) && !c.isDeleted && (!navigationState191.isKidsMode || !isAdultContent(c))) list.add(c); }
if (list.isEmpty()) { var srcV: MutableList<Ch>? = ((if (    "movie"      .equals(ctS)) catalogueStore191.movie else catalogueStore191.series)).get(playbackResources191.currentCh.g); if (srcV != null) for (c in CatalogueSafety136.snapshot(srcV)) if (!c.isDeleted && (!navigationState191.isKidsMode || !isAdultContent(c))) list.add(c); if (list.isEmpty()) for (c in databaseSnapshot136()) if (c.g != null && c.g.equals(playbackResources191.currentCh.g) && !c.isDeleted && ((if (    "movie"      .equals(ctS))     "movie"      .equals(c.streamType) else     "series"      .equals(c.streamType))) && (!navigationState191.isKidsMode || !isAdultContent(c))) list.add(c); }
}
else if (!catalogueScreenState.parentId.equals(      "root"      )) { for (c in databaseSnapshot136()) if (c.pid.equals(catalogueScreenState.parentId) && !c.isDeleted && (!navigationState191.isKidsMode || !isAdultContent(c))) list.add(c); }
else {
var target: Map<String, MutableList<Ch>> = (if (catalogueScreenState.mode.equals(      "movie"      )) catalogueStore191.movie else ((if (catalogueScreenState.mode.equals(      "series"      )) catalogueStore191.series else catalogueStore191.live)))
if (personalLibrary191.deletedGroups.contains(catalogueScreenState.category)) { if (screenViews191.ready_rvFullSide) screenViews191.lists.bind(screenViews191.rvFullSide, this@refreshFullSideListUi191.createFullSideAdapter191(ArrayList())); return; }
var src: MutableList<Ch> = target.get(catalogueScreenState.category) ?: ArrayList<Ch>()
if (src != null) for (c in src) if (!navigationState191.isKidsMode || !isAdultContent(c)) list.add(c);
if (list.isEmpty()) for (c in databaseSnapshot136()) if (c.g.equals(catalogueScreenState.category) && c.pid.equals(      "root"      ) && !c.isDeleted && getT(c).equals(catalogueScreenState.mode) && (!navigationState191.isKidsMode || !isAdultContent(c))) list.add(c); }
Collections.sort(list, { a,b ->  Integer.compare(a!!.order,b.order) });
if (screenViews191.ready_rvFullSide) { screenViews191.fullSideAdapter = this@refreshFullSideListUi191.createFullSideAdapter191(list); screenViews191.lists.bind(screenViews191.rvFullSide, screenViews191.fullSideAdapter); }
if (screenViews191.ready_spinnerFullGroups) {
var groups: MutableList<String> = ArrayList()
if (isStalkerServer()) {
if (catalogueScreenState.mode.equals(      "movie"      )) { for (v in catalogueStore191.stalkerMovieCategories.values) if (!personalLibrary191.deletedGroups.contains(v)) groups.add(v); }
else if (catalogueScreenState.mode.equals(      "series"      )) { for (v in catalogueStore191.stalkerSeriesCategories.values) if (!personalLibrary191.deletedGroups.contains(v)) groups.add(v); }
else { for (k in catalogueSnapshot136(catalogueStore191.live).keys) if (!personalLibrary191.deletedGroups.contains(k)) groups.add(k); }
} else {
var target: Map<String, MutableList<Ch>> = (if (catalogueScreenState.mode.equals(      "movie"      )) catalogueStore191.movie else ((if (catalogueScreenState.mode.equals(      "series"      )) catalogueStore191.series else catalogueStore191.live)))
for (k in catalogueSnapshot136(target).keys) if (!personalLibrary191.deletedGroups.contains(k)) groups.add(k); }
if (navigationState191.isKidsMode) { var filteredGroups: MutableList<String> = ArrayList(); for (g in groups) { var hasAdult: Boolean = false; for (kw in arrayOf<String>(      "xxx"      ,      "adult"      ,      "porn"      ,      "sex"      ,      "18+"      ,      "+18"      ,      "للكبار"      )) if (g.toLowerCase().contains(kw)) { hasAdult = true; break; }; if (!hasAdult) filteredGroups.add(g); }; groups = filteredGroups; }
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
