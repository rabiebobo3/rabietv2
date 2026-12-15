package com.rabie.tv2.core.storage

import android.content.SharedPreferences;
import android.text.TextUtils;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.settings.SettingValue191

/** Owns the existing dual-format home pin preference contract. */
class HomePicksPreferences191(private val preferences: SharedPreferences) {
    fun contains(mode: String, category: String): Boolean =
        SettingsFeatureAccess191.readStringSet(preferences, "picks", emptySet()).contains("$mode|$category")

    fun toggle(mode: String, category: String): Boolean {
        val current = HashSet(SettingsFeatureAccess191.readStringSet(preferences, "picks", emptySet()))
        val key = "$mode|$category"
        val added = if (current.contains(key)) { current.remove(key); false } else { current.add(key); true }
        if (current.isEmpty()) SettingsFeatureAccess191.remove(preferences, "picks")
        else SettingsFeatureAccess191.write(preferences, "picks", SettingValue191.TextSet(current))
        SettingsFeatureAccess191.write(preferences, "picks_str", SettingValue191.Text(TextUtils.join(",", current)))
        return added
    }
}
