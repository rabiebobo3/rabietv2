# Unified protocol request lease boundary — continuation 22

## Implemented

- Added `SourceRequestCoordinator191.Protocol` and one `captureRequest(Protocol)` entry point for Xtream and Stalker request leases.
- Kept the old `captureXtreamRequest()` / `captureStalkerRequest()` methods as compatibility delegates; production HTTP adapters now use the common protocol boundary.
- Preserved independent monotonic counters, so parallel requests of the same active protocol remain valid together. `advanceAll()` still revokes both protocols before the existing Volley queue cancellation step.
- Corrected a pre-existing regression test that advanced a separately-created `RequestGenerations191` instance instead of the generation owner inside `SourceRequestCoordinator191`; the corrected test invalidates `owner.generations()`.
- Updated the protocol architecture guards to assert the common boundary and real callback gating.

## Verification performed

- `verify_protocol_request_leases191.py`: PASS (10 checks).
- `verify_protocol_generation_delivery191.py`: PASS.
- `verify_source_request_coordinator191.py`: PASS (8 checks).
- `verify_source_cancellation_boundary191.py`: PASS (10 checks).
- `verify_source_feature_session191.py`: PASS (6 checks).
- `verify_sources_data_ports191.py`: PASS.
- `verify_sources_playback_activity_isolation191.py`: PASS.
- `verify_playback_command_owner191.py`: PASS (11 checks).
- `verify_playback_surface_owner191.py`: PASS (6 checks).
- `verify_settings_feature_boundary191.py`: PASS (26 checks).
- `audit_project.py`: PASS (574 production files/resources assigned; no unknown owners).
- Focused Kotlin compilation of the playlist owner/account dependencies and Java compilation of the generation/coordinator classes: PASS.
- Executable JVM harness: PASS; 128 concurrent Xtream/Stalker leases coexisted and `invalidateAll()` revoked every lease.

## Not verified

Gradle/JUnit execution, Android application compilation, Robolectric, Lint, Release/R8, APK signing identity, and physical-device playback/Cast/DLNA tests were not run. The full protocol workflows are not yet independent end-to-end: legacy screen orchestration and compatibility facades remain. M3U request execution, Xtream authentication/session orchestration, Stalker portal/session/token refresh, and Catalogue/Search/Favorites/History extraction remain further work.
