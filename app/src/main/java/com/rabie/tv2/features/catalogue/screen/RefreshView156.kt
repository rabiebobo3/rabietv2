package com.rabie.tv2.features.catalogue.screen
import com.rabie.tv2.features.main.MainActivity

/** Snapshot of the browse position kept across a catalogue refresh (moved out of MainActivity). */
internal data class RefreshView156(val mode: String, val category: String, val pid: String, val parents: List<String>, val firstItem: Int, val focusedGroup: Boolean)
