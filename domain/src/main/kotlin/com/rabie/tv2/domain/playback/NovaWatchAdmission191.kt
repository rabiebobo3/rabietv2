package com.rabie.tv2.domain.playback

/** Only local watchdogs are gated here; receiver playback and link resolution are separate. */
object NovaWatchAdmission191 {
    fun mayInspect(foreground: Boolean, hasPlayer: Boolean, playWhenReady: Boolean): Boolean =
        foreground && hasPlayer && playWhenReady
}
