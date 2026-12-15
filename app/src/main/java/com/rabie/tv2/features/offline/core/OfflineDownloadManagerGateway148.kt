package com.rabie.tv2.features.offline.core

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment

/** Android DownloadManager boundary for the offline feature. */
internal class OfflineDownloadManagerGateway148(private val context: Context) {
    private fun manager() = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    fun states(records: List<OfflineDownloads148.Record>): Map<Long, OfflineDownloads148.State> {
        val result = HashMap<Long, OfflineDownloads148.State>()
        if (records.isEmpty()) return result
        manager().query(DownloadManager.Query().setFilterById(*records.map { it.id }.toLongArray()))?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID))
                result[id] = OfflineDownloads148.State(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                )
            }
        }
        return result
    }


    fun enqueue(url: String, title: String, filename: String, headers: Map<String, String>): Long {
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

    fun isFailed(state: OfflineDownloads148.State): Boolean =
        state.code == DownloadManager.STATUS_FAILED

    fun remove(downloadId: Long) {
        manager().remove(downloadId)
    }
}
