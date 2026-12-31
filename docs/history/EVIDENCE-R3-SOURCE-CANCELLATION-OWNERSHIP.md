# Source-cancellation ownership step (R3) — scope, evidence, limits

Base: `RabieTV2-191-r3-inventory-fix-source.zip`, SHA-256 `11c2bf25ee8e83f21473cf4e7f445c95e4e5ba6b989c52f61d1ca7fb6ef8090a` (verified). The outer `files (3).zip` was not present in the session; only the inner archive's hash could be checked.

## What changed (this is a limited step, not a completed decomposition)

| Previous responsibility | New owner | Production path | Test | Remaining coupling and why |
|---|---|---|---|---|
| Order and failure policy of source-switch cancellation (inline in an Activity extension) | `domain/sources/SourceCancellation191` (Java, JDK-only) | `MainSourceCancellation191.kt` builds it from `createSourceCancellation191()`; `MainActivity.sourceCancellation191` (lazy); every caller still uses `cancelSourceRequests()` | `SourceCancellation191Test` (7, executed), `SourceCancellationWiring191Test` (4, source-text only) | The steps are lambdas that still capture Activity members (search session, DLNA transport, Volley queues, playlist owner, activation scope). Those resources are not yet owned outside the Activity; the coordinator just no longer needs the Activity type. |
| Request-generation tokens `portalPlaybackSelection`, `proxyCastRequest143`, `liveCastRequest142` (raw `var`s written by playback, Cast, DLNA, Stalker, Nova) | `domain/sources/RequestGenerations191` (atomic counters) | Activity properties now delegate to it; all ~25 call sites (`++x`, comparisons) unchanged | `SourceCancellation191Test` (advance semantics, 8x200 concurrent cancels lose no increment) | Features still read and bump them through Activity accessors. Moving call sites to the owner needs a compiler. |

Order preserved: activation lease, search, DLNA command, relay commands (guarded, reported to `Diag.swallowed`), generations, request queues, playlist. Steps outside the relay step are unguarded exactly as before (tested).

`ArchitectureGuardsTest.MAX_BACKING_FIELDS` lowered 79 to 75 (measured 77 to 75 by the guard's own scanner). No guard was relaxed. `docs/generated/PROJECT-FILES.tsv` regenerated with `tools/audit_project.py` for the two new domain files only.

Not done: main/sources/playback mutual-dependency reduction beyond the above, M3U/Relay/Heartbeat changes, any change to DLNA/Cast features.

## Executed here (JDK compiler API + JUnit-annotation shim; NOT the Gradle/JUnit suite)
Run from the final tree (inventory regenerated first: 393 files): 113 methods passed, 0 failed, 0 skipped. Classes: SourceCancellation191Test (7), MovieRelayOwnership191Test, DlnaControlTicketStress191Test, DlnaControlTransport191Test, DlnaSoapComprehensive191Test, DlnaSoap163Test, DlnaEndpoint162Test, DlnaControl161Test, ArchitectureGuardsTest (6), SourceCancellationWiring191Test (4). Kotlin tests (PlaylistRequestOwner191, Heartbeat, Cast credentials, etc.) were NOT run. Domain Java test run with the shim is not `:domain:test`.

## Not executed (blocker re-probed this session)
`javac`, `kotlinc`, `gradle`, `sdkmanager`, `apksigner` absent; no Android SDK, no Kotlin/JUnit/Robolectric jars on disk; `services.gradle.org`, `repo.maven.apache.org`, `dl.google.com`, `pypi.org` unreachable (HTTP 000). Therefore NOT RUN: Kotlin/Java compile of the app (Debug/Release), Domain/Data/App Gradle tests, Robolectric, Lint, R8/shrinking, APK build, signature comparison, `:app:verifyProjectOrganization` for this tree. The Kotlin edits in `MainActivity.kt` and `MainSourceCancellation191.kt` are therefore UNCOMPILED. Points to check first when compiling: SAM conversion of `Runnable { ... }` / `Consumer<Exception> { ... }` to the Java constructor, and Kotlin property delegation with `++`/`+=` on the three accessors.
`app/google-services.json` is absent (not fabricated); no keystore/APK/TMDB key available.
