package com.rabie.tv2.domain.compat
object CatalogueSafety136 {
    fun <T> snapshot(list: MutableList<T>): List<T> = synchronized(list) { ArrayList(list) }
}

object RescueNames136 {
    fun aliases(text: String): List<String> = text.split('|', ',', '،', ';', '\n').map { it.trim() }.filter { it.isNotEmpty() }
    fun normalize(text: String): String {
        var s = text.lowercase(java.util.Locale.ROOT).trim()
        s = s.replace(Regex("^ar[\\s|:_-]+"), "")
        s = s.replace("sports", "sport")
        s = s.replace(Regex("fhd|uhd|h\\.?265|hevc|1080p|720p|2160p|4k|hd|sd"), "")
        s = s.map { c -> when (c) {
            in '٠'..'٩' -> ('0'.code + (c.code - '٠'.code)).toChar()
            in '۰'..'۹' -> ('0'.code + (c.code - '۰'.code)).toChar()
            else -> c
        } }.joinToString("")
        return s.replace(Regex("[\\s|:_.\\-/]+"), "")
    }
}
