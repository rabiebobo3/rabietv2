# Continuation 80 — Stalker live-group refresh generation ownership

- Added Domain `StalkerLiveGroupRefreshOwnership191`, a binding-scoped generation lease that retires an earlier credential refresh when a newer refresh begins.
- A stale caller is checked before acquiring a generation, so it cannot retire an active refresh merely by arriving after its source lease has expired.
- Wired the generation lease into production `renewStalkerLive186`: handshake/profile/settings callbacks, delayed retry continuations, token/header mutation, cache invalidation, and terminal completion are accepted only while that refresh remains the current generation and the original source validity predicate remains true.
- Preserved the existing portal transport, request timeout, retry policy, handshake coordinator, token parsing and caller completion contract.
- Added tests for overlapping refreshes, explicit invalidation, and independent source-binding owners; added a 16-check source wiring verifier to the cumulative checkpoint.
- This closes a stale-refresh race not covered by per-request callback de-duplication in continuation 79. It does not complete Stalker catalogue extraction or overall architecture reengineering.
- Official Gradle/JUnit, Android/Robolectric, Lint, R8/Release, signing/APK, receiver integration and physical-device checks remain outstanding unless separately reported.

- Validation: full Domain Kotlin/JVM 17 compilation passed (existing warnings only); the three new ownership test methods passed using a local assertion-compatible JUnit stub runner (not official JUnit); the 16-check focused verifier passed. The full cumulative batch did not finish within the execution time limit on a later run, so it is not claimed as a complete pass. Gradle wrapper could not download Gradle 8.5 because `services.gradle.org` was unreachable (`UnknownHostException`); Android compilation was therefore not run.
