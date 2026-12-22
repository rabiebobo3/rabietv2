package com.rabie.tv2.features.player.binding

import com.android.volley.RequestQueue
import com.rabie.tv2.domain.sources.RequestGenerations191

/** Player's source-facing request and portal playback operations, adapted by App composition. */
internal interface PlaybackSourceRuntimeAccess191 {
    val requestQueue: RequestQueue
    val requestTag: Any
    val generations: RequestGenerations191

    fun prepareUltimateLive191(
        itemId: String,
        command: String,
        title: String,
        logo: String,
        valid: () -> Boolean,
        local: (String) -> Unit,
        failed: () -> Unit
    )
}
