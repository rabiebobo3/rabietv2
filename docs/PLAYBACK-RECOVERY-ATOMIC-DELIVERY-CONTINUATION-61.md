# Playback recovery atomic delivery — continuation 61

## Input

- `RabieTV2-191-protocol-atomic-delivery-continuation-60.zip`
- SHA-256: `6fb8053fc3ad2995bd24a4f802204868640ede66a0ea5e86db27d668477e2d45`

## Production changes

- Changed both delayed callbacks in `MainLiveRecovery.kt` (the delayed live-player-error retry and delayed watchdog reprepare) from a split `isCurrent()` check followed by an unguarded side effect to `PlaybackRecovery191.deliverIfCurrent(...)`. The playback generation and attempt token are now held through the side-effect delivery, so a concurrent Stop/channel switch cannot slip between validation and the retry/reprepare call.
- Included `SourceRuntime191.activeServerId` in the watchdog recovery-window key. A failover to a different source now begins a distinct cooldown/rolling-window history instead of inheriting the prior server's rescue count for the same channel. Added a regression test for the same-channel/different-server transition.
- Retained the existing 1.1s/2s delayed retry timings, 6s watchdog scheduling, channel identity checks, error checks, and current recovery actions.
- Added `verify_playback_recovery_delivery191.py` and wired it into the integrated static verification runner.

## Verification actually executed

- New playback recovery delivery guard: PASS, 6/6.
- Existing Playback recovery wiring guard updated to require atomic delivery: PASS, 14/14.
- Playback command ownership guard: PASS, 12 checks.
- Playback/Failover ownership guard: PASS, 10/10.
- Nova recovery ownership guard: PASS, 12 checks.
- Playback feature-session guard: PASS, 4 checks.
- Playback player owner guard: PASS, 9 checks.
- Playback surface owner guard: PASS, 6 checks.
- Sources/Playback Activity isolation guard: PASS.
- Project organization audit: PASS, 586 production files/resources assigned.
- Package/identity guard: PASS, 7 checks.
- Cumulative batch checkpoint (`verify_batch_checkpoint191.sh`): PASS, including Catalogue, Settings, Downloads, Stalker, DLNA, Cast, search/source ownership and protocol completion guards.
- All 101 Domain Kotlin production sources compiled with Kotlin 1.9.0/JVM 17; all four Domain Java sources compiled with javac/JVM 17.
- Kotlin emitted existing source warnings (mostly legacy nullability/deprecation warnings); no compilation errors.
- Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, APK signing, Cast/DLNA integration and physical-device tests were not run.

## Scope status

This increment hardens recovery callback delivery and per-source recovery identity. It does not claim complete Recovery/Reconnect extraction or completion of the remaining Playback, Failover, protocol, Catalogue, Settings, Downloads, DLNA/Cast, or MainActivity architecture work.
