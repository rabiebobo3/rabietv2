package com.rabie.tv2.domain.playback

/** Android-free player aspect policy. Persisted values stay the legacy strings `fit`, `zoom`, `fill`. */
enum class AspectMode191(val stored: String, val badge: String) {
    FIT("fit", "16:9"), ZOOM("zoom", "⛶"), FILL("fill", "▤");

    /** Cycle order is fit → zoom → fill → fit. */
    fun next(): AspectMode191 = when (this) { FIT -> ZOOM; ZOOM -> FILL; FILL -> FIT }

    companion object {
        /** Unknown or missing stored values behave as `fit`, exactly like the legacy fall-through. */
        /** Legacy cycle on the raw stored string: only `fit` and `zoom` advance; anything else resets to `fit`. */
        fun cycle(stored: String?): AspectMode191 = when (stored) { "fit" -> ZOOM; "zoom" -> FILL; else -> FIT }

        fun parse(stored: String?): AspectMode191 = when (stored) { "zoom" -> ZOOM; "fill" -> FILL; else -> FIT }
    }
}
