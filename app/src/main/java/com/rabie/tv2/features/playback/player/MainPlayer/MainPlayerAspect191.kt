package com.rabie.tv2.features.playback.player.MainPlayer

import com.rabie.tv2.R

import com.rabie.tv2.features.playback.binding.MainPlayerScope191

import android.content.DialogInterface;
import android.os.*;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.android.gms.cast.framework.*;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.rabie.tv2.core.contracts.XtreamCallback191;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import org.json.JSONArray;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.aspectMode(): Int { return when (com.rabie.tv2.domain.playback.AspectMode191.parse(com.rabie.tv2.core.storage.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "aspect_mode", "fit"))) { com.rabie.tv2.domain.playback.AspectMode191.ZOOM -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM; com.rabie.tv2.domain.playback.AspectMode191.FILL -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL; else -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT }; }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.applyAspect() { try { if (screenViews191.ready_smallPV) screenViews191.smallPV.setResizeMode(aspectMode()); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; try { if (screenViews191.ready_fullPV) screenViews191.fullPV.setResizeMode(aspectMode()); } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.cycleAspect() { try { var m: String = com.rabie.tv2.core.storage.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "aspect_mode", "fit")    ; var mode: com.rabie.tv2.domain.playback.AspectMode191 = com.rabie.tv2.domain.playback.AspectMode191.cycle(m); var n: String = mode.stored; var label: String = when (mode) { com.rabie.tv2.domain.playback.AspectMode191.ZOOM -> "📺 تكبير — ملء الشاشة (قص أطراف بسيط)"; com.rabie.tv2.domain.playback.AspectMode191.FILL -> "📺 تمديد كامل"; else -> "📺 16:9 — كامل الصورة (مع أشرطة إن لزم)" }; com.rabie.tv2.core.storage.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "aspect_mode", com.rabie.tv2.domain.settings.SettingValue191.Text(n)); applyAspect(); try { var abT: android.widget.TextView = findViewById(R.id.btn_aspect); abT.setText(mode.badge); abT.setTextColor(0xFFE8D89A.toInt()) } catch (eAT: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eAT) }; Toast.makeText(this, label, Toast.LENGTH_SHORT).show(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }
