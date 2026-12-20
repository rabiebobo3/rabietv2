package com.rabie.tv2.features.player.player.MainPlayer

import android.content.DialogInterface;
import android.util.Base64;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.rabie.tv2.core.common.contracts.XtreamCallback191;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import org.json.JSONArray;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.R

import com.rabie.tv2.features.player.binding.MainPlayerScope191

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
import com.rabie.tv2.core.common.diagnostics.Diag

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.aspectMode(): Int { var m: String = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "aspect_mode", "fit")    ; if (m.equals(      "zoom"      )) return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM; if (m.equals(      "fill"      )) return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL; return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT; }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.applyAspect() { try { if (screenViews191.ready_smallPV) screenViews191.smallPV.setResizeMode(aspectMode()); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; try { if (screenViews191.ready_fullPV) screenViews191.fullPV.setResizeMode(aspectMode()); } catch (e2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e2) } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.cycleAspect() { try { var m: String = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "aspect_mode", "fit")    ; var n: String =       "fit"      ; var label: String =       "📺 16:9 — كامل الصورة (مع أشرطة إن لزم)"      ; if (m.equals(      "fit"      )) { n =       "zoom"      ; label =       "📺 تكبير — ملء الشاشة (قص أطراف بسيط)"      ; } else if (m.equals(      "zoom"      )) { n =       "fill"      ; label =       "📺 تمديد كامل"      ; }; com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "aspect_mode", com.rabie.tv2.domain.settings.SettingValue191.Text(n)); applyAspect(); try { var abT: android.widget.TextView = findViewById(R.id.btn_aspect); abT.setText((if (n.equals("zoom")) "⛶" else (if (n.equals("fill")) "▤" else "16:9"))); abT.setTextColor(0xFFE8D89A.toInt()) } catch (eAT: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eAT) }; Toast.makeText(this, label, Toast.LENGTH_SHORT).show(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
