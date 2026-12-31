package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.sources.TextRequestTransport;
import com.rabie.tv2.domain.sources.StalkerApiUrl
import com.rabie.tv2.domain.sources.StalkerPlaybackCommand
/** A saved channel is not a saved stream session. Resolve only the selected command,
 * on every play, without prefetching neighbouring channels or reusing resolved links.
 * The adapter owns session readiness, selection validity and the player.
 */
class StalkerLiveLinkRepository(
    private val transport: TextRequestTransport,
    private val encode: (String) -> String,
    private val valid: () -> Boolean
) {
    enum class Failure { EMPTY_COMMAND, EMPTY_LINK, REQUEST_FAILED }

    fun resolve(base: String, command: String, resolved: (String) -> Unit, failed: (Failure) -> Unit) {
        if (!valid()) return
        if (command.isBlank()) { failed(Failure.EMPTY_COMMAND); return }
        val direct = com.rabie.tv2.domain.sources.StalkerPlaybackCommand.direct(command)
        if (direct != null) { if (valid()) resolved(direct); return }
        val url = com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(base) + "?type=itv&action=create_link&cmd=" +
            encode(command) + "&JsHttpRequest=1-xml"
        transport.get(url, response@{ body ->
            if (!valid()) return@response
            val link = StalkerResponseDecoder.extractUrlFromResponse(body).orEmpty().trim()
            if (!valid()) return@response
            if (link.isEmpty()) failed(Failure.EMPTY_LINK) else resolved(link)
        }, { if (valid()) failed(Failure.REQUEST_FAILED) })
    }
}
