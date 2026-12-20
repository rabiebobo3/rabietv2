package com.rabie.tv2.core.storage

import android.content.SharedPreferences;
import com.rabie.tv2.domain.sources.ServerRepository;
import com.rabie.tv2.domain.storage.ListCodec;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*

/** Android-only preference ownership. No cached repository/preferences alias or eager read.
 * Repository is rebuilt per access with current server preferences, as in the legacy adapter.
 * Screens retain compatibility accessors so unrelated UI/player/cast code need not change.
 */
internal class ScreenPreferences191<S>(
    private val serverRepositoryFactory: (SharedPreferences, ListCodec<S>) -> ServerRepository<S> =
        { _, _ -> error("Server repository factory must be supplied by the application composition root") },
    private val codec: () -> ListCodec<S>
) {
    lateinit var settingsPref: SharedPreferences
    lateinit var serverPref: SharedPreferences
    lateinit var cachePref: SharedPreferences
    val cacheReady: Boolean get() = this::cachePref.isInitialized

    fun serverRepository(): ServerRepository<S> = serverRepositoryFactory(serverPref, codec())
}
