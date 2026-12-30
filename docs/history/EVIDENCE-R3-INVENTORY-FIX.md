# Evidence — inventory fix and re-run of runnable checks

Base: `RabieTV2-191-r3-mainactivity-split-continued-source.zip`, SHA-256 `fd1d7516360f1c52afafaaaaf5a196b6183577cde8308a2457442df1b2541205` (matches the value in the task; verified against the file in the output folder). The outer `files (2).zip` was not present in this session, so its own hash could not be checked.

## Fixed (confirmed defect)
`docs/generated/PROJECT-FILES.tsv` regenerated with `python3 tools/audit_project.py` (output: 391 files assigned). Diff vs base: exactly three added rows, no removed or changed rows:
- features/catalogue/screen/RefreshView156.kt — app feature / catalogue / screen
- features/main/runtime/MainSourceCancellation191.kt — app feature / main / runtime
- features/sources/servers/ServerItem.kt — app feature / sources / servers
The guard (`gradle/architecture-boundaries.gradle`) and the tool were not modified. A Python re-implementation of the guard's inventory loop reports no uninventoried file; this is NOT the Gradle task `:app:verifyProjectOrganization`, which was not run.

## Re-run (JDK compiler API + JUnit-annotation shim + Diag stub, final tree)
102 methods passed, 0 failed: MovieRelayOwnership191Test, DlnaControlTicketStress191Test, DlnaControlTransport191Test, DlnaSoapComprehensive191Test, DlnaSoap163Test, DlnaEndpoint162Test, DlnaControl161Test, ArchitectureGuardsTest. The malformed-input tests print expected XML-parser messages and pass.
Not covered by this run: PlaylistRequestOwner191, Heartbeat, Cast credential tests and all other Kotlin tests (no Kotlin compiler here).

## Not done — blockers (environment, not defects)
| Item | State | Blocker / command |
|---|---|---|
| Kotlin/Java compile Debug and Release | NOT RUN | no kotlinc, Android SDK or Gradle distribution; no network (`services.gradle.org` unreachable) |
| Domain/Data/App tests, Robolectric | NOT RUN | same |
| Lint app/data incl. Release | NOT RUN | same |
| R8 / resource shrinking / Release APK / signature check | NOT RUN | same, plus no original keystore or APK |
| google-services.json | MISSING | `app/google-services.json` absent from the source; provide privately before a Google Services build; no placeholder created |
| TMDB key | UNVERIFIED | `RABIE_TMDB_KEY` not available |
| Device / TV / Cast / DLNA receiver tests | NOT RUN | no device or receiver |
| Responsibility split (ownership component for source cancellation, shared main/sources/playback state) | NOT IMPLEMENTED | would be an uncompiled multi-file Kotlin change; deliberately not done without a compiler |

The Kotlin move of `cancelSourceRequests`, `ServerItem` and `RefreshView156` remains unproven by compilation.
