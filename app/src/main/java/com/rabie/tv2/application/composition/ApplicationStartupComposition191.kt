package com.rabie.tv2.application.composition

import com.rabie.tv2.core.common.ui.StalkerResponseLinkAccess191
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.data.repositories.settings.SharedPreferencesSettingsRepository191
import com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder

/** Installs process-wide Data adapters before any Activity, screen, or service can use them. */
object ApplicationStartupComposition191 {
    fun install() {
        SettingsFeatureAccess191.installRepositoryFactory { preferences ->
            SharedPreferencesSettingsRepository191(preferences)
        }
        StalkerResponseLinkAccess191.install(StalkerResponseDecoder::extractUrlFromResponse)
    }
}
