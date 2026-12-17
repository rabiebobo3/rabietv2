# Continuation 81 — Stalker live catalogue terminal ownership

## Production change

`MainStalkerCatalogue.fetchStalkerLive` now owns the complete `get_all_channels` operation with one `StalkerRequestCallbackOwner191` terminal claim. Success claims before decoding, error claims before completion, and synchronous dispatch failure uses the same claim. Duplicate or competing terminal callbacks can no longer decode the same full live response twice or advance the bootstrap completion twice.

## Preserved behavior

- Existing request URL, request tag, timeout and retry configuration.
- Existing response decoding and channel URL resolution.
- Existing source-activation validity checks around decode, kids filtering, database insertion and live-group insertion.
- Existing partial-result handling and `finally` completion behavior for an accepted success callback.
- Exceptions escaping an already accepted callback are propagated rather than reclassified as a second transport failure.

## Validation

`tools/verify_stalker_live_catalogue_terminal191.py` checks the production wiring and key preservation conditions. It is included in `tools/verify_batch_checkpoint191.sh`.

This is a focused source-contract check, not an Android integration test. Official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing/APK and physical-device checks remain outstanding. The overall Stalker extraction and source-to-Playback reengineering are not complete.
