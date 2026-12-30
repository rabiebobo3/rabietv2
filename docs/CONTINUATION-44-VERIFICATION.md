# RabieTV2 191 — Continuation 44 verification checkpoint

## Base and scope
- Base archive: `RabieTV2-191-stalker-transport-failure-continuation-43.zip`
- Base SHA-256: `05570d5bbc15871fe2e24d8a755074477db043ed4d3eea8a176cd3d811fee4fb`
- This checkpoint adds verification evidence only. It does not claim a new production refactor or completion of the remaining architecture work.

## Verified
- All 52 `tools/verify_*191.py` scripts completed successfully when run in bounded batches; 52 passed, 0 failed.
- `tools/verify_batch_checkpoint191.sh` passed, including package identity, playback command ownership, failover, recovery, catalogue session, settings, offline/download lifecycle, Stalker, DLNA, Cast and MainActivity isolation checks.
- Project organization audit: 584 production files/resources assigned; no unknown owners.
- Feature dependency graph: 445 files, 503 symbols, 91 edges, 0 ambiguous edges.
- Manual Kotlin/JVM compilation of all 99 `domain/src/main/kotlin` sources with `kotlinc -jvm-target 17` succeeded and produced `domain.jar` outside the source archive. Compiler emitted warnings, no errors.
- ZIP integrity of the base archive passed before extraction.
- Identity checks in package verifier passed: applicationId `com.rabie.tv2`, versionCode `191`, versionName `10.9-mac148-complete-191`.

## Not verified / blocked
- `bash gradlew --offline :domain:test` could not start because Gradle 8.5 distribution was not cached and DNS lookup for `services.gradle.org` failed (`UnknownHostException`).
- No Gradle/JUnit test execution, full Android app compilation, Robolectric, instrumentation, Lint, R8, release APK, signing-certificate comparison, or physical-device acceptance is claimed.
- The all-scripts run was split into bounded batches because one long aggregate invocation exceeded the execution window. The remaining four scripts were run separately and all passed.

## Status
This is a verification checkpoint, not a final architecture delivery. Remaining work still includes deeper behavioral integration and runtime validation for Stalker, Catalogue/Search/Personal Library, Settings/Downloads, Playback/Failover, Cast and DLNA. Existing production source files are preserved unchanged in this checkpoint apart from this report.
