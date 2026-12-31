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
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*

// ═══════════════════════════════════════════════════════════════════
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.startFloatingTextTimer() { stopFloatingTextTimer(); uiTasks191.handler.postDelayed(uiTasks191.floatingTextLoop, 20 * 60 * 1000); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.stopFloatingTextTimer() { uiTasks191.handler.removeCallbacks(uiTasks191.floatingTextLoop); uiTasks191.handler.removeCallbacks(uiTasks191.hideFloatingTextRunnable); if (screenViews191.ready_floatingText) { screenViews191.floatingText.setVisibility(View.GONE); screenViews191.floatingText.setAlpha(0f); } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.showFloatingText() { if (!screenViews191.ready_floatingText || !screenViews191.ready_fullCont || screenViews191.fullCont.getVisibility() != View.VISIBLE) return; uiTasks191.handler.removeCallbacks(uiTasks191.hideFloatingTextRunnable); screenViews191.floatingText.setVisibility(View.VISIBLE); screenViews191.floatingText.setAlpha(0f); screenViews191.floatingText.setScaleX(0.6f); screenViews191.floatingText.setScaleY(0.6f); screenViews191.floatingText.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).setInterpolator(android.view.animation.OvershootInterpolator(1.2f)).withEndAction({ ->  uiTasks191.handler.postDelayed(uiTasks191.hideFloatingTextRunnable, 10000) }).start(); }
