package com.rabie.tv2

import android.app.Application
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.core.common.ui.StalkerResponseLinkAccess191
import com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder
import com.rabie.tv2.data.repositories.settings.SharedPreferencesSettingsRepository191

/** Installs Android persistence adapters before any screen or service can access settings. */
class RabieTV2Application : Application() {
    override fun onCreate() {
        super.onCreate()
        SettingsFeatureAccess191.installRepositoryFactory { preferences ->
            SharedPreferencesSettingsRepository191(preferences)
        }
        StalkerResponseLinkAccess191.install(StalkerResponseDecoder::extractUrlFromResponse)
    }
}
