package com.rabie.tv2.features.downloads.core

import android.app.DownloadManager
import com.rabie.tv2.domain.downloads.OfflineDownloadFailure191
import com.rabie.tv2.domain.downloads.OfflineDownloadStatus191
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineDownloadManagerAdapter148Test {
    @Test fun mapsRunningProgressWithoutLeakingAndroidStatus() {
        val state = OfflineDownloadManagerStateMapper148.map(
            17L, DownloadManager.STATUS_RUNNING, 0, 250L, 1000L
        )
        assertEquals(OfflineDownloadStatus191.RUNNING, state.status)
        assertEquals(25, state.progressPercent)
        assertEquals(OfflineDownloadFailure191.NONE, state.failure)
    }

    @Test fun mapsSystemPauseAndSuccessfulCompletion() {
        val paused = OfflineDownloadManagerStateMapper148.map(
            18L, DownloadManager.STATUS_PAUSED, DownloadManager.PAUSED_WAITING_FOR_NETWORK, 0L, -1L
        )
        val complete = OfflineDownloadManagerStateMapper148.map(
            19L, DownloadManager.STATUS_SUCCESSFUL, 0, 500L, 500L
        )
        assertEquals(OfflineDownloadStatus191.PAUSED, paused.status)
        assertEquals(OfflineDownloadStatus191.SUCCEEDED, complete.status)
    }

    @Test fun mapsPlatformFailureReasonsIntoDomainCategories() {
        val space = OfflineDownloadManagerStateMapper148.map(
            20L, DownloadManager.STATUS_FAILED, DownloadManager.ERROR_INSUFFICIENT_SPACE, 0L, 100L
        )
        val network = OfflineDownloadManagerStateMapper148.map(
            21L, DownloadManager.STATUS_FAILED, DownloadManager.ERROR_HTTP_DATA_ERROR, 10L, 100L
        )
        assertEquals(OfflineDownloadFailure191.INSUFFICIENT_SPACE, space.failure)
        assertEquals(OfflineDownloadFailure191.NETWORK, network.failure)
    }
}
