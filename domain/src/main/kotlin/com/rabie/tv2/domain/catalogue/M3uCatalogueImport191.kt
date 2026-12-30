package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import java.io.BufferedReader

/**
 * Owns the complete M3U text-to-catalogue import transaction policy.
 * Reader lifetime remains with the caller; parsing and catalogue projection are domain-owned.
 * Parser compatibility is preserved: malformed input may leave already imported records intact.
 */
class M3uCatalogueImport191(
    private val parser: M3uPlaylistParser,
    private val assembler: M3uCatalogueAssembler191,
    private val currentSize: () -> Int
) {
    fun readIntoCatalogue(reader: BufferedReader) {
        assembler.clearForLoad()
        parser.read(reader, currentSize) { record ->
            val channel = ChannelRecord().apply {
                n = record.n
                u = record.u
                g = record.g
                l = record.l
                id = record.id
                pid = record.pid
                isF = record.isF
                streamType = record.streamType
                movieId = record.movieId
                seasonId = record.seasonId
                order = record.order
            }
            assembler.add(channel)
        }
    }
}
