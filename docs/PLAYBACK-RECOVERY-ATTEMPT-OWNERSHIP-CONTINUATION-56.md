# Playback recovery attempt ownership — Continuation 56

## Issue addressed

`PlaybackRecovery191.Attempt` previously carried the playback command generation and an attempt number, but validity checked only the command generation. Consequently, two delayed recovery callbacks created during the same playback generation could both remain admissible even after a newer recovery attempt had superseded the earlier one.

## Production change

- Each attempt now receives a monotonically increasing ownership token.
- `begin()` supersedes the previous attempt token within the same playback generation while preserving the existing per-generation bounded-attempt counter.
- `isCurrent()` checks both the shared playback generation and the active recovery token.
- `deliverIfCurrent()` checks both leases at the delivery boundary before running the callback.
- `reset()` revokes all previously issued recovery tokens.
- Lock ordering avoids holding the recovery monitor while acquiring the playback command monitor; delivery follows command-generation admission and then checks the recovery token.
- Existing `MainLiveRecovery` production callers already use `begin`, `isCurrent`, and `deliverIfCurrent`, so live-player-error and watchdog callbacks inherit the stronger ownership rule.

## Compatibility

No retry delay, cooldown, rolling-window duration, rescue threshold, player instance lifecycle, source selection, UI, persistence key, package, application ID, version code, or version name was changed.

## Verification

- Full Domain Kotlin production compilation with Kotlin 1.9.0: PASS (existing warnings in unrelated files).
- Executable JVM harness: PASS for same-generation supersession, reset invalidation, playback-generation invalidation, and stale-delivery rejection.
- Playback recovery wiring guard: PASS 13/13.
- Playback/Failover ownership guard: PASS 10/10.
- JUnit/Gradle and Android integration checks have not yet been run; no result is claimed for them.
