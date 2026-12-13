package com.rabie.tv2.features.sources.m3u

import com.rabie.tv2.features.sources.binding.MainM3uScope191

import android.net.Uri;
import android.os.*;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.catalogue.M3uPlaylistParser
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.core.ui.getT

// ═══════════════════════════════════════════════════════════════════
// MainM3u.kt — قوائم M3U والتحميل العام للبيانات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainM3uScope191.getM3UAttr(line: String, key: String): String =
    com.rabie.tv2.domain.catalogue.M3uPlaylistParser().attribute(line, key)

internal fun MainM3uScope191.getOrCreateM3uSeries(group: String, name: String, logo: String): Ch { var group: String = group; var name: String = name; var logo: String = logo; if (group == null || group.isEmpty()) group =       "عام"      ; if (name == null || name!!.isEmpty()) name = group; if (logo == null) logo =       ""      ; var key: String = group +       "|"       + name; var existing: Ch? = catalogueStore191.m3uSeriesFolders.get(key); if (existing != null) { if ((existing.l == null || existing.l.isEmpty()) && !logo.isEmpty()) existing.l = logo; return existing; }; var s: Ch = Ch(); s.n = name; s.u =       ""      ; s.g = group; s.l = logo; s.id =       "m3u_series_"       + Integer.toHexString(key.hashCode()); s.pid =       "root"      ; s.isF =       "1"      ; s.streamType =       "series"      ; s.streamId = s.id; s.order = catalogueStore191.database.size; synchronized (catalogueStore191.database) { catalogueStore191.database.add(s); }; catalogueStore191.series.getOrPut(group) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(s); catalogueStore191.m3uSeriesFolders.put(key, s); return s; }

internal fun MainM3uScope191.getOrCreateM3uSeason(seriesFolder: Ch, seasonNum: Int, logo: String): Ch? { var logo: String = logo; if (seriesFolder == null) return null; if (logo == null) logo =       ""      ; var key: String = seriesFolder.id +       "|"       + seasonNum; var existing: Ch? = catalogueStore191.m3uSeasonFolders.get(key); if (existing != null) { if ((existing.l == null || existing.l.isEmpty()) && !logo.isEmpty()) existing.l = logo; return existing; }; var s: Ch = Ch(); s.n =       "الموسم "       + seasonNum; s.u =       ""      ; s.g = seriesFolder.g; s.l = logo; s.id =       "m3u_season_"       + seriesFolder.id +       "_"       + seasonNum; s.pid = seriesFolder.id; s.isF =       "1"      ; s.streamType =       "season"      ; s.streamId = java.util.Objects.toString(seasonNum); s.movieId = seriesFolder.streamId; s.seasonId = java.util.Objects.toString(seasonNum); s.order = catalogueStore191.database.size; synchronized (catalogueStore191.database) { catalogueStore191.database.add(s); }; catalogueStore191.m3uSeasonFolders.put(key, s); return s; }

internal fun MainM3uScope191.addM3UItem(c: Ch) { if (c == null) return; if (navigationState191.isKidsMode && isAdultContent(c)) return; if (c.id == null || c.id.isEmpty()) c.id =       "m3u_"       + UUID.randomUUID().toString(); if (c.g == null || c.g.isEmpty()) c.g =       "عام"      ; if (c.pid == null || c.pid.isEmpty()) c.pid =       "root"      ; var type: String = (if (c.streamType == null)     ""     else c.streamType.toLowerCase()); if (      "1"      .equals(c.isF) || type!!.equals(      "series"      ) || type!!.equals(      "season"      )) { if (type!!.isEmpty()) c.streamType =(if ((c.pid != null && !      "root"      .equals(c.pid)))     "season"     else     "series"    ); if (c.streamId == null || c.streamId.isEmpty()) c.streamId = c.id; if (      "season"      .equals(c.streamType) && (c.movieId == null || c.movieId.isEmpty()) && c.pid != null && !      "root"      .equals(c.pid)) c.movieId = c.pid; synchronized (catalogueStore191.database) { catalogueStore191.database.add(c); }; if (getT(c).equals(      "series"      )) catalogueStore191.series.getOrPut(c.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) } .add(c); return; }; if (!type!!.equals(      "movie"      ) && !type!!.equals(      "live"      )) { var title: String = (if (c.n == null)     ""     else c.n); var seasonNum: Int = -1; var seriesName: String =  ""      ; var m1: Matcher = Pattern.compile(      "(?i)\\bS\\s*(\\d+)\\s*E\\s*\\d+\\b"      ).matcher(title); var m2: Matcher = Pattern.compile(      "(?i)\\b(\\d{1,2})x\\d{1,3}\\b"      ).matcher(title); var m3: Matcher = Pattern.compile(      "الموسم\\s*(\\d+)"      ).matcher(title); var m4: Matcher = Pattern.compile(      "(?i)Episode\\s*\\d+"      ).matcher(title); var m5: Matcher = Pattern.compile(      "الحلقة\\s*(\\d+)"      ).matcher(title); if (m1.find()) { seasonNum = Integer.parseInt(m1.group(1)); seriesName = title.substring(0, m1.start()).trim(); } else if (m2.find()) { seasonNum = Integer.parseInt(m2.group(1)); seriesName = title.substring(0, m2.start()).trim(); } else if (m3.find()) { seasonNum = Integer.parseInt(m3.group(1)); seriesName = title.substring(0, m3.start()).trim(); } else if (m4.find()) { seasonNum = 1; seriesName = title.substring(0, m4.start()).trim(); } else if (m5.find()) { seasonNum = 1; seriesName = title.substring(0, m5.start()).trim(); }; if (seasonNum > 0) { seriesName = seriesName.trim(); while (seriesName.endsWith(      "-"      ) || seriesName.endsWith(      "_"      )) seriesName = seriesName.substring(0, seriesName.length - 1).trim(); if (seriesName.isEmpty()) seriesName = c.g; var seriesFolder: Ch = getOrCreateM3uSeries(c.g, seriesName, c.l); var seasonFolder: Ch? = getOrCreateM3uSeason(seriesFolder, seasonNum, c.l); if (seasonFolder != null) { c.pid = seasonFolder.id; c.streamType =       "episode"      ; c.movieId = seriesFolder.streamId; c.seasonId = java.util.Objects.toString(seasonNum); if (seriesFolder.l == null || seriesFolder.l.isEmpty()) seriesFolder.l = c.l; if (seasonFolder.l == null || seasonFolder.l.isEmpty()) seasonFolder.l = c.l; } } }; synchronized (catalogueStore191.database) { catalogueStore191.database.add(c); }; var t: String = getT(c); var target: MutableMap<String, MutableList<Ch>> = (if (t.equals(      "movie"      )) catalogueStore191.movie else ((if (t.equals(      "series"      )) catalogueStore191.series else catalogueStore191.live))); target.getOrPut(c.g) {  ArrayList() } .add(c); }

internal fun MainM3uScope191.loadData() = createSourceLoader191().load()

internal fun MainM3uScope191.readLocalM3U(uri: Uri) { try {
    contentResolver.openInputStream(uri)!!.bufferedReader().use { parseReader135(it) }
    navigationState191.loadedThisSession = true; if(catalogueRefreshState191.active)finishRefresh151(catalogueStore191.database.isNotEmpty())else setModeAfterLoad()
} catch (e: Exception) { if(catalogueRefreshState191.active)finishRefresh151(false);Toast.makeText(this, "خطأ في قراءة الملف", Toast.LENGTH_LONG).show() } }

internal fun MainM3uScope191.fetchM3U(url: String) {
    val generation = sourceRequests191.m3uGeneration.incrementAndGet()
    val currentSource = sourceActivationLease(sourceRuntime191.activeServerId)
    val request = sourceRequests191.playlist.begin(generation, { sourceRequests191.m3uGeneration.get() }, currentSource)
    if (!request.isCurrent()) return
    showLoading(true)
    Thread {
        val downloader = createPlaylistDownloader191()
        if (!request.attachCancellation { downloader.cancel() }) {
            request.complete()
            return@Thread
        }
        try {
            val file = downloader.download(url) {
                if (!request.isCurrent()) throw java.io.InterruptedIOException("Cancelled")
            }
            runOnUiThread {
                val ownsResult = request.isCurrent()
                try {
                    if (ownsResult) {
                        file.bufferedReader(Charsets.UTF_8).use { parseReader135(it) }
                        navigationState191.loadedThisSession = true; smartPlayback191.m3uRetries = 0
                        if (catalogueRefreshState191.active) finishRefresh151(catalogueStore191.database.isNotEmpty()) else setModeAfterLoad()
                    }
                } finally {
                    file.delete()
                    request.complete()
                    if (ownsResult) showLoading(false)
                }
            }
        } catch (error: Exception) {
            runOnUiThread {
                val ownsFailure = request.isCurrent()
                if (ownsFailure) {
                    showLoading(false)
                    if (catalogueRefreshState191.active) finishRefresh151(false)
                    Toast.makeText(this, "تعذر تحميل قائمة M3U: " + error.message, Toast.LENGTH_LONG).show()
                }
                request.complete()
            }
        }
    }.start()
}

internal fun MainM3uScope191.parse(text: String) { text.reader().buffered().use { parseReader135(it) } }

internal fun MainM3uScope191.parseReader135(reader: java.io.BufferedReader) {
    catalogueStore191.database.clear(); catalogueStore191.live.clear(); catalogueStore191.movie.clear(); catalogueStore191.series.clear()
    catalogueStore191.m3uSeriesFolders.clear(); catalogueStore191.m3uSeasonFolders.clear()
    com.rabie.tv2.domain.catalogue.M3uPlaylistParser().read(reader, { catalogueStore191.database.size }) { record ->
        val channel = Ch()
        channel.n = record.n
        channel.u = record.u
        channel.g = record.g
        channel.l = record.l
        channel.id = record.id
        channel.pid = record.pid
        channel.isF = record.isF
        channel.streamType = record.streamType
        channel.movieId = record.movieId
        channel.seasonId = record.seasonId
        channel.order = record.order
        addM3UItem(channel)
    }
}
