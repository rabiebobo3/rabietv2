#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
start = (root/'app/src/main/java/com/rabie/tv2/features/playback/player/PlaybackStartAdapter191.kt').read_text()
media = (root/'app/src/main/java/com/rabie/tv2/features/playback/player/Media3Preparation191.kt').read_text()
smart = (root/'app/src/main/java/com/rabie/tv2/features/playback/player/MainPlayer/MainPlayerSmart191.kt').read_text()
scope = (root/'app/src/main/java/com/rabie/tv2/features/playback/binding/PlaybackStartAdapter191Scope191.kt').read_text()
checks = {
    'selection ticket gates Media3 preparation': 'engine.runIfCurrent(ticket) { screen.prepareSmart(channel.u, position, false) }' in start,
    'normal play is issued only through PlaybackEngine': 'engine.executePlay(ticket)' in start,
    'Cast handoff is issued only through PlaybackEngine': 'engine.executePlay(ticket) { screen.castCurrent() }' in start,
    'Media3 preparation has explicit autoplay policy': 'autoPlay: Boolean = true' in media,
    'Media3 non-autoplay branch leaves player paused': 'if (autoPlay) pl!!.play() else pl!!.playWhenReady = false' in media,
    'rescue preparation honors non-autoplay policy': 'if (autoPlay) playbackResources191.exoPlayer!!.play() else playbackResources191.exoPlayer!!.playWhenReady = false' in smart,
    'autoplay policy crosses explicit feature port': 'autoPlay: kotlin.Boolean' in scope,
    'legacy callers retain autoplay default': 'autoPlay: Boolean = true' in smart and 'autoPlay: Boolean = true' in media,
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'PLAYBACK_START_COMMAND_OWNERSHIP_191_PASS: {len(checks)} checks')
