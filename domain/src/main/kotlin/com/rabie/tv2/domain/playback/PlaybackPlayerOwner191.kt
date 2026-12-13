package com.rabie.tv2.domain.playback
import com.rabie.tv2.domain.account.*

/**
 * Single owner of the active and speculative player instances for one screen session.
 *
 * The platform adapter confines calls to the player's required application thread. This owner
 * has no Android or Media3 dependency and does not decide when playback starts or stops; it makes player identity and
 * promotion/discard operations explicit so lifecycle, Nova recovery and the normal player path
 * cannot accidentally maintain separate active/pending references.
 */
class PlaybackPlayerOwner191<P : Any> {
    data class Promotion<T : Any> internal constructor(
        val active: T,
        val previous: T?
    )

    private var activePlayer: P? = null
    private var pendingPlayer: P? = null

    val active: P? get() = activePlayer
    val pending: P? get() = pendingPlayer

    /** Compatibility setter used by the existing Media3 preparation and lifecycle adapters. */
    fun setActive(player: P?) {
        if (player != null && pendingPlayer === player) pendingPlayer = null
        activePlayer = player
    }

    /** Compatibility setter used by the existing Nova preparation and lifecycle adapters. */
    fun setPending(player: P?) {
        // One ExoPlayer instance must never be owned in both slots: lifecycle teardown releases
        // active and pending separately, so duplicate ownership would otherwise double-release.
        pendingPlayer = player?.takeUnless { it === activePlayer }
    }

    /**
     * Atomically (on the player application thread) promotes only the pending player belonging
     * to the current Nova selection. A stale candidate is left untouched for its existing owner
     * to retire, preserving the previous stale-selection behaviour.
     */
    fun promotePending(expectedSelection: Int, currentSelection: Int): Promotion<P>? {
        if (expectedSelection != currentSelection) return null
        val candidate = pendingPlayer ?: return null
        val previous = activePlayer
        pendingPlayer = null
        activePlayer = candidate
        return Promotion(candidate, previous?.takeUnless { it === candidate })
    }

    /** Detaches the pending reference without changing its lifecycle; caller owns disposal. */
    fun takePending(): P? {
        val result = pendingPlayer
        pendingPlayer = null
        return result
    }

    /** Detaches the active reference without changing its lifecycle; caller owns disposal. */
    fun takeActive(): P? {
        val result = activePlayer
        activePlayer = null
        return result
    }

    /** True when neither active nor speculative player is retained by this screen owner. */
    val isEmpty: Boolean get() = activePlayer == null && pendingPlayer == null
}
