package com.rabie.tv2.core.ui
import com.rabie.tv2.data.sources.StalkerResponseDecoder
import com.rabie.tv2.domain.model.ChannelKind191
import com.rabie.tv2.domain.model.ChannelRecord

internal fun getT(c: com.rabie.tv2.domain.model.ChannelRecord?): String = com.rabie.tv2.domain.model.ChannelKind191.classify(c)

internal fun extractUrlFromResponse(response: String): String? =
    com.rabie.tv2.data.sources.StalkerResponseDecoder.extractUrlFromResponse(response)
