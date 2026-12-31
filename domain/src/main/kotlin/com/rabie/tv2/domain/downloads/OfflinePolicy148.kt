package com.rabie.tv2.domain.downloads

/** Pure rules shared by preflight, library and tests. No player/Cast/rescue dependency. */
object OfflinePolicy148 {
    fun canDownload(isFavorite: String, streamType: String, contentType: String, parentId: String): Boolean =
        isFavorite != "1" && (
            streamType == "movie" || streamType == "episode" || contentType == "movie" ||
                (contentType == "series" && parentId != "root")
        )

    fun http(url: String): Boolean = try { val u=java.net.URI(url); (u.scheme.equals("http",true)||u.scheme.equals("https",true)) && !u.host.isNullOrEmpty() } catch (_: Exception) {false}
    fun format(url: String, mime: String, bytes: ByteArray): String {
        val type=mime.lowercase(java.util.Locale.ROOT)
        val path=try {java.net.URI(url).path.orEmpty().lowercase(java.util.Locale.ROOT)}catch (_:Exception){""}
        val text=bytes.toString(Charsets.UTF_8).trimStart('\uFEFF',' ','\r','\n','\t').take(100).lowercase(java.util.Locale.ROOT)
        if(path.endsWith(".m3u8") || path.endsWith(".mpd") || type.contains("mpegurl") || type.contains("dash+xml") || text.startsWith("#extm3u") || text.startsWith("<?xml") || text.startsWith("<mpd")) throw java.io.IOException("هذا الرابط قائمة بث HLS/DASH؛ تنزيلها غير مدعوم في هذه التجربة")
        if(type.contains("text/html") || type.contains("application/json") || text.startsWith("<html") || text.startsWith("<!doctype") || text.startsWith("{") || text.startsWith("[")) throw java.io.IOException("السيرفر أعاد صفحة أو رسالة خطأ بدل ملف فيديو")
        if(bytes.size>=12 && bytes.copyOfRange(4,8).toString(Charsets.US_ASCII)=="ftyp") return "mp4"
        if(bytes.size>=4 && bytes[0]==0x1a.toByte() && bytes[1]==0x45.toByte() && bytes[2]==0xdf.toByte() && bytes[3]==0xa3.toByte()) return "mkv"
        if(bytes.size>188 && bytes[0]==0x47.toByte() && bytes[188]==0x47.toByte()) return "ts"
        if(bytes.size>=12 && bytes.copyOfRange(0,4).toString(Charsets.US_ASCII)=="RIFF" && bytes.copyOfRange(8,12).toString(Charsets.US_ASCII)=="AVI ") return "avi"
        throw java.io.IOException("لم نتعرف على ملف فيديو مباشر؛ لن نحفظ رابطًا قد لا يعمل دون إنترنت")
    }
    fun key(identity: String): String = java.security.MessageDigest.getInstance("SHA-256").digest(identity.toByteArray(Charsets.UTF_8)).joinToString(""){"%02x".format(it.toInt() and 255)}
    fun enoughSpace(available: Long, expected: Long): Boolean = available >= 32L*1024*1024 + if(expected>0) expected else 64L*1024*1024
}
