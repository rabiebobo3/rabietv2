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
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.features.sources.xtream.*

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.fetchShortEpg(c: Ch) {
try {
if (c == null || c.streamId == null || c.streamId.isEmpty()) return;
if (navigationState191.epgNowCache.containsKey(c.id)) return;
var params: MutableMap<String, String> = HashMap()
params.put(      "stream_id"      , c.streamId);
fetchXtreamApi(      "get_short_epg"      , params, object : XtreamCallback191 {
 public override fun onSuccess(res: String?) {
try {
var arr = org.json.JSONArray(res)
var now: String =   ""
var next =   ""
if (arr!!.length() > 0) now = decB64(arr!!.getJSONObject(0).optString(      "title"      ,       ""      ));
if (arr!!.length() > 1) next = decB64(arr!!.getJSONObject(1).optString(      "title"      ,       ""      ));
if (!now.isEmpty()) {
navigationState191.epgNowCache.put(c.id, now);
var fNow: String = now
var fNext = next
runOnUiThread({ ->
try {
if (playbackResources191.channelReady && c.id != null && c.id.equals(playbackResources191.currentCh.id) && screenViews191.ready_tDesc && catalogueScreenState.mode.equals(      "live"      )) screenViews191.tDesc.setText(c.g +       " • "       + fNow);
Toast.makeText(this@fetchShortEpg,       "📺 الآن: "       + fNow + ((if (fNext.isEmpty())     ""     else     "\n⏭ التالي: "       + fNext)), Toast.LENGTH_LONG).show();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
});
}
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}
 public override fun onError(err: String?) {}
});
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.decB64(s: String): String {
try {
if (s == null || s.isEmpty()) return       "";
if (s.matches(Regex("[A-Za-z0-9+/=]+")) && s.length % 4 == 0 && s.length > 8) {
var b: ByteArray = android.util.Base64.decode(s, android.util.Base64.DEFAULT)
var d: String = String(b).trim()
return(if (d.isEmpty()) s else d);
}
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
return s;
}
