# Playback transport cancellation registration — continuation 49

## Scope

This increment continues from the verified continuation-48 source. It addresses a concrete lifetime leak in the playback command cancellation owner: a transport that completed successfully or with an error had no way to unregister its cancellation callback. The callback remained retained until a later playback command, and could later invoke cancellation against an already completed Volley request.

## Production changes

- `PlaybackCommandOwner191` now stores cancellation callbacks under unique registration IDs within their command generation.
- Added `registerCancellationHandle(ticket, cancel)`, returning an idempotent `AutoCloseable` registration.
- Closing a registration removes only that callback; it does not invalidate sibling requests or the generation.
- Generation invalidation, pause, stop, switch and close still detach all remaining callbacks while holding the owner monitor and invoke them after leaving the monitor.
- Kept the existing Boolean `registerCancellation` API for generation-lifetime callers and compatibility.
- Wired the Stalker episode `create_link` Volley request to the handle API. Both success and error callbacks close the handle before stale-ticket admission and before the existing UI/playback behavior. If registration is rejected, the request is cancelled and is not enqueued.
- No player, Media3, mini/full surface, provider URL, headers, retry policy, timeout, or resume-position behavior was changed.

## Regression coverage

Added three Domain test methods:

- `completedTransportCanUnregisterCancellationBeforeNextCommand`
- `activeTransportIsCancelledIfGenerationChangesBeforeCompletion`
- `staleTicketCannotAcquireCancellableTransportRegistration`

The existing command-owner tests remain in place.

## Verification actually performed

- `verify_playback_command_owner191.py`: PASS, 12 checks.
- `verify_playback_feature_session191.py`: PASS, 4 checks.
- `verify_playback_recovery_wiring191.py`: PASS, 13 checks.
- `verify_playback_failover_ownership191.py`: PASS, 10 checks.
- `verify_playback_player_owner191.py`: PASS, 9 checks.
- `verify_package_refactor191.py`: PASS, 7 checks.
- `verify_batch_checkpoint191.sh`: completed successfully; included the updated Playback command owner and Search ownership guards.
- Full Domain production Kotlin compilation with local `kotlinc`: PASS (pre-existing compiler warnings remain).
- Focused Playback command-owner production + test source compilation: PASS against a local API-compatible JUnit annotation/assertion stub.
- Executed all 13 `PlaybackCommandOwner191Test` methods through a local reflection harness using that assertion-compatible stub: PASS. This is not Gradle/JUnit discovery or execution.
- Independent runtime cancellation harness: PASS, 6 assertions.

## Not run / not claimed

- Gradle/JUnit runner, Android app compilation, Robolectric, Lint, Release/R8, APK build, signing-certificate comparison, and physical Android/Android TV tests.
- Full Android compilation of the changed Stalker adapter.

## Remaining Playback scope

This is a narrow ownership improvement, not completion of Playback. Only the Stalker episode link-resolution Volley request currently registers with the Playback command owner; other provider requests continue to use their existing source request owners. Media3 lifecycle and recovery effects still have Android adapters, and full independent Playback/Failover workflows plus device/integration tests remain open.

## Compatibility

The app ID, namespace, package paths, version code/name, persistence keys, player instance ownership, DLNA/Cast behavior, and Mini/Full player behavior were not intentionally changed.
