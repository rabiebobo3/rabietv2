package com.rabie.tv2.domain.catalogue

import org.junit.Assert.*
import org.junit.Test

class XtreamSeriesInfoCoordinator191Test {
    private class Port : XtreamSeriesInfoPort191 {
        var current = true
        val events = mutableListOf<String>()
        var success: ((String?) -> Unit)? = null
        var failure: ((String?) -> Unit)? = null
        override fun showLoading() { events += "loading" }
        override fun request(seriesId: String, success: (String?) -> Unit, error: (String?) -> Unit) {
            events += "request:$seriesId"; this.success = success; failure = error
        }
        override fun isCurrent() = current
        override fun importEpisodes(response: String?) { events += "import:$response" }
        override fun completed() { events += "completed" }
        override fun failed(error: String?) { events += "failed:$error" }
    }

    @Test fun ownsRequestImportAndCompletionOrder() {
        val port = Port()
        XtreamSeriesInfoCoordinator191(port).load("42")
        assertEquals(listOf("loading", "request:42"), port.events)
        port.success!!.invoke("payload")
        assertEquals(listOf("loading", "request:42", "import:payload", "completed"), port.events)
    }

    @Test fun duplicateSuccessAndErrorCallbacksHaveOneTerminalWinner() {
        val port = Port()
        XtreamSeriesInfoCoordinator191(port).load("42")
        port.success!!.invoke("payload")
        port.success!!.invoke("duplicate")
        port.failure!!.invoke("late-error")
        assertEquals(listOf("loading", "request:42", "import:payload", "completed"), port.events)
    }

    @Test fun newerSeriesLoadInvalidatesOlderCoordinatorRequest() {
        val old = Port()
        val newer = Port()
        XtreamSeriesInfoCoordinator191(old).load("old-series")
        XtreamSeriesInfoCoordinator191(newer).load("new-series")

        old.success!!.invoke("old-payload")
        old.failure!!.invoke("old-error")
        newer.success!!.invoke("new-payload")

        assertEquals(listOf("loading", "request:old-series"), old.events)
        assertEquals(listOf("loading", "request:new-series", "import:new-payload", "completed"), newer.events)
    }

    @Test fun staleResponsesCannotImportOrCompleteOrFail() {
        val port = Port()
        XtreamSeriesInfoCoordinator191(port).load("42")
        port.current = false
        port.success!!.invoke("old")
        port.failure!!.invoke("old-error")
        assertEquals(listOf("loading", "request:42"), port.events)
    }

    @Test fun emptyOrAlreadyStaleRequestsDoNotStart() {
        val empty = Port()
        XtreamSeriesInfoCoordinator191(empty).load("")
        assertTrue(empty.events.isEmpty())
        val stale = Port().apply { current = false }
        XtreamSeriesInfoCoordinator191(stale).load("42")
        assertTrue(stale.events.isEmpty())
    }


    @Test fun importFailureIsReportedInsteadOfCompletingSuccessfully() {
        val events = mutableListOf<String>()
        val port = object : XtreamSeriesInfoPort191 {
            override fun showLoading() { events += "loading" }
            override fun request(seriesId: String, success: (String?) -> Unit, error: (String?) -> Unit) {
                events += "request:$seriesId"
                success("payload")
            }
            override fun isCurrent() = true
            override fun importEpisodes(response: String?) { events += "import"; throw IllegalStateException("bad response") }
            override fun completed() { events += "completed" }
            override fun failed(error: String?) { events += "failed:$error" }
        }
        XtreamSeriesInfoCoordinator191(port).load("42")
        assertEquals(listOf("loading", "request:42", "import", "failed:bad response"), events)
    }

    @Test fun synchronousDispatchFailureUsesOneFailureOutcome() {
        val events = mutableListOf<String>()
        val port = object : XtreamSeriesInfoPort191 {
            override fun showLoading() { events += "loading" }
            override fun request(seriesId: String, success: (String?) -> Unit, error: (String?) -> Unit) {
                events += "request:$seriesId"
                throw IllegalStateException("dispatch")
            }
            override fun isCurrent() = true
            override fun importEpisodes(response: String?) { events += "import" }
            override fun completed() { events += "completed" }
            override fun failed(error: String?) { events += "failed:$error" }
        }
        XtreamSeriesInfoCoordinator191(port).load("42")
        assertEquals(listOf("loading", "request:42", "failed:dispatch"), events)
    }
    @Test fun postedWorkCanCheckSelectionAgain() {
        val first = Port()
        val old = XtreamSeriesInfoCoordinator191(first)
        assertFalse(old.isCurrent())
        old.load("old")
        assertTrue(old.isCurrent())
        XtreamSeriesInfoCoordinator191(Port()).load("new")
        assertFalse(old.isCurrent())
    }

}
