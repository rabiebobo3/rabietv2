package com.rabie.tv2.domain.history

import com.rabie.tv2.domain.model.ChannelRecord

/**
 * Domain owner for the recently watched list.
 *
 * Keeps the legacy URL-based identity, snapshot fields, newest-first ordering, 100-item bound,
 * and persist-after-mutation contract. Storage and UI remain supplied by the host application.
 */
class WatchHistory191<T : ChannelRecord>(
    private val create: () -> T,
    private val persist: () -> Unit,
    private val now: () -> Long = System::currentTimeMillis,
    private val limit: Int = DEFAULT_LIMIT
) {
    var items: MutableList<T> = ArrayList()

    init {
        require(limit > 0) { "Watch history limit must be positive" }
    }

    fun record(channel: T?) {
        if (channel == null || channel.u.isNullOrEmpty()) return

        val iterator = items.listIterator(items.size)
        while (iterator.hasPrevious()) {
            val existing = iterator.previous()
            if (!existing.u.isNullOrEmpty() && existing.u == channel.u) iterator.remove()
        }

        val snapshot = create().also { copy ->
            copy.n = channel.n
            copy.u = channel.u
            copy.g = channel.g
            copy.l = channel.l
            copy.id = channel.id
            copy.pid = channel.pid
            copy.isF = channel.isF
            copy.streamType = channel.streamType
            copy.streamId = channel.streamId
            copy.desc = channel.desc
            copy.rating = channel.rating
            copy.year = channel.year
            copy.movieId = channel.movieId
            copy.seasonId = channel.seasonId
            copy.cmd = channel.cmd
            copy.watchedAt = now()
        }
        items.add(0, snapshot)
        if (items.size > limit) items = ArrayList(items.subList(0, limit))
        persist()
    }

    companion object {
        const val DEFAULT_LIMIT = 100
    }
}
