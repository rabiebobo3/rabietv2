package com.rabie.tv2.domain.updates

/**
 * Pure-JVM update metadata validation, dialog message formatting, chunk progress,
 * Base64 chunk unquoting, and APK version-gate policy extracted from
 * HomeActivityUpdates and LoginActivityUpdates (continuation 103).
 */
object UpdatePolicy191 {
    const val MIN_PARTS = 1
    const val MAX_PARTS = 200
    const val MIN_APK_BYTES = 1_000_000L

    fun isInAppPartsValid(parts: Int): Boolean = parts in MIN_PARTS..MAX_PARTS

    fun formatUpdateDialogMessage(
        latest: Int,
        sizeBytes: Long,
        parts: Int,
        msg: String?,
        inAppPrompt: String,
        externalPrompt: String
    ): String {
        val inApp = isInAppPartsValid(parts)
        val sizePart = if (sizeBytes > 0L) " — الحجم: ${maxOf(1L, sizeBytes / (1024L * 1024L))}MB" else ""
        val cleanMsg = msg?.takeIf { it.isNotEmpty() }?.let { "$it\n" } ?: ""
        val tail = if (inApp) inAppPrompt else externalPrompt
        return "إصدار جديد ($latest) متاح الآن$sizePart.\n$cleanMsg$tail"
    }

    fun cleanBase64Part(raw: String?): String? {
        var s = raw?.trim() ?: return null
        if (s.startsWith("\"")) s = s.substring(1)
        if (s.endsWith("\"")) s = s.substring(0, s.length - 1)
        return if (s.isEmpty() || s == "null") null else s
    }

    fun partProgressPercent(partIndex: Int, totalParts: Int): Int {
        if (totalParts <= 0) return 0
        val raw = ((partIndex.coerceAtLeast(0) + 1).toLong() * 100L / totalParts.toLong()).toInt()
        return raw.coerceIn(0, 99)
    }

    fun isApkFileComplete(fileBytes: Long): Boolean = fileBytes >= MIN_APK_BYTES

    fun isApkNewerThanInstalled(apkVersionCode: Int, currentVersionCode: Int): Boolean =
        apkVersionCode == -1 || apkVersionCode > currentVersionCode
}
