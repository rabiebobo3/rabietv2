package com.rabie.tv2.features.cast.live

import java.net.URI;
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.presentation.adapters.*

import com.rabie.tv2.domain.cast.LiveCastUrlPlanner191

/** Live-only URL planning; never changes the original URL or the player's state. */
object LiveCast142 {
    data class Source(val url: String, val mime: String)

    fun sources(url: String): List<Source> =
        LiveCastUrlPlanner191.sources(url).map { Source(it.url, it.mime) }
}
