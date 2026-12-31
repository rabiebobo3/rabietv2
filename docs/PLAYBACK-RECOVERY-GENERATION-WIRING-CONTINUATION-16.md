# RabieTV2 191 — Playback Recovery generation wiring, continuation 16

## Input baseline

- Input archive: `RabieTV2-191-failover-playback-lease-continuation-15.zip`
- Input SHA-256: `9a030cd83861bfd5793fc4f205e7a48e63ac734474a36e6abbb41d53f880ed77`
- `unzip -t` passed before extraction.

## Production changes

- `MainRecoverySession191` now receives the same `PlaybackCommandOwner191` used by the screen's `PlaybackSession191`; its `PlaybackRecovery191` therefore tracks the real playback generation rather than a parallel policy-only owner.
- `PlaybackFeatureSession191.recoveryPolicy` delegates to that shared recovery session policy.
- The real `MainLiveRecovery.handleLiveError136` and `recoverLive135` flows now issue generation-scoped recovery attempts. Delayed retry/reprepare and backup actions are rejected when a newer playback command has invalidated the attempt.
- Added `PlaybackCommandOwner191.deliverIfGeneration` and `PlaybackRecovery191.deliverIfCurrent` so effect admission is checked atomically against the command generation under the owner monitor.
- Preserved the existing 7-second watchdog cooldown, 120-second rolling window, three-event backup threshold, 1.1-second duplicate-error check, 2-second original-source retry delay, and existing `LiveFailureBudget136` behavior. The recovery policy uses `Int.MAX_VALUE` as its bookkeeping ceiling so it does not introduce a new retry cap or alter the legacy retry policy.
- Added Domain JUnit regression source for generation invalidation, atomic stale delivery, and concurrent attempt numbering; updated the playback feature-session guard and added a dedicated production-wiring guard.

## Verification performed

- `verify_playback_recovery_wiring191.py`: PASS, 11 checks.
- `verify_playback_feature_session191.py`: PASS, 4 checks.
- `verify_playback_command_owner191.py`: PASS, 11 checks.
- `verify_failover_playback_adapter191.py`: PASS.
- `verify_playback_surface_owner191.py`: PASS, 6 checks.
- `verify_sources_playback_activity_isolation191.py`: PASS.
- `audit_project.py`: PASS, 573 production files/resources assigned; no unknown owners.
- Focused Kotlin/JVM compilation and executable harness for the actual command owner, player owner, playback session/recovery implementation: PASS for bounded attempts, generation invalidation/reset, atomic stale delivery, and 32 concurrent unique attempt numbers.

## Not verified

- The new JUnit test methods were added but the JUnit/Gradle suite was not executed.
- Gradle 8.5 remains unavailable because the environment cannot resolve `services.gradle.org`; full Domain/Android compilation, Robolectric, Lint, Release/R8, APK/signing checks, and physical-device playback tests remain unverified.
- Atomic delivery executes the supplied action inside the command owner's generation gate; callers must keep such actions on the existing player/UI execution path and avoid blocking work.

## Compatibility

- No application ID, namespace, version, persistence key, database, serialization, signing, Cast/DLNA, or UI contract was intentionally changed.
- No APK, OTA, or public release was produced.
- Playback recovery is now generation-aware in the live error/watchdog production paths, but this does not complete all Playback recovery extraction or the broader reengineering plan.
