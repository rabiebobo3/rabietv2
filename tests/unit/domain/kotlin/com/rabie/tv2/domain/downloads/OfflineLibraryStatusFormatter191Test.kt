package com.rabie.tv2.domain.downloads

import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineLibraryStatusFormatter191Test {
    @Test
    fun formatsSucceededUsableAndInvalidStates() {
        assertEquals(
            "✓  جاهز للمشاهدة دون إنترنت  •  10 MB",
            OfflineLibraryStatusFormatter191.formatStatus(
                OfflineDownloadStatus191.SUCCEEDED,
                null,
                10L * 1_048_576L,
                10L * 1_048_576L,
                10L * 1_048_576L,
                usable = true
            )
        )
        assertEquals(
            "الملف المحلي مفقود أو ليس فيديو مباشرًا صالحًا",
            OfflineLibraryStatusFormatter191.formatStatus(
                OfflineDownloadStatus191.SUCCEEDED,
                null,
                0L,
                0L,
                0L,
                usable = false
            )
        )
    }

    @Test
    fun formatsRunningWithAndWithoutKnownTotal() {
        assertEquals(
            "جاري التنزيل: 50% — 5/10 MB",
            OfflineLibraryStatusFormatter191.formatStatus(
                OfflineDownloadStatus191.RUNNING,
                null,
                5L * 1_048_576L,
                10L * 1_048_576L,
                0L,
                usable = false
            )
        )
        assertEquals(
            "جاري التنزيل: 3 MB",
            OfflineLibraryStatusFormatter191.formatStatus(
                OfflineDownloadStatus191.RUNNING,
                null,
                3L * 1_048_576L,
                0L,
                0L,
                usable = false
            )
        )
    }

    @Test
    fun formatsPendingPausedFailedAndMissingStates() {
        assertEquals(
            "في انتظار بدء التنزيل",
            OfflineLibraryStatusFormatter191.formatStatus(OfflineDownloadStatus191.PENDING, null, 0L, 0L, 0L, false)
        )
        assertEquals(
            "في انتظار الشبكة أو سماح النظام بالمتابعة",
            OfflineLibraryStatusFormatter191.formatStatus(OfflineDownloadStatus191.PAUSED, null, 0L, 0L, 0L, false)
        )
        assertEquals(
            "فشل: المساحة غير كافية",
            OfflineLibraryStatusFormatter191.formatStatus(
                OfflineDownloadStatus191.FAILED,
                OfflineDownloadFailure191.INSUFFICIENT_SPACE,
                0L,
                0L,
                0L,
                false
            )
        )
        assertEquals(
            "انقطع التنزيل ولم يقبل السيرفر استكماله",
            OfflineLibraryStatusFormatter191.formatStatus(
                OfflineDownloadStatus191.FAILED,
                OfflineDownloadFailure191.CANNOT_RESUME,
                0L,
                0L,
                0L,
                false
            )
        )
        assertEquals(
            "فشل التنزيل؛ احذفه وأعد المحاولة من الفيلم أو الحلقة",
            OfflineLibraryStatusFormatter191.formatStatus(OfflineDownloadStatus191.FAILED, null, 0L, 0L, 0L, false)
        )
        assertEquals(
            "التنزيل لم يعد موجودًا في مدير النظام",
            OfflineLibraryStatusFormatter191.formatStatus(null, null, 0L, 0L, 0L, false)
        )
    }

    @Test
    fun computesBoundedProgressPercent() {
        assertEquals(0, OfflineLibraryStatusFormatter191.progressPercent(500L, 0L))
        assertEquals(0, OfflineLibraryStatusFormatter191.progressPercent(-100L, 1000L))
        assertEquals(50, OfflineLibraryStatusFormatter191.progressPercent(500L, 1000L))
        assertEquals(100, OfflineLibraryStatusFormatter191.progressPercent(1500L, 1000L))
    }
}
