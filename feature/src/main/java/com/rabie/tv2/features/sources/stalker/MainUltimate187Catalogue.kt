package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191

import com.rabie.tv2.portal.*

internal fun MainUltimate187CatalogueScope191.ultimate187Key(): SessionKey = SessionKey(
    sourceRuntime191.activeServerId + "|" + com.rabie.tv2.core.settings.SettingsFeatureAccess191.readLong(screenPreferences191.settingsPref, "stalker_page_epoch_" + sourceRuntime191.activeServerId, 0L), stalkerApi9(), stalkerSessionState.mac)


internal fun MainUltimate187CatalogueScope191.ultimate187Headers(url: String): Map<String, String>? = sourceRequests191.ultimate187Host?.headersFor(url)

