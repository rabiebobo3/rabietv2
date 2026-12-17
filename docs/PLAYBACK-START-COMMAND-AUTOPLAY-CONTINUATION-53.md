# Playback start command ownership — continuation 53

## Problem found
The production start coordinator issued its final `play` through `PlaybackEngine191`, but the Android preparation path (`prepareSmart` → `Media3Preparation191.prepare`) also called `ExoPlayer.play()` internally. That meant the player could begin before the selected playback command ticket reached the command owner's PLAY promotion gate. The rescue preparation branch had the same implicit autoplay behavior.

## Changes
- Added an explicit `autoPlay` argument to `Media3Preparation191.prepare`, defaulting to `true` so existing recovery/Nova and compatibility call sites retain their existing behavior.
- Added the same optional policy to `MainPlayerScope191.prepareSmart` / `prepareSmartCore` Android extension path; rescue MediaSource preparation now obeys it too.
- Extended the PlaybackStart adapter port with the explicit autoplay policy.
- The normal production start path now admits preparation only through `PlaybackEngine191.runIfCurrent(selectionTicket)` and requests `autoPlay=false`.
- The subsequent local PLAY or Cast handoff remains routed through `PlaybackEngine191.executePlay`, which promotes only the current SWITCH ticket.

## Preserved behavior
- Legacy callers that do not pass `autoPlay` retain `true` and therefore preserve their previous auto-start behavior.
- Resume position, HLS MediaSource selection, headers, timeout values, and source-specific preparation order are unchanged.
- Cast starts after preparation and surface binding, without starting the local player.

## Verification
- `tools/verify_playback_start_command_ownership191.py`: 8 source-contract checks PASS.
- Existing architecture checkpoint scripts are recorded in the continuation delivery report.
- Full Android compilation/Gradle tests are not claimed; the wrapper distribution is not available offline in this environment.
