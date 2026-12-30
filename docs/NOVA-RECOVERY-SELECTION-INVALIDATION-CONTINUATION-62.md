# Nova recovery selection invalidation — continuation 62

## Input

- `RabieTV2-191-playback-recovery-atomic-delivery-continuation-61.zip`
- SHA-256: `598cfe928398004666a727e3434fd5c7a68a4ead1282af3246bbddaa4ca8e9d4`

## Production changes

- Added `RecoveryAttemptOwner191.invalidate()`, which advances the monotonic ownership sequence and retires every outstanding delayed callback without starting a replacement attempt.
- Made `MainNovaSession191.novaSeq9` invalidate the recovery attempt owner whenever Nova selection identity advances. The same setter also clears `novaRecoverBusy9`, so an old 3-second reconnect callback cannot keep the new selection blocked while waiting for its Handler callback to run.
- Preserved the existing attempt token checks, Playback command generation checks, channel identity checks, retry order and 3-second delay. The change only makes selection-change cancellation immediate.
- Added two Domain regression cases for invalidation of an already-dispatched callback and protection of a newer attempt from an old completion.
- Extended the Nova recovery ownership guard to require the new production wiring and tests.

## Verification actually executed

- Nova recovery ownership guard: PASS, 14 checks.
- Playback recovery delivery guard: PASS, 6/6.
- Playback recovery wiring guard: PASS, 14 checks.
- Playback command ownership guard: PASS, 12 checks.
- Playback/Failover ownership guard: PASS, 10/10.
- Playback feature-session guard: PASS, 4 checks.
- Playback player owner guard: PASS, 9 checks.
- Playback surface owner guard: PASS, 6 checks.
- Sources/Playback Activity isolation guard: PASS.
- Project organization audit: PASS, 586 production files/resources assigned.
- Package/identity guard: PASS.
- Cumulative `verify_batch_checkpoint191.sh`: PASS (exit code 0).
- All 101 Domain Kotlin production sources compiled with Kotlin 1.9.0/JVM 17. Existing legacy nullability/deprecation warnings remain; no compilation errors.

## Not run

Gradle/JUnit, Android app compilation, Robolectric, Lint, R8/Release, APK signing, Cast/DLNA integration and physical-device tests were not run. The `MainNovaSession191` Android-facing Kotlin file was not part of the standalone Domain compilation.

## Scope status

This increment closes one specific stale-recovery ownership gap. It does not claim complete Recovery/Reconnect extraction or completion of the broader Playback, Failover, protocol, Catalogue, Settings, Downloads, DLNA/Cast or MainActivity architecture work.
