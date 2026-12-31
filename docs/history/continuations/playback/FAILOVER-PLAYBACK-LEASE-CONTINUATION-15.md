# RabieTV2 191 — Failover Playback Lease continuation 15

## Input baseline

- Input archive: `RabieTV2-191-playback-engine-lifecycle-recovery-continuation-14.zip`
- Input SHA-256: `8a0d33969404256e7124b0be11d739f1631c58e8390c6bbdde6b764237d9e4fb`
- Input archive integrity: `unzip -t` passed before extraction.

## Production change

- Added Domain-only `FailoverPlaybackAdapter191`.
- The adapter issues a playback switch-generation lease before stopping the current player, and performs the stop only while that lease remains current.
- Failover readiness now requires both the existing source-activation readiness lease and the playback-generation lease to remain current. A newer channel selection, later failover, stop, or screen destruction invalidates stale readiness callbacks before they can replay the previous channel.
- Wired the adapter into the existing `MainFailoverExecution191` production flow without replacing the existing target selection, server activation, readiness polling, channel matching, or replay behavior.
- Added Domain JUnit regression tests for stale readiness rejection, competing failovers, and 32 concurrent selections.
- Updated the Playback command-owner guard to assert the new adapter wiring.

## Verification performed

- `verify_failover_playback_adapter191.py`: PASS.
- `verify_playback_command_owner191.py`: PASS, 11 checks.
- `verify_playback_surface_owner191.py`: PASS, 6 checks.
- `verify_sources_playback_activity_isolation191.py`: PASS.
- `verify_settings_feature_boundary191.py`: PASS, 26 checks.
- `audit_project.py`: PASS, 573 production files/resources assigned; no unknown owners.
- Focused `kotlinc` compilation of `PlaybackCommandOwner191` and `FailoverPlaybackAdapter191` plus executable JVM harness: PASS. The harness verified stale lease rejection and 32 concurrent failover selections leaving exactly one current lease.
- ZIP integrity and final archive SHA-256 are recorded in the delivery summary.

## Not verified

- The integrated all-guards runner exceeded the execution time limit; its complete suite is not claimed as passing. The focused guards listed above passed individually.
- Full Domain compilation and JUnit discovery/execution were not completed in this continuation.
- Gradle bootstrap remains blocked in this offline environment by unavailable Gradle distribution/DNS; Android compilation, Robolectric, Lint, Release/R8, APK signing verification, and physical-device Mini/Full, Cast, and DLNA tests remain unverified.
- This increment does not complete the overall Playback recovery extraction, full M3U/Xtream/Stalker separation, remaining Settings domains, or Catalogue/Search/Favorites/History/Downloads extraction.

## Compatibility

- No application identity, version, persistence key, database, serialization format, signing configuration, Cast/DLNA behavior, or user-facing feature was intentionally changed.
- No APK, OTA, or public release was produced.
