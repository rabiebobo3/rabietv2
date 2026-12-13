package com.rabie.tv2.features.main.runtime

import com.rabie.tv2.features.sources.binding.MainSourceCancellation191Scope191

import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.domain.sources.SourceCancellation191
import com.rabie.tv2.features.dlna.movie.MovieRelay172
import com.rabie.tv2.features.dlna.movie.MovieRelay174
import com.rabie.tv2.features.main.MainActivity

/**
 * Production wiring of the source-switch cancellation coordinator.
 *
 * The ordering and failure policy live in the domain `SourceCancellation191`; this file only binds
 * each step to the owner of the resource it cancels. The coordinator never sees MainActivity.
 * Step order is unchanged from the previous inline implementation.
 */
internal fun MainSourceCancellation191Scope191.createSourceCancellation191() = SourceCancellation191(
    Runnable { invalidateSourceActivation() },
    Runnable { searchSession191.invalidate() },
    Runnable { dlnaControl191.cancelCommand() },
    Runnable { MovieRelay172.cancelCommands(); MovieRelay174.cancelCommands() },
    sourceRequests191.generations,
    Runnable { sourceRequests191.cancelTagged() },
    Runnable { sourceRequests191.playlist.cancelCurrent() },
    java.util.function.Consumer<Exception> { error -> Diag.swallowed(error) }
)

/** Entry point used by source switching, failover, lifecycle and refresh. */
internal fun MainSourceCancellation191Scope191.cancelSourceRequests() { sourceCancellation191.cancel() }
