package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import com.rabie.tv2.MainActivity.Ch
import com.rabie.tv2.MainActivity.Server
import com.rabie.tv2.MainActivity.XtreamCallback
import com.rabie.tv2.MainActivity.ServerItem
import com.rabie.tv2.MainActivity.RefreshView156
import com.rabie.tv2.MainActivity.FullSideAdapter
import com.rabie.tv2.MainActivity.GroupAdapter
import com.rabie.tv2.MainActivity.ItemAdapter
import com.rabie.tv2.MainActivity.ManageAdapter
import com.rabie.tv2.MainActivity.ServerAdapter

// ═══════════════════════════════════════════════════════════════════
// MainQualityTools.kt — الجودة وقائمة الأدوات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.qNormName(x: String): String { try { var t: String = x.toLowerCase(); t = Regex("(?i)\\b(fhd|uhd|4k|1080p|1080i|1080|720p|720|480p|480|360p|360|240p|240|hd|sd|hevc|h265|hq|multi|backup)\\b").replace(t, " "); return t.replace(Regex("[\\s:|\\-_.]+"), " ").trim() } catch (e: Exception) { return x.trim() } }

internal fun MainActivity.qTier(x: String): Int { try { var t: String = x.toLowerCase(); if (Regex("(?i)(fhd|uhd|4k|1080)").containsMatchIn(t)) return 2; if (Regex("(?i)(^|[^a-z])hd([^a-z]|$)|720").containsMatchIn(t)) return 1; return 0 } catch (e: Exception) { return 0 } }

internal fun MainActivity.qSwapFor(w3: Int) { try { if (!isInit_currentCh || database.isEmpty()) return; var base: String = qNormName(currentCh.n); if (base.isEmpty()) return; var curT: Int = qTier(currentCh.n); var wantLow: Boolean = (w3 >= 2)
var best: Ch? = null; var bT: Int = 0
for (c in databaseSnapshot136()) { try { if (c.u.equals(currentCh.u)) continue; if (!qNormName(c.n).equals(base)) continue; var tr: Int = qTier(c.n); if (best == null || (if (wantLow) tr < bT else tr > bT)) { bT = tr; best = c } } catch (eL: Exception) {} }
if (best == null) { Toast.makeText(this, "🔎 ما كاينش نسخة بجودة أخرى لهذي القناة في قائمتك", Toast.LENGTH_SHORT).show(); return }
if (wantLow && bT >= curT) { Toast.makeText(this, "🔎 هذي أصلاً أخف نسخة موجودة في قائمتك", Toast.LENGTH_SHORT).show(); return }
if (!wantLow && bT <= curT) { Toast.makeText(this, "🔎 ما كاينش نسخة أعلى من هذي في قائمتك", Toast.LENGTH_SHORT).show(); return }
var ix: Int = currentItems.indexOf(best); var ix2: Int = (if (ix >= 0) ix else 0); var nm3: String = best.n
currentCh = best; var ep: ExoPlayer? = exoPlayer; if (ep != null) { try { ep.setMediaItem(androidx.media3.common.MediaItem.fromUri(best.u)); ep.prepare(); ep.play() } catch (eP2: Exception) { playSmart(best, currentItems.indexOf(best), true) }; try { var tvN: android.widget.TextView = findViewById(R.id.full_ch_name); tvN.setText(nm3) } catch (eT2: Exception) {} } else playSmart(best, currentItems.indexOf(best), true); Toast.makeText(this, "🔄 تبدّل لـ: " + nm3, Toast.LENGTH_LONG).show() } catch (eS: Exception) {} }

internal fun MainActivity.showQualityDialog() { try { var qI: Array<String> = arrayOf("⚡ تلقائي (ذكي — يخفض وحده عند التعثر)", "🔥 فائقة — 1080p", "✨ عالية — 720p", "⚖️ متوسطة — 480p", "📱 اقتصادية — 360p"); PremiumDialogBuilder152(this).setTitle("🎬 اختر جودة البث").setSingleChoiceItems(qI, userQ + 1, DialogInterface.OnClickListener { d3, w3 -> try { userQ = w3 - 1; settingsPref.edit().putInt("user_q", userQ).apply(); smartQLevel = (if (userQ >= 0) userQ else (if (dataSaver) 3 else 0)); applySmartQ(); if (userQ >= 0) qSwapFor(w3); var nm2: String = (if (userQ < 0) "تلقائي ذكي" else qI.get(w3).substring(2)); Toast.makeText(this, "🎬 الجودة: " + nm2 + " — تُطبّق فوراً على القنوات متعددة الجودات", Toast.LENGTH_LONG).show(); try { d3.dismiss() } catch (eD9: Exception) {} } catch (eQ3: Exception) {} }).setNegativeButton("إلغاء", null).show() } catch (eQD: Exception) {} }

internal fun MainActivity.buildToolsButton() { try { var dm: android.util.DisplayMetrics = getResources().getDisplayMetrics()
if (speedChip != null) return
var anchor: View = findViewById(R.id.btn_show_side_panel) ?: return
var row: android.view.ViewGroup = anchor.getParent() as android.view.ViewGroup
var sc: android.widget.TextView = android.widget.TextView(this); sc.setText("📶 --"); sc.setTextSize(12f); sc.setTextColor(0xFFE8D89A.toInt()); sc.setGravity(android.view.Gravity.CENTER); var bgS: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgS.setColor(0xF20A1226.toInt()); bgS.setCornerRadius(23f * dm.density); bgS.setStroke(1, 0xFFE8D89A.toInt()); sc.setBackgroundDrawable(bgS); sc.setPadding((12 * dm.density).toInt(), 0, (12 * dm.density).toInt(), 0)
var lpS: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(-2, (46 * dm.density).toInt()); lpS.gravity = android.view.Gravity.CENTER_VERTICAL; lpS.leftMargin = (4 * dm.density).toInt(); lpS.rightMargin = (8 * dm.density).toInt()
row.addView(sc); speedChip = sc
} catch (e: Exception) {} }

internal fun MainActivity.showToolsDialog() { try { var qN: String = (if (userQ < 0) "⚡ تلقائي (ذكي)" else (if (userQ == 0) "🔥 فائقة 1080p" else (if (userQ == 1) "✨ عالية 720p" else (if (userQ == 2) "⚖️ متوسطة 480p" else "📱 اقتصادية 360p")))); var dsS: String = "🎬 جودة البث: " + qN
var items: Array<String> = arrayOf("📺 نافذة عائمة (PiP)", "⏰ إيقاف بعد 15 دقيقة", "⏰ إيقاف بعد 30 دقيقة", "⏰ إيقاف بعد 60 دقيقة", "❌ إلغاء مؤقّت النوم", dsS)
PremiumDialogBuilder152(this).setTitle("⚡ أدوات المشغل").setItems(items, DialogInterface.OnClickListener { d, w ->
try { if (w == 0) { if (android.os.Build.VERSION.SDK_INT >= 26 && exoPlayer != null) { var rb2: android.util.Rational = android.util.Rational(16, 9); try { var vs2: androidx.media3.common.VideoSize = exoPlayer!!.getVideoSize(); if (vs2.width > 0 && vs2.height > 0) rb2 = android.util.Rational(vs2.width, vs2.height) } catch (eV2: Exception) {}; enterPictureInPictureMode(android.app.PictureInPictureParams.Builder().setAspectRatio(rb2).build()) } else Toast.makeText(this, "النافذة العائمة تحتاج أندرويد 8+", Toast.LENGTH_SHORT).show() } else if (w == 1 || w == 2 || w == 3) { var mins: Int = (if (w == 1) 15 else (if (w == 2) 30 else 60)); try { if (sleepPending != null) handler.removeCallbacks(sleepPending!!) } catch (eR: Exception) {}; sleepPending = Runnable { try { if(primaryLive151())liveUserPaused151=true;if (exoPlayer != null) exoPlayer!!.pause(); Toast.makeText(this, "😴 مؤقّت النوم: تم الإيقاف. تصبح على خير", Toast.LENGTH_LONG).show() } catch (eP: Exception) {} }; handler.postDelayed(sleepPending!!, mins * 60L * 1000L); Toast.makeText(this, "⏰ سيتوقف التشغيل بعد " + mins + " دقيقة", Toast.LENGTH_LONG).show() } else if (w == 3) { try { if (sleepPending != null) handler.removeCallbacks(sleepPending!!) } catch (eR2: Exception) {}; Toast.makeText(this, "✅ أُلغي مؤقّت النوم", Toast.LENGTH_SHORT).show() } else if (w == 5) { showQualityDialog() }
} catch (eD: Exception) {} }).show() } catch (e: Exception) {} }
