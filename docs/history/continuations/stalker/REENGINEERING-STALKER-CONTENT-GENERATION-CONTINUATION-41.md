# RabieTV2 191 — Stalker content pipeline ownership (continuation 41)

## Reference
- Input: `RabieTV2-191-stalker-session-ownership-continuation-40.zip`
- Input SHA-256: `b5114a56ed768899a96d2d949fe229570e301ca55efd2b2e29a1daa5c3c169f4`
- Work performed in a separate extracted directory; the input archive was not modified.
- Compatibility identity retained: `applicationId=com.rabie.tv2`, `versionCode=191`, `versionName=10.9-mac148-complete-191`.

## Production issue addressed
The previous Stalker session replacement invalidated physical Volley request leases, but the multi-stage Stalker content workflow also schedules delayed and chained callbacks. Those callbacks were guarded by source activation only. A replacement portal handshake on the same active server could therefore leave a delayed callback associated with the old content pipeline appearing current.

## Changes
1. Added a dedicated monotonic `stalkerContent` generation to `RequestGenerations191`.
2. Added issue/current/advance operations for a Stalker content pipeline, separate from the HTTP Stalker request lease and Xtream request generation.
3. Source-wide invalidation now also retires the Stalker content pipeline.
4. A new Stalker handshake advances the content generation before starting the replacement handshake.
5. `fetchStalkerContent` captures its own content ticket and its validity predicate now requires both the original source activation and the current Stalker content ticket. All delayed/chained coordinator effects use this predicate.
6. Added regression tests for portal replacement isolation, source-switch invalidation and concurrent generation advancement.

## Verification
- New production-wiring verifier: 7/7 checks pass.
- Focused Java compile of `RequestGenerations191.java`: PASS.
- Executable JVM harness: 5 assertions pass (stale content rejection, Xtream isolation, Stalker request invalidation, concurrent invalidation and source-wide invalidation).
- Existing repository static verifier scripts: 51/51 exit code 0.
- New verifier included: 52/52 static verifiers exit code 0.
- `audit_project.py`: PASS; 583 production files/resources assigned, no unknown source owners.
- ZIP integrity checked after packaging.

## Not run / not claimed
- Full Domain Kotlin compilation was attempted but exceeded the execution time limit.
- Gradle wrapper requires Gradle 8.5 from `services.gradle.org`; this environment cannot resolve that host. Android SDK is not configured.
- Gradle/JUnit test tasks, Android app compile, Robolectric, instrumentation, Lint, R8/release packaging, APK signing-certificate comparison and physical phone/Android TV tests were not run.
- This continuation completes a specific Stalker delayed-content ownership gap; it does not mean the complete architecture or all acceptance testing is finished.

## Remaining completion gates
- Run the full Gradle/JUnit/Robolectric/Lint/R8/release/signing/device matrix in an Android-capable environment.
- Continue end-to-end review of catalogue/search/library and offline-download lifecycle paths, including persistence and cancellation under actual Android execution.
- Continue playback/failover and Cast/DLNA lifecycle integration tests on Android devices.
- Preserve original application identity, signing certificate, storage keys, and runtime behavior throughout.
