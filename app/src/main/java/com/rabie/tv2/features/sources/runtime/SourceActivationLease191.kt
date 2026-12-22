package com.rabie.tv2.features.sources.runtime

import com.rabie.tv2.features.sources.binding.MainSourceComposition191Scope191

/** Captures the active source generation and host lifecycle for asynchronous feature work. */
internal fun MainSourceComposition191Scope191.sourceActivationLease(expectedServerId: String): () -> Boolean {
    val current = sourceRuntime191.activationScope.lease()
    return { current() && !isFinishing && !isDestroyed && sourceRuntime191.activeServerId == expectedServerId }
}
