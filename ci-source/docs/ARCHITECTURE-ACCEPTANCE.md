# Architecture acceptance ledger

This is an acceptance checklist, not a claim of comprehensive completion or a percentage estimate.

## Implemented and checked

- Real `app -> data/domain`, `data -> domain`, framework-free `domain` modules; resolved dependency checks and source guard fixtures.
- Catalogue/source coordination and parsing moved behind tested ports/repositories; compatibility APIs retained where still needed.
- Activity-owned failover data, independent source-activation scope and shared ownership injection.
- App presentation/catalogue owns the current items, navigation history, mode/category/parent fields behind compatibility adapters. This centralizes data ownership only; it is NOT complete presenter extraction.
- One central `activeServerId` setter revokes leases on actual identity changes, including direct assignments. Explicit activation also revokes for same-ID reactivation; destruction revokes the scope. The setter does NOT reset failover flags, reload data or perform network/persistence work.
- Stale callback boundaries for failover readiness, Xtream catalogue/API memory-cache delivery, Stalker handshake/categories/content orchestration/live entries/movie-series pages.
- Cooperative revoked live-spool cleanup: scoped producer closes when resumed; temporary135 files disposed, persistent145 retained.
- Debug/Release JVM tests, domain/data checks and R8/resource compilation used as separate gates, not device evidence.
- Full app Lint inventoried without suppressing findings: remaining165errors/468warnings at checkpoint39; still a failing acceptance gate.

## Required before comprehensive architecture acceptance

| Area | Current limitation / concrete acceptance requirement |
|---|---|
| Activation lifecycle | Test direct changes, deletion, same-ID activation, A->B->A and destruction on Android; JVM guard tests alone do not prove Activity lifecycle behavior. |
| Same-activation ownership | Define category/refresh/reconnect generations; current leases intentionally cover activation identity, not every navigation or refresh. Preserve independent movie/series/download work. |
| Thread/transaction policy | Document actual callback threads and locks, and avoid treating lease checks as atomic state/cache/emit transactions. |
| Playback/details | Review remaining detail/link and recovery callbacks without changing Cast/DLNA or live rescue behavior. |
| Presentation composition | Review Activity, screen adapters and mutable UI/platform ownership; many extension functions still access Activity properties. Extraction alone is not a finished presentation architecture. |
| Resource lifetime | Review existing non-revocation mapper exceptions and callers abandoning lazy sequences mid-yield; cooperative revocation does not solve all resource leaks. |
| Android lint | Resolve or individually justify findings through valid code/resource changes and reviewed API opt-ins; no blanket baseline/disable to claim success. Protect visual/back-navigation/TV behavior. |
| Upgrade/data | Signed higher-code private test build only when appropriate; install over prior version without clearing data. Verify accounts, catalogue, updater, panel, cache, downloads/offline and source handover. |
| Playback acceptance | Physical device validation of local playback, Cast switching, DLNA channels and known-supported films. JVM/HTTP success is not playback evidence. |
| Delivery/rollback | Preserve emergency175 and frozen private178; do not distribute new code under178metadata or publish OTA without explicit version authorization. |

## Following architecture, not silently bundled into it

1. Installed footprint: SAME device before/after measurements; APK bytes are not installed size. No unsupported speed claims or arbitrary codec/ABI/feature removal.
2. Client security with signing/update identity and feature preservation.
3. Firebase/accounts/backend verification LAST. No backend writes, schema changes or account-validation migration in the architecture ownership work.
