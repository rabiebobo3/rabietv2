package com.rabie.tv2.features.downloads.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Persisted row value is shared with the App host without exposing screen or Activity state. */
data class OfflineDownloadRecord148(val id: Long, val key: String, val title: String, val filename: String, val kind: String)

/** Owns the persisted offline-library index; it deliberately knows nothing about download orchestration or UI. */
class OfflineRecordStore148 {
    private fun preferences(context: Context) =
        context.getSharedPreferences("offline148", Context.MODE_PRIVATE)

    @Synchronized
    fun read(context: Context): List<OfflineDownloadRecord148> = try {
        val array = JSONArray(preferences(context).getString("items", "[]"))
        buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    OfflineDownloadRecord148(
                        item.getLong("id"), item.getString("key"), item.getString("title"),
                        item.getString("filename"), item.optString("kind")
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    @Synchronized
    fun write(context: Context, records: List<OfflineDownloadRecord148>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject()
                    .put("id", record.id)
                    .put("key", record.key)
                    .put("title", record.title)
                    .put("filename", record.filename)
                    .put("kind", record.kind)
            )
        }
        check(preferences(context).edit().putString("items", array.toString()).commit()) {
            "تعذر حفظ سجل التنزيلات"
        }
    }

    fun clearPosition(context: Context, downloadId: Long) {
        preferences(context).edit().remove("pos_$downloadId").apply()
    }
}
