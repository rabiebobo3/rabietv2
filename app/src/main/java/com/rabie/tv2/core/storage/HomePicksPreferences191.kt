package com.rabie.tv2.core.storage

import android.content.SharedPreferences;
import android.text.TextUtils;
import com.rabie.tv2.features.main.runtime.*

/** Owns the existing dual-format home pin preference contract. */
class HomePicksPreferences191(private val preferences: SharedPreferences) {
    fun contains(mode: String, category: String): Boolean =
        preferences.getStringSet("picks", null)?.contains("$mode|$category") ?: false

    fun toggle(mode: String, category: String): Boolean {
        val current = HashSet(preferences.getStringSet("picks", null) ?: emptySet())
        val key = "$mode|$category"
        val added = if (current.contains(key)) { current.remove(key); false } else { current.add(key); true }
        if (current.isEmpty()) preferences.edit().remove("picks").apply()
        else preferences.edit().putStringSet("picks", current).apply()
        preferences.edit().putString("picks_str", TextUtils.join(",", current)).apply()
        return added
    }
}
