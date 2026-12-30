package com.rabie.tv2.domain.playback

object SmartQuality191 {
 fun maxWidth(level: Int): Int = arrayOf(1920,1280,854,640)[level]
fun qNormName(x: String): String { try { var t: String = x.toLowerCase(); t = Regex("(?i)\\b(fhd|uhd|4k|1080p|1080i|1080|720p|720|480p|480|360p|360|240p|240|hd|sd|hevc|h265|hq|multi|backup)\\b").replace(t, " "); return t.replace(Regex("[\\s:|\\-_.]+"), " ").trim() } catch (e: Exception) { return x.trim() } }
fun qTier(x: String): Int { try { var t: String = x.toLowerCase(); if (Regex("(?i)(fhd|uhd|4k|1080)").containsMatchIn(t)) return 2; if (Regex("(?i)(^|[^a-z])hd([^a-z]|$)|720").containsMatchIn(t)) return 1; return 0 } catch (e: Exception) { return 0 } }
}
