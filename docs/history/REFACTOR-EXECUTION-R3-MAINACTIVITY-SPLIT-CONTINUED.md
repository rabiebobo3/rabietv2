# R3 continued — MainActivity split step, DLNA/SOAP tests, Gradle/Lint set

Date: 2026-12-08. Base: `RabieTV2-191-r3-remaining-fixes-continued-source.zip`.

## Source changes (not compiled — see limits)

| Change | Detail |
|---|---|
| `cancelSourceRequests()` | Moved verbatim to `features/main/runtime/MainSourceCancellation191.kt` as `internal fun MainActivity.cancelSourceRequests()`. Order unchanged. `this::x.isInitialized` replaced by the existing internal `portalQueueReady191` / `pageQueueReady191` accessors (an extension cannot use `isInitialized`). All callers (`MainActivity` source-runtime lambda, `MainFailover`, `MainLifecycle191`, `MainRefresh`) are in package `com.rabie.tv2`, so they resolve to the extension without edits. |
| `ServerItem` | Moved out of `MainActivity` to `features/sources/servers/ServerItem.kt` (still public, same fields/constructor). Import in `MainServers.kt` removed. |
| `RefreshView156` | Moved to `features/catalogue/screen/RefreshView156.kt`. Import in `MainRefresh.kt` removed. |
| `ArchitectureGuardsTest` | `ALLOWED_NESTED_TYPES` lowered (ServerItem, RefreshView156 removed) in the same change, as that file requires. |
| Gradle | Explicit `lint {}` blocks in `app` and `data`; CI now runs `:app:lintDebug :app:lintRelease :data:lintDebug` and uploads those reports. No dependency, SDK level, signing or version change. |

`MainActivity.kt`: 919 → 904 lines. This is a small step. The remaining bulk is ~100 delegating
properties and view/state holders that other files access as `activity.x`; moving them needs
call-site changes across the project and must be done with a compiler available.

Binary-name note: `MainActivity$ServerItem` / `MainActivity$RefreshView156` no longer exist.
Neither is referenced by ProGuard rules, Gson, or the manifest (searched). `MainActivity$Ch` and
`$Server` are untouched.

## New tests (authored in repo)

- `DlnaSoapComprehensive191Test` — envelope structure, name/length validation, argument order, markup/injection resistance, Arabic and supplementary characters, DIDL typing/namespaces, endpoint hardening (size cap, DOCTYPE case, userinfo/fragment, versions, nested friendlyName).
- `DlnaControlTicketStress191Test` — direct SOAP A→B→A tickets, stale ticket never opens a connection, replacement/cancel while blocked releases the worker, stale fault code not published, 25 sequential replacements leave nothing active, no retry on open failure.

## Verification actually performed

| Check | Result | Limit |
|---|---|---|
| New + existing DLNA control tests (`DlnaSoapComprehensive191Test`, `DlnaControlTicketStress191Test`, `DlnaControlTransport191Test`, `DlnaSoap163Test`, `DlnaEndpoint162Test`, `DlnaControl161Test`) | 90 methods PASS | Compiled with the JDK compiler API and run by a small reflection runner with a minimal JUnit-annotation shim and a `Diag` stub. Not the Gradle/JUnit run. Output also contains expected XML-parser noise from the malformed-XML tests. |
| `ArchitectureGuardsTest` (source-scanning) | 6 PASS | Same shim runner; run from the project root after the move. |
| Stale references to the moved nested classes | none found | grep over the tree (excluding `docs/history`). |
| Kotlin compilation of the three moved/new Kotlin files and of MainActivity | NOT RUN | No `kotlinc`, Android SDK, or network in this environment. Correctness of the move rests on visibility review (all members used are `internal`, same package/module) and must be confirmed by `./gradlew :app:compileDebugKotlin`. |
| Gradle (`:domain:check :data:check :app:testDebugUnitTest :app:testReleaseUnitTest`) | NOT RUN | `services.gradle.org` unreachable. |
| Robolectric (`CatalogueListHost191AndroidTest`) | NOT RUN | Needs Gradle plus the Robolectric android-all artifact download. No new Robolectric test was added: the DLNA transport/SOAP code has no Android dependency, so JVM tests are the right level. |
| Lint (app release/debug, data) | NOT RUN | Configured only. |
| Release APK / R8 / signing | NOT RUN | No SDK, no keystore, no original APK. No APK is delivered and no certificate was created. |

## Run on a machine with the SDK

```
export RABIE_KEYSTORE=... RABIE_STORE_PASSWORD=... RABIE_KEY_ALIAS=... RABIE_KEY_PASSWORD=...
./gradlew :domain:check :data:check :app:testDebugUnitTest :app:testReleaseUnitTest
./gradlew :app:lintDebug :app:lintRelease :data:lintDebug
./gradlew :app:assembleRelease
apksigner verify --print-certs app/build/outputs/apk/release/*.apk
```
The push of this branch also runs the same steps in `.github/workflows/android.yml` (CI keystore is throwaway, so that APK cannot update an installed build signed with your key).
