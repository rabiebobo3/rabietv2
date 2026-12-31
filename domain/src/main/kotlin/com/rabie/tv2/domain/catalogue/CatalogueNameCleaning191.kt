package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Owns the cross-catalogue identity rule for channel-name normalization.
 * A screen creates one instance for a single cleanup pass and reuses it for
 * database/live/movie collections so shared ChannelRecord instances are
 * transformed once. Collection locking and the Android-backed name mapping
 * provider remain outside this policy.
 */
class CatalogueNameCleaning191 {
    // Use reference identity directly; identityHashCode alone can collide.
    private val visitedRecords = Collections.newSetFromMap(IdentityHashMap<ChannelRecord, Boolean>())

    /** Returns the number of records whose displayed name actually changed. */
    fun clean(
        records: Iterable<ChannelRecord>,
        normalize: (String) -> String
    ): Int {
        var changed = 0
        for (record in records) {
            // Shared instances are normalized once, while distinct records are never
            // collapsed merely because their identity hash or value equality matches.
            if (!visitedRecords.add(record)) continue
            val before = record.n
            val after = normalize(before)
            record.n = after
            if (before != after) changed++
        }
        return changed
    }
}
