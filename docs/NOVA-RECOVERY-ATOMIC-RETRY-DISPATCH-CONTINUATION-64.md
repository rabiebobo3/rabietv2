# Continuation 64 — atomic Nova recovery retry dispatch

## Change

The 3-second delayed Nova reconnect previously called `finishIfCurrent` to clear the busy flag, released the recovery-attempt monitor, and only then checked Playback/Nova/channel identity before starting `novaFetchLink9`. A new selection or stop could invalidate the attempt in that gap. The callback now performs the ownership check and asynchronous link-request dispatch inside the same `RecoveryAttemptOwner191.finishIfCurrent` gate. A stale attempt therefore cannot begin a new link request after invalidation has won the gate.

No retry timing, candidate ordering, reconnect policy, player lifecycle, source headers, or UI behavior was changed. The existing exception path still attempts to release only its own attempt.

## Verification

- Nova recovery ownership guard: 16 checks PASS.
- Playback Recovery Delivery guard: 6/6 PASS.
- Playback Recovery Wiring guard: 14 checks PASS.
- Playback Command Owner guard: 12 checks PASS.
- Playback/Failover ownership guard: 10/10 PASS.
- Cumulative `tools/verify_batch_checkpoint191.sh`: completed successfully, including project inventory, package identity, Playback, Failover, Recovery, Catalogue, Settings, Downloads, Stalker, DLNA, Cast, Search and protocol checks.
- Full Domain Kotlin production compilation using Kotlin 1.9.0/JVM 17: PASS (existing warnings only).

## Not run

Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, R8, Release/APK/signing, Cast/DLNA receiver integration, and physical Android/Android TV tests were not run. This increment does not complete the overall architecture reengineering.
