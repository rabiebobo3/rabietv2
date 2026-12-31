package com.rabie.tv2.features.downloads.core

import android.content.Context
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.downloads.OfflineDownloadStatus191
import com.rabie.tv2.domain.downloads.OfflinePolicy148
import com.rabie.tv2.domain.settings.SettingValue191
import java.io.File
import java.io.IOException

/** Validates a local download and owns its feature-scoped playback resume state. */
class OfflinePlaybackSession148(private val context: Context) {
    data class Entry(val downloadId: Long, val title: String, val file: File, val resumePositionMs: Long)

    fun resolve(downloadId: Long): Entry {
        val settings = SettingsFeatureAccess191.from(context)
        try {
            if (settings.refresh().kidsModeEnabled) {
                throw IOException("ألغِ وضع الأطفال بالرقم السري قبل فتح تنزيلاتي")
            }
        } finally {
            settings.close()
        }

        val record = OfflineDownloads148.records(context).firstOrNull { it.id == downloadId }
            ?: throw IOException("التنزيل غير موجود")
        val status = OfflineDownloads148.states(context, listOf(record))[record.id]
        if (status?.status != OfflineDownloadStatus191.SUCCEEDED) {
            throw IOException("التنزيل لم يكتمل بعد")
        }
        val file = OfflineDownloads148.file(context, record)
        if (!file.isFile || file.length() < 16) throw IOException("الملف المحلي مفقود")
        val header = file.inputStream().use { input ->
            val bytes = ByteArray(512)
            val count = input.read(bytes)
            if (count > 0) bytes.copyOf(count) else byteArrayOf()
        }
        OfflinePolicy148.format("", "", header)
        val resumePosition = SettingsFeatureAccess191.readLong(
            context.getSharedPreferences("offline148", Context.MODE_PRIVATE),
            "pos_$downloadId",
            0L
        )
        return Entry(downloadId, record.title, file, resumePosition)
    }

    fun savePosition(downloadId: Long, positionMs: Long, playbackEnded: Boolean) {
        val preferences = context.getSharedPreferences("offline148", Context.MODE_PRIVATE)
        SettingsFeatureAccess191.write(
            preferences,
            "pos_$downloadId",
            SettingValue191.Counter(if (playbackEnded) 0L else positionMs)
        )
    }
}
