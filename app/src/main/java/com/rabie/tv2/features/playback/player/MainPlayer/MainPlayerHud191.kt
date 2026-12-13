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
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.showSmartHud() {
try {
if (playbackResources191.smartHud != null) { try { (playbackResources191.smartHud!!.getParent() as android.view.ViewGroup).removeView(playbackResources191.smartHud) } catch (eH0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eH0) }; playbackResources191.smartHud = null }
var rl: android.view.ViewGroup = findViewById(R.id.root_layout) ?: return
var dmH: android.util.DisplayMetrics = getResources().getDisplayMetrics()
var box: android.widget.LinearLayout = android.widget.LinearLayout(this); box.setOrientation(android.widget.LinearLayout.VERTICAL); box.setGravity(android.view.Gravity.START)
var bgH: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable()
bgH.setColor(0xF20A1226.toInt()); bgH.setCornerRadius(18f * dmH.density); var goldH: Int = 0xFFE8D89A.toInt(); bgH.setStroke(1, goldH)
box.setBackgroundDrawable(bgH); var hp: Int = (11 * dmH.density).toInt(); box.setPadding((13 * dmH.density).toInt(), hp, (13 * dmH.density).toInt(), hp)
var ttl: android.widget.LinearLayout = android.widget.LinearLayout(this); ttl.setOrientation(android.widget.LinearLayout.HORIZONTAL); ttl.setGravity(android.view.Gravity.CENTER_VERTICAL)
var eye: TextView = TextView(this); eye.setText("🧠"); eye.setTextSize(11f); ttl.addView(eye)
var t1: TextView = TextView(this); t1.setText("  المشغل الذكي"); t1.setTextColor(goldH); t1.setTextSize(10.5f); t1.setTypeface(null, android.graphics.Typeface.BOLD); ttl.addView(t1)
box.addView(ttl)
var barBox: android.widget.LinearLayout = android.widget.LinearLayout(this); barBox.setOrientation(android.widget.LinearLayout.HORIZONTAL); var bbl: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams((120 * dmH.density).toInt(), (4 * dmH.density).toInt()); bbl.topMargin = (6 * dmH.density).toInt(); barBox.setLayoutParams(bbl); barBox.setBackgroundDrawable(null)
var bar: View = View(this); var barL: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.MATCH_PARENT); barL.weight = 1f; bar.setLayoutParams(barL)
var bgBar: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgBar.setCornerRadius(2f * dmH.density); bgBar.setColor(0xFFE8D89A.toInt()); bar.setBackgroundDrawable(bgBar)
var barRest: View = View(this); var brl: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.MATCH_PARENT); brl.weight = 2f; barRest.setLayoutParams(brl)
var bgRest: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgRest.setCornerRadius(2f * dmH.density); bgRest.setColor(0x33E8D89A.toInt()); barRest.setBackgroundDrawable(bgRest)
barBox.addView(bar); barBox.addView(barRest); box.addView(barBox)
playbackResources191.smartHudBar = bar
var t2: TextView = TextView(this); t2.setTextColor(0xFFDCE5F5.toInt()); t2.setTextSize(10f); var t2l: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(-2, -2); t2l.topMargin = (4 * dmH.density).toInt(); t2.setLayoutParams(t2l); box.addView(t2)
playbackResources191.smartHudTv = t2; playbackResources191.smartHud = box
var lpH: android.widget.RelativeLayout.LayoutParams = android.widget.RelativeLayout.LayoutParams(android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT, android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT)
lpH.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM); lpH.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT); lpH.leftMargin = (14 * dmH.density).toInt(); lpH.bottomMargin = (14 * dmH.density).toInt()
box.setLayoutParams(lpH)
rl.addView(box)
updateSmartHud()
uiTasks191.handler.postDelayed({ -> try { if (playbackResources191.smartHud != null) { (playbackResources191.smartHud!!.getParent() as android.view.ViewGroup).removeView(playbackResources191.smartHud); playbackResources191.smartHud = null; playbackResources191.smartHudTv = null; playbackResources191.smartHudBar = null } } catch (eH: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eH) } }, 5000)
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.updateSmartHud() {
try { var hudT: TextView? = playbackResources191.smartHudTv; if (hudT == null) return
var sec: Int = (smartPlayback191.smartBandwidthBps / 1000).toInt()
try { var barV: View? = playbackResources191.smartHudBar; if (barV != null && barV.getLayoutParams() is android.widget.LinearLayout.LayoutParams) { var w: Float = (if (sec > 45) 1f else (sec / 45f)); (barV.getLayoutParams() as android.widget.LinearLayout.LayoutParams).weight = Math.max(0.06f, w); barV.requestLayout() } } catch (eB: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eB) }
var st3: String = ""
if (sourceRuntime191.failover.servers.size >= 2) { try { var ni: Int = (sourceRuntime191.failover.index + 1) % sourceRuntime191.failover.servers.size; st3 = "🛡️ " + sec + " ثانية حماية   •   بديل: " + sourceRuntime191.failover.servers.get(ni).name } catch (eN: Exception) { st3 = "🛡️ " + sec + " ثانية حماية" } }
else st3 = "🛡️ " + sec + " ثانية حماية   •   سرفرك الوحيد يعمل"
hudT.setText(st3)
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}
