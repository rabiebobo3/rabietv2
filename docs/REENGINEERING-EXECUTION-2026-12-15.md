# RabieTV2 191 — reengineering continuation (2026-12-15)

## Scope of this pass

This pass continues the full source archive from `RabieTV2-191-Comprehensive-Reengineering-Continuation-2.zip`. It is a bounded architecture cleanup, not a claim that all requested reengineering is complete.

## Production changes

1. **DLNA discovery boundary** — removed stale imports from `DlnaDiscovery191`. The SSDP/description-document discovery implementation now has no imports from any application feature, Android UI, or presentation adapter. Its existing injected SSDP socket, description fetcher, clock, and diagnostics seams remain unchanged.
2. **Cast SDK adapter boundary** — removed stale dependencies on `features.main.runtime`, diagnostics wildcard, and account wildcard from `CastSessionOwner191`. The adapter continues to own Cast SDK listener registration and unregister through `SessionLifecycle191` in Domain.
3. **Architecture regression guard** — added `tools/verify_receiver_transport_isolation191.py` and included it in the normal static verification sweep. It checks five boundary/lifecycle assertions.
4. **Documentation** — recorded this pass and its exact verification limits here.

No protocol behavior, navigation, persisted settings, storage keys, player selection, package identity, or version declarations were intentionally changed.

## Verification performed

- `python3 tools/verify_receiver_transport_isolation191.py`: 5/5 checks passed.
- All 22 `tools/verify_*191.py` guards passed individually.
- `python3 tools/audit_project.py`: `PROJECT_ORGANIZATION_PASS`, 542 production files/resources assigned.
- `python3 tools/r5_feature_dependency_graph.py`: `R5_DEPENDENCY_GRAPH_PASS`, 403 files, 452 symbols, 91 edges, 0 ambiguous edges.
- Standalone Kotlin compilation of `DlnaDiscovery191.kt` with JVM target 17 passed (one Java URL constructor deprecation warning).
- No Gradle, Android app compilation, Robolectric, Lint, R8, APK, receiver-device, or physical Android/Android TV tests were run.

## Remaining work — explicitly incomplete

- **Player / Failover / UI:** broad coupling remains in binding scopes and legacy player implementation. The latest dependency inventory still reports 60 direct `features.main` imports and 26 direct `features.sources` imports from Playback.
- **M3U / Xtream / Stalker:** protocol-specific workflow classes still have dependencies on Main, Catalogue, and UI. Existing domain/data ports do not yet cover the complete workflows.
- **Cast / DLNA:** low-level discovery and Cast SDK lifecycle boundaries are cleaner, but screen workflows and proxy/service paths retain Main/source/player dependencies. Real receiver integration remains untested.
- **Catalogue / search / favorites / downloads / settings:** ownership is partly session-scoped, but feature workflows and persistence/UI bindings still overlap and need staged extraction.
- **Main composition:** `MainScreenComposition191` remains a 229-line composition root with 54 binding providers; a further staged graph/owner extraction is outstanding.

## Compatibility invariants

`namespace` / `applicationId` remain `com.rabie.tv2`; `versionCode` remains `191`; `versionName` remains `10.9-mac148-complete-191`. No Gradle or APK build was run, as requested.

Latest continuation: 63. Nova delayed recovery is now invalidated both on selection changes and when Nova transitions to stopped. Full architectural extraction remains in progress; Android/Gradle and device integration validation remain outstanding.
