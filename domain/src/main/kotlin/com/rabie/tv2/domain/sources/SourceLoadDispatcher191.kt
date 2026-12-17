package com.rabie.tv2.domain.sources

/**
 * Protocol execution boundary. Each handler is owned by the data/platform adapter for that
 * protocol; the domain coordinator only decides when a selected command may be dispatched.
 */
class SourceLoadDispatcher191(
    private val playlist: (SourceLoadCommand191.Playlist) -> Unit,
    private val localFile: (SourceLoadCommand191.LocalFile) -> Unit,
    private val xtream: (SourceLoadCommand191.Xtream) -> Unit,
    private val stalker: (SourceLoadCommand191.Stalker) -> Unit
) {
    fun dispatch(command: SourceLoadCommand191) {
        when (command) {
            is SourceLoadCommand191.Playlist -> playlist(command)
            is SourceLoadCommand191.LocalFile -> localFile(command)
            is SourceLoadCommand191.Xtream -> xtream(command)
            is SourceLoadCommand191.Stalker -> stalker(command)
        }
    }
}
