package com.rabie.tv2.domain.sources

/** Only the current selection may own a pending link request. Late completion is harmless. */
class LiveLinkFlight {
    private var owner: Int? = null
    fun begin(selection: Int) { owner = selection }
    fun finish(selection: Int) { if (owner == selection) owner = null }
    fun pending(selection: Int): Boolean = owner == selection
}
