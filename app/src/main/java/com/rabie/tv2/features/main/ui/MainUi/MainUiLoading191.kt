package com.rabie.tv2.features.main.ui.MainUi

import com.rabie.tv2.domain.model.ChannelRecord as Ch;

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
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.player.recovery.*
// ═══════════════════════════════════════════════════════════════════
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.showLoading(show: Boolean) { if(!show && primaryLive151() && recoverySession191.liveGate151.since>=0) return; if (!show) finishCatLoading(); runOnUiThread({ ->  try { if (screenViews191.ready_ps) screenViews191.ps.setVisibility((if (show) View.VISIBLE else View.GONE)); if (screenViews191.ready_pf) screenViews191.pf.setVisibility((if (show) View.VISIBLE else View.GONE)); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.startCatLoading(label: String) { runOnUiThread({ ->  try { if (!screenViews191.ready_catLoadOverlay) return@runOnUiThread; if (screenViews191.ready_catLoadLabel) screenViews191.catLoadLabel.setText(label); catalogueScreenState.loading.begin(); if (screenViews191.ready_catLoadBar) screenViews191.catLoadBar.setProgress(0); if (screenViews191.ready_catLoadPct) screenViews191.catLoadPct!!.setText(      "0%"      ); screenViews191.catLoadOverlay.setVisibility(View.VISIBLE); startLoadTicker(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.bumpCatLoading() { catalogueScreenState.loading.bump(); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.finishCatLoading() { if (!screenViews191.ready_catLoadOverlay) return; runOnUiThread({ ->  try { if (screenViews191.catLoadOverlay.getVisibility() != View.VISIBLE) return@runOnUiThread; stopLoadTicker(); catalogueScreenState.loading.complete(); if (screenViews191.ready_catLoadPct) screenViews191.catLoadPct!!.setText(      "100%"      ); if (screenViews191.ready_catLoadBar) screenViews191.catLoadBar.setProgress(100); uiTasks191.handler.postDelayed({ ->  try { if (screenViews191.ready_catLoadOverlay) screenViews191.catLoadOverlay.setVisibility(View.GONE); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }, 260); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.startLoadTicker() { stopLoadTicker(); uiTasks191.loadPctTicker = object : Runnable {override fun run() { try { if (!screenViews191.ready_catLoadOverlay || screenViews191.catLoadOverlay.getVisibility() != View.VISIBLE) return; if (catalogueScreenState.loading.advance()) { if (screenViews191.ready_catLoadPct) screenViews191.catLoadPct!!.setText(catalogueScreenState.loading.shown.toString() +       "%"      ); if (screenViews191.ready_catLoadBar) screenViews191.catLoadBar.setProgress(catalogueScreenState.loading.shown); }; uiTasks191.handler.postDelayed(uiTasks191.loadPctTicker!!, 140); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } } }; uiTasks191.handler.postDelayed(uiTasks191.loadPctTicker!!, 140); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.stopLoadTicker() { try { if (uiTasks191.loadPctTicker != null) uiTasks191.handler.removeCallbacks(uiTasks191.loadPctTicker!!); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
