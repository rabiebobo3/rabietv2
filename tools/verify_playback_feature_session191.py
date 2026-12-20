#!/usr/bin/env python3
"""Checks one per-screen Playback feature owner is wired by the composition root."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def read(p): return (ROOT / p).read_text(encoding='utf-8')
owner = read('app/src/main/java/com/rabie/tv2/features/playback/session/PlaybackFeatureSession191.kt')
composition = read('app/src/main/java/com/rabie/tv2/application/composition/main/MainScreenComposition191.kt')
checks = {
 'feature owner groups the playback session state': all(x in owner for x in ['val session = PlaybackSession191<androidx.media3.exoplayer.ExoPlayer>()', 'val commands: PlaybackCommandOwner191 get() = session.commands', 'val playerOwner: PlaybackPlayerOwner191<androidx.media3.exoplayer.ExoPlayer> get() = session.players', 'val recoveryPolicy: PlaybackRecovery191 get() = recovery.playbackRecovery191', 'val nova = MainNovaSession191(playerOwner)', 'val recovery = MainRecoverySession191(commands)', 'val smart = SmartPlaybackState191()', 'val linkCache = PlaybackLinkCache191<ChannelRecord>()', 'val resources = MainPlaybackResources191(playerOwner)']),
 'composition creates one screen-scoped feature session': 'private val playbackFeatureSession191 get() = featureSessions191.playback' in composition and 'playback = PlaybackFeatureSession191()' in read('app/src/main/java/com/rabie/tv2/application/composition/main/MainFeatureSessions191.kt'),
 'composition exposes compatibility getters from the owner': all(f'get() = playbackFeatureSession191.{x}' in composition for x in ['playerOwner','nova','recovery','smart','linkCache','resources']),
 'no process-wide singleton is introduced': 'object PlaybackFeatureSession191' not in owner,
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()): raise SystemExit(1)
print(f'PLAYBACK_FEATURE_SESSION_191_PASS: {len(checks)} checks')
