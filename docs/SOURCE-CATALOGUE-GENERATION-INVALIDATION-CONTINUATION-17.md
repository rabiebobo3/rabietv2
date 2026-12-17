# RabieTV2 191 — Source Catalogue Generation Invalidation, continuation 17

## Baseline

- Input: `RabieTV2-191-playback-recovery-generation-wiring-continuation-16.zip`
- SHA-256: `ac31804b3ce410f529a5b453fb8d45a5b819e3737175ee1863328b5cbaa20a24`
- Input ZIP integrity: passed.

## Production change

- Extended `RequestGenerations191.advanceAll()` to advance the catalogue-request generation as well as portal playback and Cast generations.
- Source retirement already invokes `advanceAll()` before cancelling tagged Volley queues and the active M3U playlist. Consequently callbacks and delayed work holding a prior catalogue ticket become stale at the same source-switch boundary, including Stalker catalogue-session work and any consumer checking `isCatalogueRequestCurrent`.
- Kept the source-cancellation step order unchanged. No transport retry policy, timeout, queue, parser, endpoint, cache, or UI behavior was altered.
- Added a regression assertion for catalogue-ticket invalidation on source cancellation and updated generation monotonicity expectations.
- Extended the source-cancellation architecture guard.

## Verification

- Focused Java compilation and executable JVM harness: pending at archive creation if unavailable; see delivery summary for exact result.
- `verify_source_cancellation_boundary191.py`: run for this increment.
- Project audit and ZIP integrity: run for this increment.

## Not verified

- No claim of full Gradle/Android compilation, Robolectric, Lint, Release/R8, APK signing, or physical-device testing. These require the unavailable Gradle distribution / Android build environment.

## Compatibility

- Application ID, namespace, version, signing setup, persistence keys, database, serialization, network protocol, and visible behavior unchanged.
