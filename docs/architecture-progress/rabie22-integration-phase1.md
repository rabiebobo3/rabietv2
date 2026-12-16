# Rabie22 integration — phase 1 (partial)

## Input and baseline
- Source: Google Drive `Rabie22.zip`, MD5 `e48b5e643a2a0223edad96893a801d05`; archive integrity checked before extraction.
- Independent working branch based on `work/all-positives-191-v1` commit `951d1d3`; existing progressive per-group Stalker catalogue, encrypted cache, portal renewal, Nova local-intent handling and receiver-media generations retained.
- A file-level comparison found 237 paths only in Rabie22, 51 only in our baseline, and 175 differing paths; these figures include docs, test artifacts, generated files and a private local configuration. A path difference is not automatically a feature or a safe change. No private configuration or keys are committed.

## Integrated from Rabie22
1. Stalker page transport and terminal-delivery guards (continuations 76/77): success/error and dispatch failure compete for one completion, preventing duplicate row processing and finish delivery; consumer exceptions are not retried. Source and page validity gates remain. Both production repository path and `loadPage191` are protected.
2. Stalker group credential refresh (continuations 79/80): a separate generation per refresh plus one-shot terminal ownership per request and refresh; callbacks from prior refresh generations or source leases are rejected. Preserved our `stalkerTransportPort191`, per-group paging, staged previews, cache and merging rather than replacing the whole file with Rabie22's older full-snapshot-only group implementation. Owner-issued lease identity added: different screen owners with identical generation values cannot accept each other's lease.
3. Playback command promotion guard (continuation 50): only a current SWITCH ticket issued by this owner and matching the selected target may be promoted to PLAY; PAUSE, STOP and PLAY tickets cannot resurrect playback. Retains our issuer identity and local-intent lease, both absent from Rabie22's alternative implementation.
4. Imported and adapted Rabie22 tests for those changes. The first all-app test run caught a Rabie22 bug: empty page's `return@parse` bypassed `finish`. Fixed by falling through to the one-shot terminal delivery; corrected one imported test to issue a new request before asserting a network-error completion. Reran complete tests.

## Verification
- Domain: 636 JUnit tests, 0 failures/errors.
- App debug unit tests: 970 tests, 0 failures/errors (single worker; 256 MiB test heap and forkEvery=10). A prior run failed five tests before the fixes; a separate initial compilation attempt also ran out of memory. Neither is represented as a pass.
- Project audit/Android architecture guards and `:app:assembleDebug`: passed.
- Debug package `com.rabie.tv2`, versionCode 191, signer SHA-256 `51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622` matches local earlier R6 reference; built APK SHA-256 `572c69b6362076b2866324e356af78dc4e5cf9a0e73a558f7fb795aa525b7e0e`. Installed APK was not inspected directly.

## Explicitly not finished
This is NOT the complete integration of all useful Rabie22 changes. Remaining candidates require detailed comparison and safe adaptation, including session-attempt invalidation, catalogue categories and snapshot terminal guards, M3U/Xtream coordinator and request-cancellation ownership, Nova/recovery and failover attempt ownership, and other architectural/test improvements. They must be assessed against later live paging, cache, portal and local-intent code, not copied wholesale. No APK has been presented as a final integrated release. No Android device/provider, Stalker server, playback, Cast, DLNA, Android Keystore, R8/Release or installed update test was performed; callback validity checks in the refresh adapter do not prove atomicity across arbitrary threads.
