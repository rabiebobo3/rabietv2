package com.rabie.tv2.di.composition.main

import com.rabie.tv2.features.sources.binding.StalkerSessionDataPort191
import com.rabie.tv2.data.sources.stalker.StalkerTokenDecoder

/** Token decoding is kept independent from HTTP transport and catalogue mapping. */
internal class StalkerSessionDecoderAdapter191 : StalkerSessionDataPort191 {
    override fun token(response: String): String? = StalkerTokenDecoder.read(response)
}
