package com.rabie.tv2.features.home

import android.content.Context
import android.content.SharedPreferences
import com.rabie.tv2.features.main.runtime.*

/** Single owner of the home preference keys; callers never open a SharedPreferences file themselves. */
internal class HomePreferences191(context: Context) {
    private val appContext = context
    private val ui: SharedPreferences = context.getSharedPreferences("home_ui", Context.MODE_PRIVATE)
    private val session: SharedPreferences = context.getSharedPreferences("fb_session", Context.MODE_PRIVATE)

    fun background(): Int = ui.getInt("bg", 0)
    /** Selecting a shipped pack keeps the same key the original screen used. */
    fun chooseBackground(index: Int) { ui.edit().putInt("bg", index).apply() }
    fun setCustomBackground() { ui.edit().putInt("bg", -1).apply() }
    fun useDefaultBackground() { ui.edit().putInt("bg", 0).apply() }
    fun savedPicks(): Set<String> = ui.getStringSet("picks", java.util.HashSet<String>()) ?: java.util.HashSet<String>()
    fun savePicks(picks: Set<String>) = if (picks.isEmpty()) ui.edit().remove("picks").apply() else ui.edit().putStringSet("picks", picks).apply()
    fun clearPicks() = ui.edit().remove("picks").apply()
    fun summaryFile(): java.io.File = java.io.File(appContext.filesDir, "home_summary.json")
    fun customBackgroundFile(): java.io.File = java.io.File(appContext.filesDir, "home_bg_custom.jpg")
    fun signedInUser(): String = session.getString("username", "") ?: ""
}

/** Account snapshot fields the home screen may present; no database object is exposed. */
internal class AccountSnapshot191(expiry: String, serverId: String, blocked: String, name: String?) {
    val expiry: String = expiry
    val serverId: String = serverId
    val blocked: String = blocked
    val serverName: String? = name
}
