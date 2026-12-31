# RabieTV2 191 — Reengineering continuation (2026-12-15)

## Scope of this continuation

This archive continues the existing R34 integrated source. It does not claim that the complete application-wide reengineering is finished.

### Implemented in this continuation

1. `DlnaControlTransport191` now has a permanent retirement state distinct from reusable command cancellation.
   - `cancelCommand()` still cancels only the active SOAP command and keeps the transport reusable.
   - `close()` permanently retires the screen-scoped transport, increments the command generation, disconnects the active connection, and is idempotent.
   - `post(ticket, ...)` checks the permanent closed state both before opening a connection and before adopting it, preventing stale references from starting new network work after screen teardown.
   - `isCurrentCommand()` now reports false after permanent retirement.
2. `DlnaFeatureSession191.close()` permanently closes the SOAP transport and closes SSDP discovery. It no longer merely cancels one command while leaving the transport reusable.
3. Removed unused imports from the low-level DLNA SOAP transport that incorrectly suggested dependencies on presentation, storage, and memory packages.
4. Removed unused Main-runtime and account imports from `CastProxySessionOwner191`; the owner is now a self-contained request-generation/callback owner at source level.
5. Added regression coverage for transport retirement and a source guard that checks the DLNA/Cast transport boundary and permanent close wiring.
6. Updated the DLNA session boundary guard to require permanent retirement rather than command cancellation.

## Verification performed

- `python3 tools/audit_project.py`: PASS — 542 production files/resources assigned; no unknown source owners.
- `python3 tools/r5_feature_dependency_graph.py`: PASS — 403 files, 452 symbols, 91 edges, 0 ambiguous.
- All `tools/verify_*191.py` guards: PASS (22 scripts, run individually).
- `javac -source 8 -target 8` for `DlnaControlTransport191.java`: PASS (deprecation/bootstrap warnings only).
- Standalone Java retirement harness: PASS — close invalidates an earlier ticket, rejects later posts, and does not open a network connection.
- Kotlin compilation of all 85 Domain source files with `kotlinc -jvm-target 17`: PASS (existing legacy warnings only).
- ZIP integrity check: performed after packaging.

## Not performed / not claimed

- No Gradle invocation, Android app compilation, APK/AAB build, R8, Lint, Robolectric, or Android instrumentation run.
- No physical Cast receiver or DLNA renderer was available; hardware interoperability is not verified.
- The remaining large-scale decomposition of `MainScreenComposition191`, the Android-heavy `OfflineDownloads148`, and all residual coupling among Main, Playback, Sources, Catalogue, Search, Favorites, and Settings is not complete.
- M3U, Xtream, and Stalker workflows retain existing legacy Android-facing adapters; this continuation does not claim a full protocol-layer extraction.
- No signing certificate, application ID, namespace, version code/name, persistence key, or package identity was intentionally changed.

## Identity preserved in source

- namespace: `com.rabie.tv2`
- applicationId: `com.rabie.tv2`
- versionCode: `191`
- versionName: `10.9-mac148-complete-191`

This is a verified continuation archive, not a declaration that every requested reengineering task or device test is complete.

## Additional implementation pass — Offline feature boundary extraction

A further source-level decomposition was applied after the continuation baseline:

- Added `OfflineRecordStore148` to own the existing `offline148` SharedPreferences JSON index and download-position cleanup. The persisted preference file, JSON key, record fields, and serialization shape remain unchanged.
- Added `OfflineDownloadManagerGateway148` to own DownloadManager queries, status interpretation, enqueue requests, and removal. The public `OfflineDownloads148` facade remains in place for existing callers.
- Added `OfflineDownloadPreflight148` to own bounded HTTP preflight, response sampling, allowed request-header filtering, and CR/LF rejection. `OfflinePolicy148` remains the pure format/identity/disk-space policy.
- Reduced `OfflineDownloads148` to orchestration of the existing public API, deduplication, storage path policy, and user feedback.
- Added `OfflineDownloadPreflight148Test.kt` and `tools/verify_offline_feature_boundaries191.py`.

Verification for this pass:

- Offline boundary guard: 7/7 checks passed.
- Kotlin/JVM compilation of `OfflinePolicy148` and `OfflineDownloadPreflight148`: passed (one Java URL deprecation warning).
- Project organization and dependency graph audits passed after the extraction.

This is a real feature-boundary extraction, but it does not complete the requested application-wide reengineering. In particular, the Main/Playback/Failover decomposition, protocol-level M3U/Xtream/Stalker extraction, Catalogue/Search/Favorites/Settings decomposition, Cast/DLNA integration tests, and full Android validation remain outstanding. No Gradle build or APK build was run.
