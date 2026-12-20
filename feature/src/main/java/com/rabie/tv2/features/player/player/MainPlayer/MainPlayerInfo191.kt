package com.rabie.tv2.features.player.player.MainPlayer

import android.content.DialogInterface;
import android.util.Base64;
import com.bumptech.glide.Glide;
import com.rabie.tv2.core.common.contracts.XtreamCallback191;
import org.json.JSONArray;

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
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.search.TmdbQuery191
import com.rabie.tv2.core.common.ui.getT

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.updateInfoPanel(ch: Ch) { if (screenViews191.ready_tTitle) screenViews191.tTitle.setText(ch.n); if (screenViews191.ready_tDesc) screenViews191.tDesc.setText((if (ch.g != null) ch.g else     ""    )); if (screenViews191.ready_tRating) screenViews191.tRating.setText((if (ch.rating != null) ch.rating else     ""    )); if (screenViews191.ready_tYear) screenViews191.tYear.setText((if (ch.year != null) ch.year else     ""    )); if (screenViews191.ready_tFullChName) screenViews191.tFullChName.setText(ch.n); if (screenViews191.ready_tFullDesc) screenViews191.tFullDesc.setText((if (ch.g != null) ch.g else     ""    )); }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.posKey(c: Ch): String { if (c == null) return       ""      ; var k: String = c.id; if (k == null || k.isEmpty()) k =(if (c.n != null) c.n else     ""    ); if (k.isEmpty() && c.u != null) k = c.u; return       "k_"       + k; }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.saveCurrentPlaybackTime() { try { if (playbackResources191.channelReady && !getT(playbackResources191.currentCh).equals(      "live"      )) { var pos: Long = 0; if (playbackResources191.exoPlayer != null) pos = playbackResources191.exoPlayer!!.getCurrentPosition(); var dur: Long = (if (playbackResources191.exoPlayer != null) playbackResources191.exoPlayer!!.getDuration() else 0); if (pos > 5000 && dur > 0 && pos < dur - 15000) { SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "pos_" + posKey(playbackResources191.currentCh), com.rabie.tv2.domain.settings.SettingValue191.Counter(pos)); } else if (pos > 5000 && dur <= 0) { SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "pos_" + posKey(playbackResources191.currentCh), com.rabie.tv2.domain.settings.SettingValue191.Counter(pos)); } } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.fetchTMDBInfo(ch: Ch) { try { if (ch == null || ch.n == null) return; var cacheKey: String =  "tmdb_"       + ch.id; if (com.rabie.tv2.core.settings.SettingsFeatureAccess191.contains(screenPreferences191.settingsPref, cacheKey)) return; var query: String = com.rabie.tv2.domain.search.TmdbQuery191.encoded(ch.n); if (query.isEmpty()) return; var type: String = (if (getT(ch).equals(      "movie"      ))     "movie"     else     "tv"    ); var url: String =  "https://api.themoviedb.org/3/search/"       + type +       "?api_key="       + com.rabie.tv2.BuildConfig.TMDB_API_KEY +       "&query="       + query +       "&language=ar"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); var results: JsonArray? = (if (obj.has(      "results"      )) obj.getAsJsonArray(      "results"      ) else null); if (results != null && results.size() > 0) { var first: JsonObject = results.get(0).getAsJsonObject(); ch.desc =(if (first.has(      "overview"      )) first.get(      "overview"      ).getAsString() else     ""    ); ch.rating =(if (first.has(      "vote_average"      ))     "⭐ "       + first.get(      "vote_average"      ).getAsString() else     ""    ); ch.year =(if (first.has(      "release_date"      )) first.get(      "release_date"      ).getAsString().split(      "-"      )[0] else ((if (first.has(      "first_air_date"      )) first.get(      "first_air_date"      ).getAsString().split(      "-"      )[0] else     ""    ))); if (first.has(      "poster_path"      ) && !first.get(      "poster_path"      ).isJsonNull()) ch.l =       "https://image.tmdb.org/t/p/w500"       + first.get(      "poster_path"      ).getAsString(); com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, cacheKey, com.rabie.tv2.domain.settings.SettingValue191.Flag(true)); if (playbackResources191.channelReady && playbackResources191.currentCh.id.equals(ch.id)) runOnUiThread({ ->  updateInfoPanel(ch) }); } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }, Response.ErrorListener { error ->}) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(); h.put(      "Accept"      ,       "application/json"      ); return h; } }; req.setTag(sourceRequests191.requestTag); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); sourceRequests191.requestQueue.add(req) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
