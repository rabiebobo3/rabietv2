# RabieTV2 191 — Architecture continuation (2026-12-15)

## Changes made in this continuation

### Xtream protocol/data responsibilities

`XtreamDataPortAdapter191` is now a compatibility composition facade only. Its work is delegated to:

- `XtreamHttpRequestAdapter191` (`XtreamRequestPort191`): HTTP request orchestration and Volley transport creation.
- `XtreamCatalogueDataAdapter191` (`XtreamCataloguePort191`): category and catalogue-entry decoding.
- `XtreamEpisodeDataAdapter191` (`XtreamEpisodePort191`): series episode/season mapping.

This preserves the existing aggregate `XtreamDataPort191` contract while making the three responsibilities independently replaceable and testable.

### Playback composition wiring

The 16 `MainScreenComposition191.provideBinding_*` functions formerly held in `MainScreenPlaybackGraph191.kt` were separated into:

- `MainPlaybackUiBindings191.kt`
- `MainPlaybackEngineBindings191.kt`
- `MainPlaybackRecoveryBindings191.kt`

The existing binding scopes and runtime behavior were preserved; this change reduces the size and responsibility concentration of the composition source files. Architecture guards were updated to inspect the new owning files.

## Verification performed

- `tools/audit_project.py`: PASS (547 production files/resources assigned; no unknown owners).
- `tools/r5_feature_dependency_graph.py`: PASS (408 files, 458 symbols, 91 dependency edges, 0 ambiguous).
- Every `tools/verify_*191.py`: PASS.
- No Gradle build, Android compilation, APK/AAB, R8, Lint, Robolectric, instrumentation, or physical-device test was run.

## Work still required — this is not a completed comprehensive refactor

- Complete Stalker workflow decomposition and remove remaining source/UI/runtime coupling.
- Deeply reduce `MainScreenComposition191` and the Main screen facade responsibilities.
- Complete Player/Failover/Recovery boundary separation beyond composition wiring.
- Complete catalogue/search/favorites/downloads/settings ownership separation.
- Complete Cast and DLNA isolation and execute device-level integration tests.
- Run Android/Gradle test, lint, shrinker, and release validation when explicitly authorized and when required environment inputs are available.

No package/application ID, version identity, signing configuration, or persisted preference/database key was intentionally changed.
