# RabieTV2 191 — Continuation 45: catalogue name-cleaning ownership

## Reference and scope

- Input: `RabieTV2-191-verification-continuation-44.zip`
- Input SHA-256: `8c49420313ad94e648c597689ab9a51bb3c20ff8814da844902eb65cd0470f9d`
- The input archive was not modified. Work was performed in a separate extraction.
- This increment is deliberately limited to one production responsibility; it is not a claim that the full reengineering is complete.

## Production change

Added `domain/.../catalogue/CatalogueNameCleaning191.kt`. It owns the cross-catalogue de-duplication rule for name normalization. A single pass object is shared across the database, live and movie collections, so the same `ChannelRecord` instance is normalized only once even if it is reachable from more than one collection.

Wired `MainSearchScope191.cleanAllNames()` to instantiate this Domain policy and delegate each collection to it. The Android-facing function still owns synchronization around the existing database/live/movie stores and supplies the existing `cleanChName` mapping adapter. The scope and order remain database, live, movie. The existing name-map preference access and UI diagnostic remain unchanged.

Added `CatalogueNameCleaning191Test.kt` covering cross-collection identity de-duplication, independent pass lifetime, and unchanged-name accounting.

## Verification actually run

- Full `verify_batch_checkpoint191.sh`: PASS, including organization audit and all checkpoint guards in that runner.
- `tools/audit_project.py`: PASS, 585 production files/resources assigned; no unknown owners.
- Catalogue feature session guard: PASS (6 checks).
- Catalogue data boundary guard: PASS (zero direct Data references; two Domain repository contracts).
- Main feature sessions guard: PASS (6 checks).
- Sources/Playback Activity isolation guard: PASS.
- Full Domain Kotlin source compilation with local `kotlinc`: PASS. Existing compiler warnings remain in unrelated legacy sources.
- Focused executable JVM harness for the new policy: PASS (5 assertions).
- ZIP integrity test: PASS.
- Identity: applicationId `com.rabie.tv2`, versionCode `191`, versionName `10.9-mac148-complete-191` unchanged.

## Not run / not claimed

The Android Gradle build, app Kotlin/Java compilation, Gradle JUnit suite, Robolectric, Lint, Release/R8, APK generation, signing-certificate comparison, and physical Android/Android TV tests were not run. This environment's prior Gradle bootstrap attempt failed resolving `services.gradle.org`; this increment does not claim those validations.

## Remaining architecture work

Continue reviewing catalogue/search/library and other feature paths for decisions still held in Android adapters; finish any missing production wiring and regression coverage. Then complete remaining Stalker/Xtream, Settings/Downloads, Playback/Failover, Cast/DLNA integration reviews and obtain full Android build/device validation. No release readiness is claimed.
