# Playback command promotion guard — continuation 50

## Base

- Input archive: `RabieTV2-191-playback-cancellation-lifetime-continuation-49.zip`
- Input SHA-256: `e093548a8e7ec5426162e474065501fe1c18388aa13088a7044f0fae60389369`
- Worktree extracted into a separate directory; input archive was not modified.

## Production issue fixed

`PlaybackCommandOwner191.beginPlayIfCurrent` previously checked only that a ticket belonged to the current generation. A still-current PAUSE or STOP ticket could therefore be passed to this promotion API and converted into PLAY, allowing a delayed callback to resurrect playback after an explicit pause/stop.

The method now accepts only a current `SWITCH` ticket whose target still matches the selected target. It rejects PAUSE, STOP, stale selections, and mismatched targets without changing generation or state. The normal switch-to-play path remains unchanged.

## Tests added

- `pauseTicketCannotBePromotedIntoPlayback`
- `stopTicketCannotBePromotedIntoPlayback`
- `selectedTargetTicketCanBePromotedExactlyOnce`

Standalone Kotlin harness: `PASS: 4 playback command promotion assertions`.

## Verification actually run

- Kotlin compilation of `PlaybackCommandOwner191.kt`: PASS.
- Standalone behavior harness: PASS (4 assertions).
- `verify_playback_command_owner191.py`: PASS (12 checks).
- `verify_playback_feature_session191.py`: PASS (4 checks).
- `verify_playback_recovery_wiring191.py`: PASS (13 checks).
- `verify_playback_failover_ownership191.py`: PASS (10 checks).
- `verify_playback_player_owner191.py`: PASS (9 checks).
- `verify_failover_playback_adapter191.py`: PASS (production lease gates failover stop/readiness; concurrency regressions present).
- `verify_batch_checkpoint191.sh`: PASS (organization/package identity, playback/recovery/failover, catalogue/settings/downloads, DLNA/Cast, and Search ownership checks).
- Gradle `:domain:test` was attempted but could not start because the environment could not resolve `services.gradle.org` to download Gradle 8.5. No Gradle/JUnit result is claimed.

## Not claimed

No full Android/Gradle build, APK, Robolectric, Lint, R8, signing-certificate comparison, or device test was run.
