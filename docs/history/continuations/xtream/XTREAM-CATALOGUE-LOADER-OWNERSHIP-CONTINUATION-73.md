# RabieTV2 191 — Xtream catalogue callback ownership (continuation 73)

## Input and scope

- Input: cumulative version 72 `RabieTV2-191-m3u-remote-runner-terminal-ownership-continuation-72.zip`.
- Input SHA-256 verified before work: `2c56fe96d7c8cbd6583127326e40557feeac0f11aa793683ae32fe900be48085`.
- Work continued in the extracted version-72 tree; the version-72 archive was not modified.
- Scope is the production Xtream catalogue loader's request/callback lifecycle. This is not completion of Xtream or the wider architecture.

## Production change

`domain/.../XtreamCatalogueLoader.kt` now gives each loader instance a one-shot start gate and each category/entry transport operation an atomic terminal gate shared by success and error callbacks.

- A second `start()` on the same load instance cannot launch another set of lanes.
- A duplicate success cannot parse categories/entries twice or launch duplicate follow-up requests.
- A success/error race has one winner.
- Synchronous request-dispatch exceptions enter the existing failure path exactly once.
- Exceptions thrown by an already accepted synchronous callback consumer are rethrown rather than being misclassified as a transport-dispatch failure.
- Existing three-lane launch order and `liveFirst` sequencing remain unchanged; source-validity checks remain before parsing, follow-up requests, readiness, and completion.

No endpoint, credentials, header, timeout, cache, parsing, ordering, ready-flag, UI or persistence behavior was intentionally changed.

## Tests and verification

Added five Domain JUnit regressions to `XtreamCatalogueValidityTest`:

- duplicate start;
- duplicate category success;
- concurrent success/error race;
- duplicate entry success;
- synchronous dispatch failure.

Verification actually run:

- `verify_xtream_request_retirement191.py`: 8/8 PASS.
- `verify_xtream_workflow_ports191.py`: 8/8 PASS.
- New Xtream catalogue ownership source/test guard: 11/11 PASS.
- Standalone Kotlin 1.9.0 compile of production loader plus executable JVM harness: PASS (duplicate start, duplicate callbacks, concurrent success/error, synchronous dispatch failure).
- The complete `XtreamCatalogueValidityTest` class (13 test methods, including the five new regressions) was compiled and invoked with a local assertion-compatible JUnit API stub: 13/13 PASS. This is not Gradle/JUnit runner execution.
- `verify_batch_checkpoint191.sh`: completed with exit status 0; existing cumulative Playback, Failover, Catalogue, Settings, Offline, Stalker, DLNA/Cast, Search, protocol and Xtream guards passed. This is source/static verification, not Android runtime validation.
- Gradle/JUnit, Android app compilation, Robolectric, Lint, R8/Release, APK signing, receiver integration and physical-device tests are not claimed. Gradle distribution download remains unavailable in this environment.

## Compatibility

- `applicationId`: `com.rabie.tv2` unchanged.
- `versionCode`: `191` unchanged.
- `versionName`: `10.9-mac148-complete-191` unchanged.
- No manifest, database, settings-key, signing, DLNA/Cast or playback behavior changes.
- No OTA or public release.

## Remaining scope

Xtream transport/catalogue/series-detail integration tests, Stalker completion, Playback lifecycle and failover, Catalogue/Favorites/History/Search, Downloads/Settings, DLNA/Cast lifecycle integration, MainActivity responsibility reduction, and full Android build/signature/device validation remain outstanding.
