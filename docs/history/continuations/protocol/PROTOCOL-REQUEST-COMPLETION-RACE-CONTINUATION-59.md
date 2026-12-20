# RabieTV2 191 — protocol request completion race (continuation 59)

## Base

`RabieTV2-191-failover-atomic-delivery-continuation-58.zip`.

## Production defect fixed

`SourceRequestCoordinator191.RequestLease.attachCancellation` previously treated every inactive lease as invalidated. A transport is allowed to invoke its callback synchronously from `get()` before returning its cancellation handle. In that ordering, the callback calls `complete()`, and the adapter then attaches the returned handle. The old implementation immediately invoked cancellation against a request that had already completed normally.

The lease now records normal completion separately from invalidation. A cancellation handle attached after normal completion is discarded without invocation; a handle attached after invalidation is still invoked immediately. Handles attached while active remain owned and are cancelled when the lease is invalidated. The state transition and attachment decision remain synchronized, while cancellation callbacks continue to run outside the lease lock.

## Production impact

This corrects the existing Xtream and Stalker HTTP adapters without changing request URLs, ordering, retries, timeouts, callback delivery, source-generation rules, or queue ownership. It specifically protects synchronous/mock/custom transport implementations and any future transport that completes inline.

## Regression coverage

Added `cancellationAttachedAfterSynchronousCompletionIsNotInvoked` and `lateCancellationRegistrationStillCancelsAfterInvalidation` to `SourceRequestCoordinator191Test`. Added `verify_protocol_request_completion191.py` and wired it into `verify_batch_checkpoint191.sh`.

## Verification

- Full Domain Kotlin production compilation with `kotlinc -jvm-target 17`: PASS (pre-existing compiler warnings remain).
- Java compilation of `RequestGenerations191.java` and `SourceRequestCoordinator191.java` against the compiled Domain classes: PASS.
- Executable JVM harness: PASS; late handle after completion invoked zero cancellations, late handle after invalidation invoked exactly one.
- Focused static verifier: 6/6 PASS.
- Full batch checkpoint and project organization audit: see delivery report.
- Gradle/JUnit, Android app build, Robolectric, Lint, R8, Release/signing and physical-device tests: NOT RUN; Gradle 8.5 distribution cannot be fetched because DNS resolution for `services.gradle.org` fails in this environment.

This is one additional production race fix, not completion of the full reengineering scope.
