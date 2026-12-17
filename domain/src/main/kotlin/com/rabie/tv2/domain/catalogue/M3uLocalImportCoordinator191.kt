package com.rabie.tv2.domain.catalogue

import java.io.BufferedReader

/** Supplies a caller-owned local playlist reader without exposing Android URI APIs to Domain. */
fun interface M3uLocalReaderProvider191 {
    fun open(): BufferedReader?
}

/** Result of the synchronous local-file import. Failure retains the original exception for UI translation. */
sealed class M3uLocalImportResult191 {
    data class Imported(val recordsInCatalogue: Int) : M3uLocalImportResult191()
    data class Failed(val cause: Exception) : M3uLocalImportResult191()
}

/** Owns local playlist reader acquisition, closure and parser/import transaction ordering. */
class M3uLocalImportCoordinator191(
    private val readers: M3uLocalReaderProvider191,
    private val importer: M3uCatalogueImport191,
    private val catalogueSize: () -> Int
) {
    fun import(): M3uLocalImportResult191 = try {
        val reader = readers.open() ?: throw IllegalStateException("Local playlist stream is unavailable")
        reader.use { importer.readIntoCatalogue(it) }
        M3uLocalImportResult191.Imported(catalogueSize())
    } catch (error: Exception) {
        M3uLocalImportResult191.Failed(error)
    }
}
