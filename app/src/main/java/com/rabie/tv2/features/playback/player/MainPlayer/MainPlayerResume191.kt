package com.rabie.tv2.features.playback.player.MainPlayer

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
import com.rabie.tv2.core.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.showResumeDialog(c: Ch, savedPos: Long, playFromStart: Runnable, playResume: Runnable) {
try {
var timeStr: String = formatTime(savedPos)
PremiumDialogBuilder152(this)
.setTitle(      "▶️ متابعة المشاهدة؟"      )
.setMessage(      "توقفت عند "       + timeStr +       "\n"       + c.n +       "\n\nهل تريد المتابعة؟"      )
.setPositiveButton(      "▶️ متابعة من "       + timeStr, DialogInterface.OnClickListener { d,w ->  playResume.run() })
.setNegativeButton(      "🔄 من البداية"      , DialogInterface.OnClickListener { d,w ->  playFromStart.run() })
.setNeutralButton(      "إلغاء"      , null)
.show();
} catch (e: Exception) { playResume.run(); }
}
