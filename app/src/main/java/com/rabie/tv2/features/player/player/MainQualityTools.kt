package com.rabie.tv2.features.player.player

import com.rabie.tv2.R

import com.rabie.tv2.features.player.binding.MainQualityToolsScope191

import android.content.DialogInterface;
import android.os.*;
import android.os.Build;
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
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.playback.SmartQuality191
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.presentation.adapters.*

// ═══════════════════════════════════════════════════════════════════
// MainQualityTools.kt — الجودة وقائمة الأدوات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainQualityToolsScope191.qNormName(x: String): String = com.rabie.tv2.domain.playback.SmartQuality191.qNormName(x)

internal fun MainQualityToolsScope191.qTier(x: String): Int = com.rabie.tv2.domain.playback.SmartQuality191.qTier(x)

internal fun MainQualityToolsScope191.qSwapFor(w3: Int) { try { if (!playbackResources191.channelReady || catalogueStore191.database.isEmpty()) return; var base: String = qNormName(playbackResources191.currentCh.n); if (base.isEmpty()) return; var curT: Int = qTier(playbackResources191.currentCh.n); var wantLow: Boolean = (w3 >= 2)
var best: Ch? = null; var bT: Int = 0
for (c in databaseSnapshot136()) { try { if (c.u.equals(playbackResources191.currentCh.u)) continue; if (!qNormName(c.n).equals(base)) continue; var tr: Int = qTier(c.n); if (best == null || (if (wantLow) tr < bT else tr > bT)) { bT = tr; best = c } } catch (eL: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eL) } }
if (best == null) { Toast.makeText(this, "🔎 ما كاينش نسخة بجودة أخرى لهذي القناة في قائمتك", Toast.LENGTH_SHORT).show(); return }
if (wantLow && bT >= curT) { Toast.makeText(this, "🔎 هذي أصلاً أخف نسخة موجودة في قائمتك", Toast.LENGTH_SHORT).show(); return }
if (!wantLow && bT <= curT) { Toast.makeText(this, "🔎 ما كاينش نسخة أعلى من هذي في قائمتك", Toast.LENGTH_SHORT).show(); return }
var ix: Int = catalogueScreenState.items.indexOf(best); var ix2: Int = (if (ix >= 0) ix else 0); var nm3: String = best.n
playbackResources191.currentCh = best; var ep: ExoPlayer? = playbackResources191.exoPlayer; if (ep != null) { try { ep.setMediaItem(androidx.media3.common.MediaItem.fromUri(best.u)); ep.prepare(); ep.play() } catch (eP2: Exception) { playSmart(best, catalogueScreenState.items.indexOf(best), true) }; try { var tvN: android.widget.TextView = findViewById(R.id.full_ch_name); tvN.setText(nm3) } catch (eT2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eT2) } } else playSmart(best, catalogueScreenState.items.indexOf(best), true); Toast.makeText(this, "🔄 تبدّل لـ: " + nm3, Toast.LENGTH_LONG).show() } catch (eS: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eS) } }

internal fun MainQualityToolsScope191.showQualityDialog() { try { var qI: Array<String> = arrayOf("⚡ تلقائي (ذكي — يخفض وحده عند التعثر)", "🔥 فائقة — 1080p", "✨ عالية — 720p", "⚖️ متوسطة — 480p", "📱 اقتصادية — 360p"); PremiumDialogBuilder152(this).setTitle("🎬 اختر جودة البث").setSingleChoiceItems(qI, smartPlayback191.userQ + 1, DialogInterface.OnClickListener { d3, w3 -> try { smartPlayback191.userQ = w3 - 1; com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "user_q", com.rabie.tv2.domain.settings.SettingValue191.Whole(smartPlayback191.userQ)); smartPlayback191.smartQLevel = (if (smartPlayback191.userQ >= 0) smartPlayback191.userQ else (if (smartPlayback191.dataSaver) 3 else 0)); applySmartQ(); if (smartPlayback191.userQ >= 0) qSwapFor(w3); var nm2: String = (if (smartPlayback191.userQ < 0) "تلقائي ذكي" else qI.get(w3).substring(2)); Toast.makeText(this, "🎬 الجودة: " + nm2 + " — تُطبّق فوراً على القنوات متعددة الجودات", Toast.LENGTH_LONG).show(); try { d3.dismiss() } catch (eD9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eD9) } } catch (eQ3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eQ3) } }).setNegativeButton("إلغاء", null).show() } catch (eQD: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eQD) } }

internal fun MainQualityToolsScope191.buildToolsButton() { try { var dm: android.util.DisplayMetrics = getResources().getDisplayMetrics()
if (playbackResources191.speedChip != null) return
var anchor: View = findViewById(R.id.btn_show_side_panel) ?: return
var row: android.view.ViewGroup = anchor.getParent() as android.view.ViewGroup
var sc: android.widget.TextView = android.widget.TextView(this); sc.setText("📶 --"); sc.setTextSize(12f); sc.setTextColor(0xFFE8D89A.toInt()); sc.setGravity(android.view.Gravity.CENTER); var bgS: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgS.setColor(0xF20A1226.toInt()); bgS.setCornerRadius(23f * dm.density); bgS.setStroke(1, 0xFFE8D89A.toInt()); sc.setBackgroundDrawable(bgS); sc.setPadding((12 * dm.density).toInt(), 0, (12 * dm.density).toInt(), 0)
var lpS: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(-2, (46 * dm.density).toInt()); lpS.gravity = android.view.Gravity.CENTER_VERTICAL; lpS.leftMargin = (4 * dm.density).toInt(); lpS.rightMargin = (8 * dm.density).toInt()
row.addView(sc); playbackResources191.speedChip = sc
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }

internal fun MainQualityToolsScope191.showToolsDialog() { try { var qN: String = (if (smartPlayback191.userQ < 0) "⚡ تلقائي (ذكي)" else (if (smartPlayback191.userQ == 0) "🔥 فائقة 1080p" else (if (smartPlayback191.userQ == 1) "✨ عالية 720p" else (if (smartPlayback191.userQ == 2) "⚖️ متوسطة 480p" else "📱 اقتصادية 360p")))); var dsS: String = "🎬 جودة البث: " + qN
var items: Array<String> = arrayOf("📺 نافذة عائمة (PiP)", "⏰ إيقاف بعد 15 دقيقة", "⏰ إيقاف بعد 30 دقيقة", "⏰ إيقاف بعد 60 دقيقة", "❌ إلغاء مؤقّت النوم", dsS)
PremiumDialogBuilder152(this).setTitle("⚡ أدوات المشغل").setItems(items, DialogInterface.OnClickListener { d, w ->
try { if (w == 0) { if (android.os.Build.VERSION.SDK_INT >= 26 && playbackResources191.exoPlayer != null) { var rb2: android.util.Rational = android.util.Rational(16, 9); try { var vs2: androidx.media3.common.VideoSize = playbackResources191.exoPlayer!!.getVideoSize(); if (vs2.width > 0 && vs2.height > 0) rb2 = android.util.Rational(vs2.width, vs2.height) } catch (eV2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eV2) }; enterPictureInPictureMode(android.app.PictureInPictureParams.Builder().setAspectRatio(rb2).build()) } else Toast.makeText(this, "النافذة العائمة تحتاج أندرويد 8+", Toast.LENGTH_SHORT).show() } else if (w == 1 || w == 2 || w == 3) { var mins: Int = (if (w == 1) 15 else (if (w == 2) 30 else 60)); try { if (playbackResources191.sleepPending != null) uiTasks191.handler.removeCallbacks(playbackResources191.sleepPending!!) } catch (eR: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eR) }; playbackResources191.sleepPending = Runnable { try { if(primaryLive151())recoverySession191.liveUserPaused151=true;if (playbackResources191.exoPlayer != null) playbackResources191.exoPlayer!!.pause(); Toast.makeText(this, "😴 مؤقّت النوم: تم الإيقاف. تصبح على خير", Toast.LENGTH_LONG).show() } catch (eP: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP) } }; uiTasks191.handler.postDelayed(playbackResources191.sleepPending!!, mins * 60L * 1000L); Toast.makeText(this, "⏰ سيتوقف التشغيل بعد " + mins + " دقيقة", Toast.LENGTH_LONG).show() } else if (w == 3) { try { if (playbackResources191.sleepPending != null) uiTasks191.handler.removeCallbacks(playbackResources191.sleepPending!!) } catch (eR2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eR2) }; Toast.makeText(this, "✅ أُلغي مؤقّت النوم", Toast.LENGTH_SHORT).show() } else if (w == 5) { showQualityDialog() }
} catch (eD: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eD) } }).show() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
