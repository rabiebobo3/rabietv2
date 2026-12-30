# Playback Recovery / Reconnect Ownership — Continuation 54

## Scope

This continuation hardens delayed Nova recovery work against superseded playback commands while retaining the existing Nova retry ordering and timing policy.

## Production changes

- `NovaRecoveryAdapter191Scope191` receives the screen-scoped `PlaybackCommandOwner191` directly from `MainScreenComposition191`.
- The HTTP 429/403 delayed retry captures the current Playback generation, Nova sequence, and selected channel identity. It only resolves/starts a candidate while the command owner is still ACTIVE and all captured identities remain current.
- The 3-second reconnect callback uses the same ownership gate. Pause, Stop, or channel switch invalidates delivery.
- `RecoveryAttemptOwner191` provides monotonic attempt tokens. Only the attempt that currently owns the token may clear `novaRecoverBusy9`; an older callback cannot clear a newer attempt's busy flag.
- The Stalker link-failure renewal coordinator captures the Playback generation. Its delayed port callbacks are gated before delivery, including after Pause, Stop, or channel switch.
- Existing 429/403 retry delays, 3-second reconnect delay, Nova sequence semantics, candidate traversal, and portal renewal order are preserved.

## Tests added

`RecoveryAttemptOwner191Test` verifies stale attempts cannot finish newer attempts and concurrent attempt IDs are unique and monotonic.

## Verification status

- Source-level checks: to be run for this continuation.
- Gradle/JUnit: attempted with `./gradlew :app:testDebugUnitTest --no-daemon`; blocked before build because the wrapper distribution is not cached and this environment cannot resolve `services.gradle.org` (`UnknownHostException`). This is an environment limitation, not a passing build.
- No claim is made for Robolectric, Lint, R8, Release, or device tests until they are actually executed.

### Executed checkpoint results

- `tools/verify_nova_recovery_command_ownership191.py`: PASS (10/10).
- `tools/verify_batch_checkpoint191.sh`: PASS (all included checkpoint scripts completed successfully).
- Standalone `kotlinc` compilation of `RecoveryAttemptOwner191.kt`: PASS.
- Executed JVM smoke test for stale/current attempt ownership: PASS.
- `:app:testDebugUnitTest`: BLOCKED before Gradle configuration because Gradle 8.5 wrapper distribution download failed with `UnknownHostException: services.gradle.org`.


## Follow-up hardening — watchdog generation ownership

- Added a separate `RecoveryAttemptOwner191` lease to the Nova watchdog lifecycle. Each arm captures its own token; stopping the watchdog advances the owner token, so a Runnable already dispatched by an earlier arm cannot continue or schedule another tick after a later re-arm.
- Added a regression test proving a stopped/re-armed watchdog rejects its previously issued token.
- The retry cadence and all watchdog decision thresholds remain unchanged.
