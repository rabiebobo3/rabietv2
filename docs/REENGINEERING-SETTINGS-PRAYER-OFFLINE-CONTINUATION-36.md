# RabieTV2 191 — Prayer and offline resume Settings consumers (continuation 36)

## Change

Migrated Prayer Manager's `prayer_ui` reads/writes through the typed Settings access boundary while preserving `city`, `lat`, and `lon` as Strings and keeping the three-value city update in one Editor/apply via `writeAll`. Migrated offline player resume reads/writes through the same typed boundary while retaining the separate `offline148` preference namespace and Long `pos_<downloadId>` values. No coordinate, city, resume key or preference namespace was renamed.

Added Robolectric regression test source for the two separate namespaces and exact legacy value types. Settings guard expanded to 30 checks.

## Verification

- Settings boundary guard: 30/30.
- Offline feature boundary guard: 16/16.
- Full Domain Kotlin production compilation: PASS (legacy warnings only).
- Project organization audit: PASS, 582 production files/resources assigned.
- Package/identity guard: PASS.
- Android adapter/Robolectric tests were not run because Gradle 8.5 cannot be downloaded in this environment (`UnknownHostException` for `services.gradle.org`). App compilation, JUnit, Robolectric, Lint, R8, APK/signing and device testing remain unverified.
