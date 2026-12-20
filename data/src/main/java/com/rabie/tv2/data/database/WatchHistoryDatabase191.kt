package com.rabie.tv2.data.database

import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rabie.tv2.domain.history.WatchHistoryPersistence191
import com.rabie.tv2.domain.model.ChannelRecord
import java.lang.reflect.Type

/**
 * SQLite-backed, single-document persistence for the legacy watch-history list.
 *
 * The old SharedPreferences JSON key is migrated on first read and remains mirrored on writes so
 * downgrades to a build that predates this database do not lose newly recorded history. The
 * database is deliberately scoped to this feature; it does not pretend the app's other preferences
 * and file caches are relational tables.
 */
class WatchHistoryDatabase191(
    context: Context,
    private val legacyPreferences: SharedPreferences,
    private val recordsType: Type = object : TypeToken<List<ChannelRecord>>() {}.type,
    private val gson: Gson = Gson()
) : SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION),
    WatchHistoryPersistence191<ChannelRecord> {

    private val lock = Any()

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_NAME (" +
                "$ID_COLUMN INTEGER NOT NULL PRIMARY KEY CHECK ($ID_COLUMN = 1), " +
                "$JSON_COLUMN TEXT NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Never drop user data here. Future schema changes must add explicit, tested migrations.
        if (oldVersion > newVersion) error("Downgrade migration is not supported")
    }

    override fun load(): MutableList<ChannelRecord> = synchronized(lock) {
        val db = writableDatabase
        db.query(TABLE_NAME, arrayOf(JSON_COLUMN), "$ID_COLUMN = 1", null, null, null, null).use { cursor ->
            if (cursor.moveToFirst()) return@synchronized decode(cursor.getString(0))
        }

        // Populate the database from the exact legacy key only when no database row exists.
        val migrated = decode(legacyPreferences.getString(LEGACY_KEY, "[]") ?: "[]")
        writeDatabaseRow(db, gson.toJson(migrated))
        migrated
    }

    override fun save(records: List<ChannelRecord>) = synchronized(lock) {
        val json = gson.toJson(records)
        writeDatabaseRow(writableDatabase, json)
        // Keep the old contract available for rollback to versions using SharedPreferences only.
        legacyPreferences.edit().putString(LEGACY_KEY, json).apply()
    }

    private fun decode(json: String): MutableList<ChannelRecord> {
        val decoded: MutableList<ChannelRecord>? = gson.fromJson(json, recordsType)
        return decoded ?: ArrayList()
    }

    private fun writeDatabaseRow(db: SQLiteDatabase, json: String) {
        val values = ContentValues().apply {
            put(ID_COLUMN, ROW_ID)
            put(JSON_COLUMN, json)
        }
        db.beginTransaction()
        try {
            db.insertWithOnConflict(TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private companion object {
        const val DATABASE_NAME = "rabietv2_library.db"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME = "watch_history"
        const val ID_COLUMN = "row_id"
        const val JSON_COLUMN = "records_json"
        const val ROW_ID = 1
        const val LEGACY_KEY = "watch_history"
    }
}
