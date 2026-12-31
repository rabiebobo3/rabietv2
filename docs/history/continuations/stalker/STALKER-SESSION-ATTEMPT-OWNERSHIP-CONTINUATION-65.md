# RabieTV2 191 — Stalker session attempt ownership (continuation 65)

## Production change

Added `StalkerSessionAttemptOwner191`, a domain-owned monotonic identity for one Stalker bootstrap/reconnect sequence. Each production `performHandshake` starts a new ticket and composes it with the existing active-source lease. The bootstrap coordinator's current-session predicate therefore rejects callbacks and delayed retry dispatches from a replaced handshake, including replacement on the same active server. `SourceRequests191.cancelTagged()` also invalidates this session owner while preserving its existing protocol request invalidation and Volley queue cancellation behavior.

The existing `SourceRequestCoordinator191` remains responsible for physical Volley request cancellation. The new owner adds session-sequence identity; it does not replace transport cancellation or alter handshake URLs, retry order, timeout values, headers, or reconnect policy.

## Regression coverage

Added four JVM tests for delayed retry rejection after replacement, explicit source cancellation, same-server replacement, and callback-delivery serialization against invalidation. Added `verify_stalker_session_attempt_owner191.py` and included it in the cumulative batch checkpoint.

## Verification

- Stalker session attempt owner guard: 12/12.
- Project organization audit: 587 production files/resources assigned.
- Full Domain Kotlin production compilation: PASS (existing warnings only).
- Full Domain Java production compilation: PASS (one standard source/target module-path warning).
- The JUnit test source was added but Gradle/JUnit execution was not performed.
- Android app compilation, Robolectric, Lint, R8/Release, APK/signing, DLNA/Cast receiver integration, and physical-device tests remain unverified.

This is an incremental ownership hardening step. Comprehensive reengineering remains incomplete.
