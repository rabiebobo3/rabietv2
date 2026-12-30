# Continuation 70 — One-shot terminal delivery for Xtream and Stalker protocol requests

## Production change

`SourceRequestCoordinator191.RequestLease` now owns an atomic terminal-delivery flag. `deliverIfCurrent` still serializes callback admission against protocol/global invalidation, but it now also admits at most one terminal callback for each captured HTTP request lease. A duplicate success, duplicate error, or success/error race is rejected before it can mutate catalogue/session state or invoke the caller again.

This is wired at the existing common production boundary already used by both `XtreamDataPortAdapter191` and `StalkerHttpTransportAdapter191`; no transport, URL, retry, timeout, header, cache, or parser policy was changed. Normal completion still retires the lease without cancelling a completed transport, and invalidation still runs physical cancellation callbacks outside the coordinator's session lock.

## Regression coverage added

- Sequential duplicate terminal callback is rejected.
- Concurrent callbacks racing on one Stalker lease produce exactly one delivery.
- A success followed by an error cannot replace or supplement the terminal result.
- Existing delivery-versus-invalidation, stale-response, and late-cancellation tests remain in place.

## Validation performed

- `verify_protocol_request_completion191.py`: 16/16 PASS.
- Stalker bootstrap coordinator guard: 8/8 PASS.
- Stalker reconnect coordinator guard: 10/10 PASS.
- Stalker session-attempt owner guard: 12/12 PASS.
- Project organization audit: 588 production files/resources assigned.
- All 102 Domain Kotlin production sources compiled with Kotlin 1.9.0 / JVM 17; all 5 Domain Java production sources compiled with javac 17. Existing Kotlin warnings remain.
- Standalone runtime concurrency harness: 32 concurrent callbacks resulted in exactly one delivery.
- Cumulative static checkpoint was run. It printed all checks as passing except the existing `verify_failover_playback_adapter191.py` script's normal `FAILOVER_PLAYBACK_ADAPTER_191_PASS` success banner; the script's assertions passed. No Gradle/JUnit suite was executed.

## Not claimed

Gradle/JUnit execution, Android app compilation, Robolectric, Lint, R8/release packaging, APK signing, DLNA/Cast receiver integration, and physical-device/Android TV testing remain unrun. Full architectural reengineering remains incomplete.
