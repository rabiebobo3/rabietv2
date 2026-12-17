package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Test

class StalkerReconnectTopUpOwnership191Test {
    @Test fun staleGenerationDoesNotClearOrLaunchRequests() {
        var valid = false
        var clears = 0
        var movieRequests = 0
        var seriesRequests = 0
        var publications = 0

        StalkerReconnectTopUp.topUpOwned191(
            valid = { valid },
            clear = { clears++ },
            movies = { movieRequests++; it() },
            series = { seriesRequests++; it() },
            publish = { publications++ }
        )

        assertEquals(0, clears)
        assertEquals(0, movieRequests)
        assertEquals(0, seriesRequests)
        assertEquals(0, publications)
    }

    @Test fun lateCallbacksCannotPublishAfterGenerationIsRetired() {
        var valid = true
        var movieDone: (() -> Unit)? = null
        var seriesDone: (() -> Unit)? = null
        var clears = 0
        var publications = 0

        StalkerReconnectTopUp.topUpOwned191(
            valid = { valid },
            clear = { clears++ },
            movies = { movieDone = it },
            series = { seriesDone = it },
            publish = { publications++ }
        )
        assertEquals(1, clears)
        valid = false
        movieDone?.invoke()
        seriesDone?.invoke()
        assertEquals(0, publications)
    }

    @Test fun currentGenerationKeepsBothOriginalParallelTopUpRequests() {
        var movieRequests = 0
        var seriesRequests = 0
        var publications = 0
        StalkerReconnectTopUp.topUpOwned191(
            valid = { true },
            clear = {},
            movies = { movieRequests++; it() },
            series = { seriesRequests++; it() },
            publish = { publications++ }
        )
        assertEquals(1, movieRequests)
        assertEquals(1, seriesRequests)
        assertEquals(2, publications)
    }
}
