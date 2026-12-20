package com.rabie.tv2.features.home

import android.content.Context
import android.content.SharedPreferences
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.settings.SettingValue191

/** Single owner of the home preference keys; callers never open a SharedPreferences file themselves. */
internal class HomePreferences191(context: Context) {
    private val appContext = context
    private val ui: SharedPreferences = context.getSharedPreferences("home_ui", Context.MODE_PRIVATE)
    private val session: SharedPreferences = context.getSharedPreferences("fb_session", Context.MODE_PRIVATE)

    fun background(): Int = SettingsFeatureAccess191.readInt(ui, "bg", 0)
    /** Selecting a shipped pack keeps the same key the original screen used. */
    fun chooseBackground(index: Int) { SettingsFeatureAccess191.write(ui, "bg", SettingValue191.Whole(index)) }
    fun setCustomBackground() { SettingsFeatureAccess191.write(ui, "bg", SettingValue191.Whole(-1)) }
    fun useDefaultBackground() { SettingsFeatureAccess191.write(ui, "bg", SettingValue191.Whole(0)) }
    fun savedPicks(): Set<String> = SettingsFeatureAccess191.readStringSet(ui, "picks", emptySet())
    fun savePicks(picks: Set<String>) = if (picks.isEmpty()) SettingsFeatureAccess191.remove(ui, "picks")
        else SettingsFeatureAccess191.write(ui, "picks", SettingValue191.TextSet(picks))
    fun clearPicks() = SettingsFeatureAccess191.remove(ui, "picks")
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
