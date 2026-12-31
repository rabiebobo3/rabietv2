package com.rabie.tv2.core.network

/** Normalized timeout values shared by network adapters without taking ownership of transport. */
data class NetworkTimeouts191(val connectMillis: Int, val readMillis: Int) {
    init {
        require(connectMillis > 0) { "connect timeout must be positive" }
        require(readMillis > 0) { "read timeout must be positive" }
    }

    companion object {
        /** Preserve caller-selected limits while preventing platform APIs from receiving zero/negative values. */
        fun normalize(connectMillis: Int, readMillis: Int): NetworkTimeouts191 =
            NetworkTimeouts191(connectMillis.coerceAtLeast(1), readMillis.coerceAtLeast(1))
    }
}
