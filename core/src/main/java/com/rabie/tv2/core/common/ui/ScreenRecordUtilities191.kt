package com.rabie.tv2.core.common.ui

import com.rabie.tv2.domain.model.ChannelKind191
import com.rabie.tv2.domain.model.ChannelRecord

/** Platform-neutral record helpers plus a parser port installed by the application root. */
fun getT(c: ChannelRecord?): String = ChannelKind191.classify(c)

object StalkerResponseLinkAccess191 {
    @Volatile private var parser: ((String) -> String?)? = null

    fun install(parser: (String) -> String?) { this.parser = parser }

    fun extract(response: String): String? =
        checkNotNull(parser) { "Stalker response parser was not installed by the application" }(response)
}

fun extractUrlFromResponse(response: String): String? =
    StalkerResponseLinkAccess191.extract(response)
