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
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag

// ═══════════════════════════════════════════════════════════════════
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.zapCardShow116(nm: String, logo: String) {
// v134 — البطاقة الغاطسة تلغت نهائيا: التبديل فوق الفيديو الحي بلا غطاء
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.zapCardHide116() { try { uiTasks191.handler.removeCallbacks(uiTasks191.zapHideRun116); if (screenViews191.zapCard116 != null) screenViews191.zapCard116!!.setVisibility(android.view.View.GONE) } catch (eZH2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eZH2) } }
