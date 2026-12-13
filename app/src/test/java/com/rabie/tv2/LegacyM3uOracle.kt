package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.M3uRecord;
import com.rabie.tv2.features.sources.m3u.addM3UItem
import com.rabie.tv2.features.sources.m3u.getM3UAttr
import com.rabie.tv2.features.sources.m3u.parseReader135
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Frozen177 characterization oracle; not shipped. */
class LegacyM3uOracle {
 val database = ArrayList<M3uRecord>()
 fun addM3UItem(record: M3uRecord) { database.add(record) }
fun getM3UAttr(line: String, key: String): String { if (line == null || key == null) return       ""      ; try { var m1: Matcher = Pattern.compile(key +       "=\"([^\"]*)\""      , Pattern.CASE_INSENSITIVE).matcher(line); if (m1.find()) return m1.group(1).trim(); var m2: Matcher = Pattern.compile(key +       "=([^\\s]+)"      , Pattern.CASE_INSENSITIVE).matcher(line); if (m2.find()) return m2.group(1).trim(); } catch (e: Exception) {}; return       ""      ; }
fun parseReader135(reader: java.io.BufferedReader) { try { database.clear(); var cur: M3uRecord? = null; while (true) { val raw135 = reader.readLine() ?: break; val l = raw135.trim().removePrefix("\uFEFF"); if (l.contains(      "#EXTINF:"      )) { cur = M3uRecord(); var lastComma: Int = l.lastIndexOf(      ","      ); cur.n =(if (lastComma > 0) l.substring(lastComma + 1).trim() else     "Unknown"    ); cur.g = getM3UAttr(l,       "group-title"      ); if (cur.g.isEmpty()) cur.g =       "عام"      ; cur.l = getM3UAttr(l,       "tvg-logo"      ); cur.id =(if (l.contains(      "tvg-id=\""      )) l.split(      "tvg-id=\""      )[1].split(      "\""      )[0] else     ""    ); cur.pid =(if (l.contains(      "parent-id=\""      )) l.split(      "parent-id=\""      )[1].split(      "\""      )[0] else     "root"    ); cur.isF =(if (l.contains(      "is-folder=\""      )) l.split(      "is-folder=\""      )[1].split(      "\""      )[0] else     "0"    ); var customType: String = getM3UAttr(l, "r-type"); if (customType.isEmpty()) customType = getM3UAttr(l,       "type"      ); if (customType.isEmpty()) customType = getM3UAttr(l,       "stream-type"      ); if (!customType.isEmpty()) cur.streamType = customType.toLowerCase(); var seriesId: String = getM3UAttr(l,       "series-id"      ); if (!seriesId.isEmpty()) cur.movieId = seriesId; var seasonNumber: String = getM3UAttr(l,       "season-number"      ); if (!seasonNumber.isEmpty()) { cur.seasonId = seasonNumber; if (cur.streamType == null || cur.streamType.isEmpty()) cur.streamType =       "episode"      ; }; if (!      "root"      .equals(cur.pid) && (cur.streamType == null || cur.streamType.isEmpty())) cur.streamType =       "episode"      ; cur.order = database.size; } else if (cur != null && !l.trim().isEmpty() && !l.trim().startsWith(      "#"      )) { var url: String = l.trim(); var isValidUrl: Boolean = url!!.startsWith(      "http"      ) || url!!.startsWith(      "rtmp"      ) || url!!.startsWith(      "rtsp"      ) || url!!.startsWith(      "mms"      ) || url!!.startsWith(      "magnet"      ) || url!!.startsWith(      "file"      ) || url!!.contains(      "://"      ); if (isValidUrl) { cur!!.u = url; addM3UItem(cur); cur = null; } } } } catch (e: Exception) {} }

}
