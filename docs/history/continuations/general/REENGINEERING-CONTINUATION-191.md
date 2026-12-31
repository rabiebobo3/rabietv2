# RabieTV2 191 — Architecture continuation

## Scope of this source-only continuation

This continuation preserves the application identity and existing runtime behavior. It does not claim that the full architecture program is complete. No Gradle task, Android APK build, Lint, R8, or device test is part of this change set.

## Changes made

### Source-switch cancellation boundary

`MainSourceCancellation191Scope191` no longer imports the DLNA control transport or the main feature runtime. The scope exposes narrow cancellation actions instead:

- `cancelDlnaCommand()`
- `cancelMovieRelayCommands()`

`MainSourceCancellation191.kt` now invokes those injected actions. The application composition root binds them to `dlnaControl191`, `MovieRelay172`, and `MovieRelay174`. This keeps concrete DLNA/movie-relay ownership at the application edge instead of embedding those feature dependencies in the source cancellation coordinator.

The ordered cancellation coordinator remains unchanged: activation invalidation, search invalidation, DLNA command cancellation, relay cancellation, generation advancement, tagged request cancellation, and playlist cancellation. The domain `SourceCancellation191` remains the owner of failure policy and ordering.

A dedicated static guard, `tools/verify_source_cancellation_boundary191.py`, verifies the dependency direction, both composition bindings, and the cancellation order.

### Catalogue dependency cleanup

Removed unused `MainActivity` imports from `MainOrder.kt`, `MainRefresh.kt`, `MainSmartCache.kt`, and `RefreshView156.kt`. Updated stale comments that described these functions as Activity extensions; they are scoped catalogue binding extensions. No function body or runtime logic was changed in this cleanup.

## Static verification

- `tools/audit_project.py`: PASS; 540 production files/resources assigned, no unknown source owners.
- `tools/r5_feature_dependency_graph.py`: PASS; 401 source files, 450 declared symbols, 93 lexical cross-owner edges, 0 ambiguous edges.
- `tools/verify_source_cancellation_boundary191.py`: PASS; 8 checks.
- `tools/verify_r5_integrated_source.sh`: PASS for the static Python audit/guard suite (19 tools); the Domain Kotlin compilation step is skipped by default to honor the source-only/no-build constraint.

These checks are source-level guards, not Kotlin/Android compilation or runtime tests. A prior full-script attempt entered the optional standalone Domain Kotlin compilation and was terminated by the execution time limit; it is not counted as a pass. No Gradle or APK build was run.

## Preserved project identity

- `namespace`: `com.rabie.tv2`
- `applicationId`: `com.rabie.tv2`
- `versionCode`: `191`
- `versionName`: `10.9-mac148-complete-191`

## Remaining architecture work

This is a bounded continuation, not the requested comprehensive completion. The larger ownership and coupling work remains, especially the main↔catalogue navigation/binding dependency, main↔sources orchestration, playback↔sources/cast coordination, and the oversized composition graphs. Cast/DLNA real receiver tests and full Android test/build verification also remain unperformed by request or environment constraints.
