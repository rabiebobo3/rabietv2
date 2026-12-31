package com.rabie.tv2.features.playback.session

import com.rabie.tv2.playback.session.MainNovaSession191
import com.rabie.tv2.playback.session.MainRecoverySession191
import com.rabie.tv2.playback.session.MainPlaybackResources191

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.playback.PlaybackLinkCache191
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.playback.PlaybackPlayerOwner191
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.domain.playback.PlaybackSession191
import com.rabie.tv2.domain.playback.PlaybackRecovery191

/**
 * Owns mutable playback state for one Main-screen instance.
 *
 * The active and Nova-pending Media3 players share one owner. Recovery, smart-playback policy
 * state, link cache and compatibility adapters are scoped to the same feature session, never to
 * a process singleton. Playback coordinators and Android effects are assembled by the composition
 * root around this state owner.
 */
class PlaybackFeatureSession191 {
    val session = PlaybackSession191<androidx.media3.exoplayer.ExoPlayer>()
    val commands: PlaybackCommandOwner191 get() = session.commands
    val playerOwner: PlaybackPlayerOwner191<androidx.media3.exoplayer.ExoPlayer> get() = session.players
    val nova = MainNovaSession191(playerOwner)
    val recovery = MainRecoverySession191(commands)
    val recoveryPolicy: PlaybackRecovery191 get() = recovery.playbackRecovery191
    val smart = SmartPlaybackState191()
    val linkCache = PlaybackLinkCache191<ChannelRecord>()
    val resources = MainPlaybackResources191(playerOwner)
}
