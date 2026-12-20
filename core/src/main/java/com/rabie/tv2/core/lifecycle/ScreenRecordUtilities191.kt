package com.rabie.tv2.core.lifecycle
import com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder
import com.rabie.tv2.domain.model.ChannelKind191
import com.rabie.tv2.domain.model.ChannelRecord

internal fun getT(c: com.rabie.tv2.domain.model.ChannelRecord?): String = com.rabie.tv2.domain.model.ChannelKind191.classify(c)

internal fun extractUrlFromResponse(response: String): String? =
    com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder.extractUrlFromResponse(response)
