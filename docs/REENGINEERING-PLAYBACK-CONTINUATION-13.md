# RabieTV2 191 — Playback request ownership and failover invalidation (continuation 13)

## Baseline and scope

- Baseline: `RabieTV2-191-playback-command-ownership-continuation-12.zip`.
- Continuation 12 was extracted and inspected before editing.
- This increment is a bounded production integration, not completion of Playback, Failover, or Settings.

## Production changes

1. `MainStalkerScope191` now receives the screen-scoped `PlaybackCommandOwner191` through the composition root.
2. Stalker series-episode link resolution (`create_link`) starts a playback switch ticket before issuing the Volley request.
3. The request registers `req.cancel()` with the playback owner. A newer switch, pause, stop, or screen destruction invokes that cancellation callback through the owner.
4. The success and error callbacks both validate the playback ticket as well as the existing source activation and portal-playback generation. A stale result cannot start the episode or invoke fallback playback.
5. Failover's player-stop stage advances the playback ticket for the current channel before stopping the old player, invalidating outstanding work from the previous playback attempt.
6. Added architecture-guard assertions for the production Stalker wiring and Failover invalidation path.

## Protocol distinction retained deliberately

- M3U channels and ordinary Xtream VOD/live entries already carry direct stream URLs; playback does not issue a protocol link-resolution request for those entries in the inspected call paths. M3U playlist downloads and Xtream catalogue/API fetches populate the catalogue, not the active player. They remain under the existing source-request generation/cancellation owner and must not be cancelled merely because the viewer changes channels.
- Stalker episode `create_link` is a real asynchronous playback-link request and is now cancelled by the Playback command owner.
- Stalker direct live commands and direct M3U/Xtream URLs continue through the existing playback start pipeline.

## Verification run

- Full Domain production Kotlin source compilation with `kotlinc -jvm-target 17`: PASS (warnings only).
- Standalone executable `PlaybackCommandOwner191` harness: PASS for request cancellation, stale callback rejection, pause/resume state, 64 concurrent switches, and close.
- `verify_playback_command_owner191.py`: PASS, 11 checks.
- Playback feature ports/session/player/surface guards: PASS.
- Source cancellation, source feature session, Sources/Data ports, and Sources/Playback isolation guards: PASS.
- Settings feature boundary guard: PASS, 26 checks.
- Failover channel matcher and failover probe boundary guards: PASS.
- `audit_project.py`: PASS, 571 production files/resources assigned; no unknown source owners.

## Not run / not claimed

- The integrated R5 runner was started, but its dependency-graph stage exceeded the execution time limit. It is not counted as a pass.
- Gradle, Android app compilation, JUnit discovery, Robolectric, Lint, Release/R8, APK/signature verification, and physical Android/Android TV/Cast/DLNA tests were not run.
- Android integration of the new Stalker constructor wiring has static source checks only; no Android compilation is claimed.

## Still outstanding

- Extract the complete player command executor and lifecycle/recovery state machine from Android-facing adapters and Main composition into independent Domain contracts, then migrate every production consumer.
- Route all actual asynchronous playback resolvers through the playback request owner. The inspected M3U and Xtream paths do not perform playback URL resolution; their catalogue requests remain source-owned. Audit any additional provider-specific resolver paths before claiming protocol-wide coverage.
- Move Failover target selection, activation, readiness, retry, and recovery orchestration fully behind Playback/Source ports. This increment only invalidates the previous playback generation at failover stop.
- Prove Mini Player / Full Player continuity with Android tests that assert the same ExoPlayer identity and playback position across surface changes.
- Add end-to-end Android/JVM adapter tests for real Volley cancellation and late delivery.
- Complete Settings consumer migration. Still outstanding include operational cache metadata/policy, home picks/layout, guide/navigation/diagnostics, and other feature-owned preferences identified in `REENGINEERING-SETTINGS-CONTINUATION-07.md`. Do not bulk-migrate account credentials or server serialization.

## Compatibility

No package, namespace, applicationId, versionCode, versionName, Manifest, signing configuration, preference namespace, or persisted key was intentionally changed. Existing `app_settings`, `pos_*`, server and Stalker state formats remain unchanged.
