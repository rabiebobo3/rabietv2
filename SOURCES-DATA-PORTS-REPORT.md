# RabieTV2 R34 — Xtream / Stalker Data separation delivery

## Delivery
Source-only refactor ZIP. As requested, no Gradle build, APK build, Lint, R8, or device test was run.

Input archive: `RabieTV2-191-R34-integrated-SOURCE.zip`
Input SHA-256: `34cad449cadd173c11c49f77e6d0e60c6589a42a233e917aaf278b83c8795a4d`
The original archive was not modified.

## Actual changes

### Feature-facing ports
- `app/src/main/java/com/rabie/tv2/features/sources/binding/XtreamDataPort191.kt`
- `app/src/main/java/com/rabie/tv2/features/sources/binding/StalkerDataPort191.kt`

### Composition adapters
- `app/src/main/java/com/rabie/tv2/application/composition/main/XtreamDataPortAdapter191.kt`
- `app/src/main/java/com/rabie/tv2/application/composition/main/StalkerDataPortAdapter191.kt`

### Xtream
`MainXtream.kt` no longer imports or constructs Data implementations directly. The composition adapter now wires `XtreamSource191`, `VolleyCatalogueTransport`, `XtreamCatalogueContent191`, `XtreamCatalogueParser`, and `XtreamEpisodeParser`.

Feature ownership remains for source activation validity, callbacks, UI state, catalogue completion/rendering, kids-mode filtering decisions, season folder ownership, and catalogue insertion.

### Stalker
Stalker feature files no longer import or reference `com.rabie.tv2.data.*` directly. The composition adapter wires Volley transports, token decoding, category/live response decoding, page response traversal and mapping, series-tree processing, season/episode mapping, episode candidate traversal, and response decoders.

Feature ownership remains for source activation leases, page leases, request sequencing, callback completion, catalogue locks/mutation, UI state, and playback decisions. The live-catalogue transport retains its 12,000 ms timeout and 2 retries; episode transport retains its 300,000 ms timeout and episode-specific header policy.

### Composition
`MainScreenSourcesGraph191` injects both ports through the existing per-binding Actions. No Gradle module or top-level feature module was added.

## Dependency result
Static dependency graph comparison:
- Before: `feature:sources -> data: 36` direct references.
- After: `feature:sources -> data: 0` direct references.
- After: `feature:sources -> domain: 343`.
- Data continues to depend on Domain (`data -> domain: 125`).
- The application composition root is the only place in this refactor that binds the feature ports to concrete Data classes. The app still depends on `:data` so the root can construct them.

## Static verification
Passed:
- `tools/audit_project.py` — 533 production files/resources assigned.
- `tools/r5_feature_dependency_graph.py`
- `tools/verify_cast_feature_session191.py`
- `tools/verify_cast_proxy_owner191.py`
- `tools/verify_catalogue_data_boundary191.py`
- `tools/verify_catalogue_feature_session191.py`
- `tools/verify_dlna_feature_session191.py`
- `tools/verify_dlna_service_owner191.py`
- `tools/verify_m3u_data_boundary191.py`
- `tools/verify_playback_feature_ports191.py`
- `tools/verify_playback_feature_session191.py`
- `tools/verify_playback_player_owner191.py`
- `tools/verify_playback_surface_owner191.py`
- `tools/verify_source_feature_session191.py`
- `tools/verify_sources_data_ports191.py` — confirms zero direct Data references under Xtream/Stalker feature source trees and composition wiring.

These are static checks only. They do not prove Kotlin compilation or runtime equivalence. No Gradle build or Kotlin/Android test suite was run, per request.

## Preserved constraints
- `applicationId`: `com.rabie.tv2` (unchanged).
- `versionCode`: `191` (unchanged).
- Existing sessions, request queues/tags, timeout/retry policies, source/page validity, cache state, catalogue collections, and callback ownership remain in their existing feature/composition state.
- No user data, preferences, database schema, signing material, or app installation was modified.
- No APK created or published. No GitHub branch/push created.

## Limitation
The Kotlin changes have static source review and architecture-guard evidence only. They are not compile-verified or device-verified because you explicitly requested no build.
