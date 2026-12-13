package com.rabie.tv2.portal
import com.rabie.tv2.domain.account.*
/** Commands remain typed catalogue data until a kind-specific resolver finishes. */
enum class EpisodeRoute { NATIVE_SERIES_INFO, VOD_PLAYER_EPISODE, LEGACY_VOD_EPISODE }

data class PortalItem(val id: String, val kind: PortalMediaKind, val command: String,
                      val movieId: String = "", val seasonId: String = "", val episode: String = "", val episodeRoute: EpisodeRoute? = null)
data class ResolverResult(val url: String, val expiresAt: Long, val headers: Map<String, String>, val lease: SessionLease? = null)

interface PortalMediaResolver {
    fun resolve(context: SessionContext, item: PortalItem,
                success: (ResolverResult) -> Unit, failure: (String) -> Unit)
}

/** Selection/resolution is separate from destination. Once prepared, a result goes through
 * the same handoff for local playback, Cast or DLNA; sinks cannot reinterpret catalogue IDs.
 * No unfinished movie/series branch is silently treated as a public direct media URL. */
class PortalPlaybackRuntime(
    private val sessions: PortalSessionStore,
    private val resolver: PortalMediaResolver,
    private val sinks: Map<PlaybackDestination, PlaybackSink>,
    private val now: () -> Long
) {
    private var selection = 0L
    private var prepared: ResolvedMedia? = null
    @Synchronized private fun next(): Long { prepared = null; return ++selection }
    @Synchronized private fun selected(): Long = selection
    @Synchronized fun clear() { next() }

    fun prepare(item: PortalItem, ready: (ResolvedMedia) -> Unit, failed: (String) -> Unit) {
        val request = next()
        val context = sessions.current() ?: return failed("No active portal session")
        var finished = false
        val callbackLock = Any()
        resolver.resolve(context, item, success@{ result ->
            synchronized(callbackLock) {
                if (finished) return@success
                finished = true
            }
            val resultLease = result.lease ?: context.lease
            if (resultLease.key != context.lease.key || sessions.current()?.lease != resultLease || selected() != request) return@success
            val media = try {
                require(result.expiresAt > now())
                MediaContract.resolved(resultLease, request, item.kind, result.url, result.headers, result.expiresAt)
            } catch (_: Exception) { failed("Invalid resolved media result"); return@success }
            synchronized(this) {
                if (sessions.current()?.lease != resultLease || selection != request) return@success
                prepared = media
            }
            ready(media)
        }, error@{ message ->
            synchronized(callbackLock) {
                if (finished) return@error
                finished = true
            }
            // A resolver may have renewed this same account before its terminal failure.
            // Selection/source ownership still gates errors; only successful media can hand off.
            if (sessions.current()?.lease?.key == context.lease.key && selected() == request) failed(message)
        })
    }

    fun handoff(destination: PlaybackDestination): Boolean {
        val media = synchronized(this) { prepared } ?: return false
        return PlaybackHandoff({ sessions.current()?.lease }, { selected() }, now, sinks).send(destination, media)
    }
}
