package com.rabie.tv2.domain.sources

/** A playlist download belongs to both a load attempt and a source activation.
 * A generation alone cannot detect switching from M3U to a different provider. */
class PlaylistLoadIdentity191(
    private val generation: Int,
    private val currentGeneration: () -> Int,
    private val sourceCurrent: () -> Boolean
) {
    fun isCurrent(): Boolean = generation == currentGeneration() && sourceCurrent()
}
