package com.rabie.tv2.core.storage

import android.text.TextUtils;

import android.content.SharedPreferences
import com.rabie.tv2.domain.favorites.HomePicksPolicy191
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.core.settings.SettingsFeatureAccess191

/** Owns the existing dual-format home pin preference contract. */
class HomePicksPreferences191(private val preferences: SharedPreferences) {
    fun contains(mode: String, category: String): Boolean =
        HomePicksPolicy191.contains(
            SettingsFeatureAccess191.readStringSet(preferences, "picks", emptySet()),
            mode,
            category
        )

    fun toggle(mode: String, category: String): Boolean {
        val result = HomePicksPolicy191.toggle(
            SettingsFeatureAccess191.readStringSet(preferences, "picks", emptySet()),
            mode,
            category
        )
        if (result.updated.isEmpty()) SettingsFeatureAccess191.remove(preferences, "picks")
        else SettingsFeatureAccess191.write(preferences, "picks", SettingValue191.TextSet(result.updated))
        SettingsFeatureAccess191.write(preferences, "picks_str", SettingValue191.Text(result.joinedCsv))
        return result.added
    }
}
