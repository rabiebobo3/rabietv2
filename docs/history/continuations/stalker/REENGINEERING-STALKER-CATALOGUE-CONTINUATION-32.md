# RabieTV2 191 — Stalker catalogue request policy (continuation 32)

## Reference and compatibility

This increment starts from `RabieTV2-191-stalker-series-candidates-continuation-31.zip` (SHA-256 `38d4dd741585230846cef4e9157e1ceadfabfc2694efe9a335e452272820fabe`). Package/application ID, version code/name, preference namespaces, signing configuration, Cast, DLNA and playback contracts were not intentionally changed.

## Production changes

`StalkerRequestCandidates` now owns the legacy URL construction for:

- live genre discovery (`type=itv`, `action=get_genres`);
- VOD and series category discovery (`action=get_categories`);
- VOD and series ordered category pages (`action=get_ordered_list`, `genre`, `p`).

`MainStalkerCatalogue.kt` delegates all five production paths to this Domain policy. The existing response decoders, data mapping, kids-mode admission, database/group mutation, request transport, page lease, loading progress, and gallery refresh remain in their existing adapters. Category IDs remain unencoded in these paths to preserve the legacy URL shape; the platform encoder remains injected for existing series-tree/episode candidate construction.

## Verification

- `verify_stalker_catalogue_request_policy191.py`: 6/6 checks.
- Existing Stalker series-candidate guard: 6/6.
- Stalker bootstrap guard: 7/7.
- Stalker workflow-port guard: 21/21.
- Stalker live-group boundary guard: PASS.
- Package/identity guard: PASS.
- Project organization audit: PASS, 582 production files/resources assigned, no unknown source owners.
- Full Domain production Kotlin compilation with Kotlin 1.9.0: PASS (existing legacy warnings only).
- Executable Kotlin policy harness: PASS for genres, categories, ordered pages and portal endpoint.
- ZIP integrity and SHA-256 are recorded in the delivery response.

The integrated static runner was attempted but did not complete within the available execution window. Android/Gradle tests were attempted separately: Gradle 8.5 could not be downloaded because DNS resolution for `services.gradle.org` failed (`UnknownHostException`). Therefore Android compilation, JUnit discovery, Robolectric, Lint, R8, APK/signing, Cast/DLNA device integration and physical-device testing remain unverified.

## Scope status

This is a bounded production extraction in the Stalker catalogue URL policy. It does not complete Stalker paging/session/catalogue ownership, nor the broader Catalogue/Search/Favorites/History, Settings/Downloads, Playback/Failover, Cast/DLNA integration, or Android validation work. Those remain explicit follow-up work; no completion claim is made for them.
