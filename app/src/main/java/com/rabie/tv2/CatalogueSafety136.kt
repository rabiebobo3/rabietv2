package com.rabie.tv2

object CatalogueSafety136 {
    fun <T> snapshot(list: MutableList<T>): List<T> = synchronized(list) { ArrayList(list) }
}

/** Return 1 for the first retry, 2 for rescue, 0 for a duplicate callback. */
class LiveFailureBudget136 {
    private var key = ""
    private var last = Long.MIN_VALUE
    private var start = 0L
    private var failures = 0
    @Synchronized fun reset() { key = ""; last = Long.MIN_VALUE; failures = 0 }
    @Synchronized fun record(channel: String, now: Long): Int {
        if (channel != key || now - start > 120000L) {
            key = channel; failures = 0; last = Long.MIN_VALUE; start = now
        }
        if (last != Long.MIN_VALUE && now - last < 1000L) return 0
        last = now; failures++
        return if (failures == 1) 1 else 2
    }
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
