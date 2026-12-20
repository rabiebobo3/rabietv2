# r3 repair continuation — implementation and verification ledger

## Source identity

- Input: `RabieTV2-191-r3-repaired-source.zip`
- Input SHA-256: `1e4460067bf8f717ce6072d9f0cffe70f2b63326a54015e3b16dd9de1f076e42`
- An unmodified copy was saved as `RabieTV2-191-r3-repaired-source-original-verified.zip` outside the source tree.
- Worktree was freshly extracted from that exact archive. No r4/r4-fixed source was used.
- `applicationId`, namespace, package names, `versionCode`, `versionName`, SDK levels, dependencies, provider URLs/headers/retry/timeouts, and Media3 setup order were not changed.

## Implemented changes

| Status | Files / symbols | Ownership before | Ownership after | Removed dependency / preserved behavior | Evidence |
|---|---|---|---|---|---|
| Implemented and independently verified (not Android-integrated test verified) | `domain/.../playback/HeartbeatTaskOwner191.kt`; `app/.../MainActivity.kt`; `features/playback/recovery/MainLiveRecovery.kt`; `features/playback/smart/MainHeartbeat191.kt`; `features/main/runtime/MainLifecycle191.kt` | `MainActivity` held a raw `Handler` and `Runnable`; start/stop manipulated callbacks directly; `Heartbeat191` rescheduled through a scheduler that posted raw callbacks to handlers | Domain owner owns active generation, guarded recurring callback, delayed main callbacks, stop/close; Android adapter owns its private heartbeat Handler and borrows the existing main Handler | Removed `MainActivity.heartbeatHandler`, `MainActivity.heartbeatRunnable`, and `isInit_heartbeatRunnable`. Kept `Heartbeat191` tick body, separate queues, 1000ms tick, and tick decision order unchanged. Start/start, stop/start, stale callback, and destroy/close are guarded | `HeartbeatTaskOwner191` compiles with Kotlin 1.9.0; standalone behavioral harness PASS. Five JUnit tests added but Gradle/JUnit not run |
| Implemented and independently verified (not Android-integrated test verified) | `presentation/catalogue/CatalogueScreenState.kt`; `features/main/MainActivity.kt`; `tests/unit/app/.../CatalogueScreenStateTest.kt` | Empty saved search snapshot was returned as `null`, indistinguishable from “no active search”; source switch invalidated `SearchSession191` but left the old catalogue search snapshot alive | Empty snapshot restores as an actual empty mutable list; source activation callback discards the prior-source snapshot before request cancellation and activation continues in its existing order | Keeps list item identity and detached mutable restore copy; `null` now means there was no active search to restore. Does not restore old source results into a newly activated source. `MainSearch`, `MainNavigation`, and `MainOrder` remain wired to `CatalogueScreenState` | Catalogue state compiles with Kotlin 1.9.0; standalone behavioral harness PASS. Five JUnit tests added but Gradle/JUnit not run |
| Existing behavior retained; prior domain tests not rerun | `SourceRuntime191`, `SourceActivationScope`, `SearchSession191`, `MainActivity.cancelSourceRequests`, Stalker/Xtream/M3U request adapters | Existing source generation/lease and cancellation logic | No broad source refactor in this continuation; only source-change callback now also discards catalogue search snapshot | Existing `beforeSourceChange` -> request cancellation/invalidation -> source identity assignment sequence remains unchanged. No provider request contracts modified | Added `SourceRuntime191Test.resultFromSourceABecomesIneligibleAfterSourceBActivation`; existing `SourceActivationScopeTest` and `SearchSession191Test` also cover lease invalidation. These JUnit tests were not executed in this environment |
| Not implemented | `MainCast`, `CastSessionOwner191`, `DlnaCastService`, relay/proxy resources | Existing owners/adapters remain | No new claim of ownership change | Direct/relay/fallback, seek/pause/stop, and credential forwarding paths left untouched | Requires Android/integration tests; not changed without verification |
| Not implemented | broader `main ↔ playback`, `main ↔ sources`, `playback ↔ sources` feature boundaries | Existing extension and Activity references remain | No facade or service locator introduced | No behavior or provider contract changes | Coupling script shows unchanged estimates; see measurements |
| Reviewed, left unchanged | Home, Login, Library, Offline, Guide, Updates | Existing feature implementations | No confirmed ownership defect selected for this focused continuation | No unnecessary rewrite | Production source inventory completed; no claim that each feature has been behaviorally tested |

## Search behavior clarified

- A search on an empty folder now restores an empty list rather than falling through to a fresh `renderGallery` call. This preserves the exact original empty-folder state.
- On a source identity change, `CatalogueScreenState.clearSearch()` releases the old source snapshot; `SearchSession191.invalidate()` continues to reject delayed autoplay/clear callbacks.
- Mode/context changes continue to invalidate the search session and clear the search snapshot through `MainNavigation`.
- `MainOrder.saveCustomOrder()` still refuses to persist filtered search results while `searchActive` is true.

## Environment and commands

| Command / inspection | Exit / result | Meaning |
|---|---|---|
| `sha256sum RabieTV2-191-r3-repaired-source.zip` | PASS, exact expected hash | Input verified before edits |
| Copy archive then `sha256sum` backup | PASS, same hash | Immutable baseline saved |
| `java -version` | OpenJDK 21.0.12 | Project config requests Java 17 bytecode/toolchain |
| `command -v gradle adb sdkmanager`; search local Gradle caches and Android SDK paths | Not found | No installed Gradle, adb, sdkmanager, Gradle 8.5 distribution, or Android SDK/android.jar found in searched paths |
| `./gradlew --offline --version` | EXIT 1; `UnknownHostException: services.gradle.org` | Wrapper distribution not cached; wrapper attempted download and DNS failed |
| `kotlinc -jvm-target 17 HeartbeatTaskOwner191.kt` | EXIT 0 | New domain owner compiles independently |
| Standalone heartbeat owner harness | PASS | Repeated start, stale callback, stop/start, delayed main callback invalidation, close twice, restart rejection |
| `kotlinc CatalogueScreenState.kt` + standalone harness | PASS | Empty snapshot, context discard, new-context capture |
| `python3 tools/audit_project.py` | EXIT 0; `PROJECT_ORGANIZATION_PASS: 386` | Inventory regenerated, new production file mapped |
| `python3 tools/measure_main_activity.py` | EXIT 0 | See before/after below |
| `python3 tools/feature_coupling.py` | EXIT 0 | See before/after below |
| `python3 tools/media3_order.py` | EXIT 0 | Media3 occurrence map regenerated; no player setup calls changed |
| Gradle unit tests / Android compile / full Lint / R8 / Release / APK signature | Not run | Gradle distribution and Android SDK unavailable; signing credentials not assumed or printed |

## Before / after measurements (same scripts)

| Measure | Baseline extracted from input ZIP | Modified worktree | Interpretation |
|---|---:|---:|---|
| MainActivity depth-1 properties | 356 | 354 | Two raw fields removed; one owner delegate added |
| `lateinit` | 10 | 9 | Raw heartbeat Runnable removed |
| delegated properties | 10 | 11 | Heartbeat owner reference replaces Activity-owned Handler lifecycle |
| accessors | 259 | 258 | Removed `isInit_heartbeatRunnable`; no replacement getter/setter bag |
| backing properties | 77 | 76 | Removed raw heartbeat Handler |
| unique extension names | 332 | 332 | No extension renaming/moving to manipulate metric |
| estimated mutual feature pairs | 10 | 10 | Broader feature coupling is not solved by this continuation |
| `main -> playback` / `playback -> main` | 40 / 27 | 40 / 27 | unchanged |
| `main -> sources` / `sources -> main` | 33 / 37 | 33 / 37 | unchanged |
| `playback -> sources` / `sources -> playback` | 25 / 14 | 25 / 14 | unchanged |

## Release and device status

- No APK was built; no APK SHA-256 or certificate fingerprint exists for this source.
- No signing key was attached, discovered, or substituted. No secret values were printed.
- No emulator, Android phone/TV, Cast receiver, or DLNA receiver was available for device testing.
- This is a focused continuation, not completion of the full architecture program. Source, Cast/DLNA, broader feature contracts, Gradle tests, Android compile, Lint, R8, and signed Release remain open.
