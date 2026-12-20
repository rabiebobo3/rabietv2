package com.rabie.tv2.features.downloads.core

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.rabie.tv2.domain.downloads.OfflineDownloadFailure191
import com.rabie.tv2.domain.downloads.OfflineDownloadPlatform191
import com.rabie.tv2.domain.downloads.OfflineDownloadSnapshot191
import com.rabie.tv2.domain.downloads.OfflineDownloadStatus191

/** Maps Android integer constants at the adapter boundary; exposed internally for contract tests. */
internal object OfflineDownloadManagerStateMapper148 {
    fun map(id: Long, rawStatus: Int, rawReason: Int, downloaded: Long, total: Long): OfflineDownloadSnapshot191 {
        val status = when (rawStatus) {
            DownloadManager.STATUS_PENDING -> OfflineDownloadStatus191.PENDING
            DownloadManager.STATUS_RUNNING -> OfflineDownloadStatus191.RUNNING
            DownloadManager.STATUS_PAUSED -> OfflineDownloadStatus191.PAUSED
            DownloadManager.STATUS_SUCCESSFUL -> OfflineDownloadStatus191.SUCCEEDED
            DownloadManager.STATUS_FAILED -> OfflineDownloadStatus191.FAILED
            else -> OfflineDownloadStatus191.UNKNOWN
        }
        val failure = when (rawReason) {
            DownloadManager.ERROR_INSUFFICIENT_SPACE -> OfflineDownloadFailure191.INSUFFICIENT_SPACE
            DownloadManager.ERROR_CANNOT_RESUME -> OfflineDownloadFailure191.CANNOT_RESUME
            DownloadManager.ERROR_HTTP_DATA_ERROR, DownloadManager.ERROR_UNHANDLED_HTTP_CODE -> OfflineDownloadFailure191.NETWORK
            DownloadManager.ERROR_FILE_ERROR, DownloadManager.ERROR_DEVICE_NOT_FOUND -> OfflineDownloadFailure191.STORAGE
            else -> if (status == OfflineDownloadStatus191.FAILED) OfflineDownloadFailure191.UNKNOWN else OfflineDownloadFailure191.NONE
        }
        return OfflineDownloadSnapshot191(id, status, downloaded, total, failure)
    }
}

/** Data adapter: translates Android DownloadManager rows into domain lifecycle snapshots. */
internal class OfflineDownloadManagerGateway148(private val context: Context) : OfflineDownloadPlatform191 {
    private fun manager() = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    override fun snapshots(ids: List<Long>): Map<Long, OfflineDownloadSnapshot191> {
        if (ids.isEmpty()) return emptyMap()
        val result = HashMap<Long, OfflineDownloadSnapshot191>()
        manager().query(DownloadManager.Query().setFilterById(*ids.toLongArray()))?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID))
                val rawStatus = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                val rawReason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                result[id] = OfflineDownloadManagerStateMapper148.map(
                    id,
                    rawStatus,
                    rawReason,
                    cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                )
            }
        }
        return result
    }

    override fun enqueue(url: String, title: String, filename: String, headers: Map<String, String>): Long {
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(title.take(160))
            .setDescription("Rabie TV — مشاهدة دون إنترنت")
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_MOVIES, "offline148/$filename")
        headers.forEach { (name, value) -> request.addRequestHeader(name, value) }
        return manager().enqueue(request)
    }

    override fun remove(id: Long) { manager().remove(id) }
}
