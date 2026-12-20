# Failover Atomic Readiness Delivery — Continuation 58

## Baseline

Built cumulatively from `RabieTV2-191-failover-readiness-cancellation-continuation-57.zip` (SHA-256 `c0806b05411de6e9299c7b8390712d45ce1f6a13394a264bc3cfe06b2a82211c`). No earlier source archive was used.

## Production issue addressed

Continuation 57 cancelled the queued Handler callback and checked source/playback validity before readiness processing. A remaining check-then-act window existed: a playback generation could be superseded after `valid()` returned true but before the readiness effects changed `busy`/`silent`, replayed the selected channel, or advanced failover.

## Production changes

- `FailoverReadinessPoller` now accepts an injected atomic `deliverIfCurrent` gate. The default preserves compatibility for existing pure-domain callers.
- Successful-readiness and timeout effects are committed through this gate as one owned delivery operation.
- The Android production adapter gates the effects with the exact `FailoverPlaybackAdapter191.Lease`; the source activation lease is checked inside the playback delivery gate.
- The poller serializes explicit cancellation against the final delivery operation, preventing a concurrent cancel from interleaving with readiness side effects.
- A stale or rejected delivery cannot clear failover `busy`, change `silent`, replay the prior channel, or request another server.
- Existing readiness delay, 1-second polling interval, `size > 3` readiness threshold, 40-wait timeout boundary, replay behavior, and Arabic failover reason remain unchanged.

## Regression coverage

- Added `readinessEffectsAreRejectedWhenAtomicPlaybackDeliveryLosesOwnership`.
- Added executable harness `FailoverAtomicDelivery58Harness.kt`, which starts a failover lease, supersedes it with Stop after the Handler callback has been dequeued, then proves that no stale readiness effects are committed.

## Verification actually performed

- `tools/verify_failover_readiness_cancellation191.py`: PASS 9/9.
- `tools/verify_playback_failover_ownership191.py`: PASS 10/10.
- `tools/verify_package_refactor191.py`: PASS 7/7.
- `tools/audit_project.py`: PASS; 586 production files/resources assigned, no unknown owners.
- Full Domain Kotlin production compilation (`kotlinc`, JVM target 17): PASS; existing unrelated warnings remain.
- Focused `FailoverReadinessPollerTest`: 17/17 methods executed and passed using a local assertion-compatible JUnit API stub and reflection runner. This is not Gradle/JUnit discovery.
- `FailoverAtomicDelivery58Harness`: PASS (`FAILOVER_ATOMIC_DELIVERY_58_PASS`).
- `./gradlew :app:testDebugUnitTest --no-daemon`: BLOCKED before Gradle startup because the environment cannot resolve `services.gradle.org` (`UnknownHostException`).

## Not claimed

Android app compilation, Gradle/JUnit discovery, Robolectric, Lint, R8, Release/APK, signing-certificate comparison, Android/Android TV device tests, and DLNA/Cast integration tests were not run. This continuation is a production hardening increment, not completion of comprehensive reengineering.
