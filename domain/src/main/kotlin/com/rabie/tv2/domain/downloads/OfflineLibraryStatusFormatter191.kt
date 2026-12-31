package com.rabie.tv2.domain.downloads

/**
 * Pure-JVM status text and download progress percentage formatter extracted from
 * OfflineLibraryPresentation191 (continuation 102).
 */
object OfflineLibraryStatusFormatter191 {
    private const val BYTES_PER_MIB = 1_048_576L

    fun progressPercent(downloadedBytes: Long, totalBytes: Long): Int =
        if (totalBytes > 0L) (downloadedBytes.coerceAtLeast(0L) * 100L / totalBytes).toInt().coerceIn(0, 100) else 0

    fun formatStatus(
        status: OfflineDownloadStatus191?,
        failure: OfflineDownloadFailure191?,
        downloadedBytes: Long,
        totalBytes: Long,
        fileBytes: Long,
        usable: Boolean
    ): String {
        val safeDownloaded = downloadedBytes.coerceAtLeast(0L)
        val safeFileBytes = fileBytes.coerceAtLeast(0L)
        return when (status) {
            OfflineDownloadStatus191.SUCCEEDED ->
                if (usable) "✓  جاهز للمشاهدة دون إنترنت  •  ${safeFileBytes / BYTES_PER_MIB} MB"
                else "الملف المحلي مفقود أو ليس فيديو مباشرًا صالحًا"
            OfflineDownloadStatus191.RUNNING ->
                if (totalBytes > 0L) {
                    val pct = progressPercent(safeDownloaded, totalBytes)
                    "جاري التنزيل: $pct% — ${safeDownloaded / BYTES_PER_MIB}/${totalBytes / BYTES_PER_MIB} MB"
                } else {
                    "جاري التنزيل: ${safeDownloaded / BYTES_PER_MIB} MB"
                }
            OfflineDownloadStatus191.PENDING -> "في انتظار بدء التنزيل"
            OfflineDownloadStatus191.PAUSED -> "في انتظار الشبكة أو سماح النظام بالمتابعة"
            OfflineDownloadStatus191.FAILED -> when (failure) {
                OfflineDownloadFailure191.INSUFFICIENT_SPACE -> "فشل: المساحة غير كافية"
                OfflineDownloadFailure191.CANNOT_RESUME -> "انقطع التنزيل ولم يقبل السيرفر استكماله"
                else -> "فشل التنزيل؛ احذفه وأعد المحاولة من الفيلم أو الحلقة"
            }
            else -> "التنزيل لم يعد موجودًا في مدير النظام"
        }
    }
}
