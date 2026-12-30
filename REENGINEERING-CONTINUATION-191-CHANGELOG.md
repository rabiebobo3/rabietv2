# RabieTV2 191 — continuation changelog

## Input

- `RabieTV2-191-main-graphs-refactor-continuation-01.zip`
- SHA-256: `2b0dd48bcf2247a575071d1b6d5eedaf9229e4ac68c86e15b4cbc3a6d52594eb`

## Production changes in this continuation

1. Added `domain/src/main/kotlin/com/rabie/tv2/domain/failover/FailoverChannelMatcher191.kt` as a pure Domain policy.
2. Replaced the inline matching loops in `MainFailoverExecution191.replayOnFailover` with a call to the Domain matcher. The synchronized snapshot and downstream playback behavior remain in the Android-facing adapter.
3. Added five unit test cases in `tests/unit/domain/kotlin/com/rabie/tv2/domain/failover/FailoverChannelMatcher191Test.kt`.
4. Added `tools/verify_failover_channel_matcher191.py` and included it in `tools/verify_r5_integrated_source.sh`.
5. Updated progress and delivery reports to distinguish completed work from remaining architecture scope.

## Verification evidence

- Input ZIP SHA-256 matched the recorded digest.
- Input ZIP `unzip -t`: PASS.
- Targeted Kotlin/JVM compile of `ChannelRecord`, `ChannelKind191`, `FailoverChannelMatcher191` and a standalone harness: PASS.
- Standalone runtime harness: PASS, five behavioral scenarios.
- New failover matcher static guard: PASS, six checks.
- `tools/audit_project.py`: PASS, 565 production files/resources assigned.
- `tools/verify_package_refactor191.py`: PASS.
- `tools/verify_screen_graph_split191.py`: PASS, 38 providers across 10 graph files.
- `tools/verify_playback_player_owner191.py`: PASS, nine checks.
- `tools/verify_playback_surface_owner191.py`: PASS, six checks.
- `tools/verify_sources_data_ports191.py`: PASS.
- `tools/verify_source_cancellation_boundary191.py`: PASS, eight checks.
- A full Domain Kotlin compile attempt exceeded the execution window. No Gradle/JUnit, Android build, Robolectric, Lint, Release/R8, APK signing, or physical-device tests are claimed.

## Preserved identity

No build identity, Manifest, persistence schema/key, signing configuration, provider endpoint, Cast/DLNA feature, or Android TV/remote behavior was intentionally changed. `applicationId`, namespace/package, `versionCode`, and `versionName` remain as in the input source. No APK was built or signed.

## Honest completion status

This is an incremental source continuation, not the final comprehensive reengineering. Playback lifecycle/ownership, full Failover isolation, complete M3U/Xtream/Stalker protocol layers, Cast/DLNA device acceptance, Catalogue/Search/Favorites/History, Downloads and Settings remain open.

## M3U episode classification extraction — continuation 03

- Extracted M3U episode-title recognition from `MainM3uScope191.addM3UItem` into the singleton Kotlin/JVM Domain policy `M3uEpisodeClassifier191`.
- The Domain policy owns the legacy recognition precedence for `SxxExx`, `NxNN`, Arabic `الموسم N`, `Episode N`, and Arabic `الحلقة N`; it also owns trailing separator cleanup and fallback to the playlist group.
- The Android adapter now only applies the returned series/season identity to the existing catalogue records/folders. Playlist record mapping, folder IDs, catalogue insertion order, persistence, and playback behavior remain unchanged.
- Added six JUnit regression tests and `tools/verify_m3u_episode_classifier191.py`; the integrated static runner invokes the new guard.
- Verification in this increment: targeted Kotlin/JVM compilation PASS; standalone runtime harness PASS (7 cases); static boundary guard PASS (5 checks); project organization audit PASS (566 production files/resources); Playback player/surface owner guards PASS; Sources Data ports and M3U Data boundary guards PASS; Xtream workflow ports guard PASS.
- The new JUnit tests were not executed. The integrated static runner and selected long-running Stalker/Domain checks did not finish within the available execution window. No Gradle, Android, Robolectric, Lint, Release/R8, signing, or device tests are claimed.

## Downloads policy extraction — continuation 04

- Moved `OfflinePolicy148` from the Android feature package into `domain/.../offline/OfflinePolicy148.kt` (`com.rabie.tv2.domain.downloads`). The pure policy now has explicit Domain ownership rather than being an app-layer helper shared by DownloadManager orchestration and UI presentation.
- Updated the production preflight, download orchestration, library presentation, player presentation, and downloads UI callers to import the Domain policy. The Android HTTP probe remains in `OfflineDownloadPreflight148`; DownloadManager, storage, and UI responsibilities remain in their existing adapters.
- Moved the complete `OfflinePolicy148Test` regression suite into the Domain JVM test source set. Existing policy method names, validation rules, MIME/signature recognition, SHA-256 key generation, reserve-space calculation, and Arabic error messages were preserved.
- Expanded `verify_offline_feature_boundaries191.py` to enforce Domain ownership, production import migration, test ownership, and the existing DownloadManager/HTTP/persistence boundaries.
- Verification in this increment: offline feature boundary guard PASS (10 checks); targeted Kotlin/JVM compilation PASS; standalone runtime harness PASS (7 cases). No Gradle/JUnit or Android build was run.

## Continuation 05 — Offline Downloads lifecycle

- Added the pure Domain lifecycle model, status/failure vocabulary, progress snapshot, platform port, and generation-based operation owner.
- Replaced the Android-specific state payload with Domain snapshots through `OfflineDownloadManagerGateway148`.
- Wired the production enqueue, snapshot, and removal paths through `OfflineDownloadLifecycle191`; persistence occurs only while the operation token is still current.
- Updated offline library/player presentation to consume Domain states rather than Android DownloadManager constants.
- Added Domain lifecycle regression tests, Android adapter mapping contract tests, and expanded the offline architecture guard.
- Preserved the `offline148` preference namespace, `items` JSON schema, `pos_<id>` keys, destination path, package, namespace, application ID, and version identity.
- Explicit pause/resume remains outside this adapter because Android DownloadManager has no public per-request pause/resume API; system-managed resumption is preserved.

## Continuation 06 — Settings Kids Mode boundary

- Added `SettingsSnapshot191`, `SettingsRepository191`, and `SettingsFeatureSession191` to the Android-free Domain module.
- Added `SharedPreferencesSettingsRepository191` to Data and `SettingsFeatureAccess191` as the app composition bridge.
- Replaced direct Kids Mode preference access in Main bootstrap/settings dialog and Offline Library/Player with the new session/adapter path.
- Kept the legacy `app_settings` file, `kids_mode` key, false default, and unrelated preference values intact.
- Added Domain session tests, a Robolectric SharedPreferences adapter test, and `verify_settings_feature_boundary191.py`.
- Regenerated `docs/generated/PROJECT-FILES.tsv`.
- Static validation: Settings guard 12/12 PASS; Downloads guard 16/16 PASS; project inventory 570 production files/resources PASS.
- Not run: Gradle/JUnit, Robolectric, Android compile, Lint, Release/R8, APK signing, and device tests.
- Scope note: only Kids Mode has crossed the new Settings boundary. The rest of legacy Settings keys and owners remain to be extracted.

## Settings domain continuation 07

- Expanded the Settings Domain snapshot and repository port to typed legacy values (String, Boolean, Int, Long, Float, StringSet), independent key writes/removal, and change observation.
- Expanded the SharedPreferences Data adapter to preserve native types, update only requested keys, and register/unregister change listeners.
- Wired player data-saver/quality, aspect mode, background-name, cache-migration marker, and home background selection through the Settings boundary.
- Added Domain and adapter regression-test source for typed values, independent key updates, and observation lifecycle.
- Added `docs/REENGINEERING-SETTINGS-CONTINUATION-07.md` with namespace/key inventory and explicit remaining work.
- Verification: 15 Settings static boundary checks and project organization audit passed; targeted Domain and adapter JVM smoke harnesses passed. Gradle was blocked before startup by unavailable DNS for `services.gradle.org`; no Gradle/Robolectric/Android/Lint/Release/R8/device success is claimed.


## Settings session and cache/home-picks continuation 08

- Required input `RabieTV2-191-settings-domain-continuation-07.zip` was verified by exact size and SHA-256 and passed ZIP integrity validation before extraction.
- Expanded `SettingsSnapshot191` with typed value accessors and `SettingsFeatureSession191` with shared observation fan-out, external snapshot refresh, registration teardown, and close semantics.
- Routed smart-cache timestamp read/write/removal and home-picks StringSet plus `picks_str` mirror through the Settings typed boundary without renaming keys or changing stored types.
- Added Domain session observer/default/concurrent-write/closed-session tests and a Robolectric test source for external SharedPreferences observation through the Domain session.
- Settings boundary guard: 18/18 PASS; Offline guard: 16/16 PASS; playback player owner guard: 9/9 PASS; surface owner guard: 6/6 PASS; Sources Data ports guard PASS; project inventory PASS (570 production files/resources).
- `bash gradlew :domain:test --no-daemon` was attempted but blocked before Gradle startup by DNS failure resolving `services.gradle.org`; `kotlinc` is unavailable. No Gradle/JUnit/Robolectric/Android/Lint/Release/R8/APK/device success is claimed.
- This is an incremental Settings continuation, not completion of all Settings. Server selection, broader cache policy/metadata, playback progress, home state, DLNA remembered targets, and other feature-owned preferences remain to be migrated. Playback lifecycle and Failover independence also remain open.


## Settings server-selection storage continuation 09

- Routed `active_server` reads/writes/removal through the typed Settings boundary while preserving the `servers` namespace and String value.
- Routed `assigned_ids` reads/writes through the typed Settings boundary while preserving the `app_settings` namespace and CSV String representation.
- Production wiring covers Main bootstrap, server activation/deletion, account/cloud server handling, failover assignment, and catalogue refresh.
- Added Robolectric test source proving the two keys remain in their original distinct preference namespaces.
- This is not completion of Settings: remaining cache policy/metadata, playback progress, home UI, DLNA target and other feature-owned preference families remain open.

## Continuation 10 — Settings DLNA and playback-resume wiring

- Routed DLNA remembered-target persistence through `SettingsFeatureAccess191` without changing legacy keys, namespace, types, or defaults.
- Routed main playback resume-position reads/writes and catalogue resume projections through typed Settings access, retaining Long values and existing `pos_` keys.
- Added Robolectric compatibility test source and expanded Settings architecture guard to 24 checks.
- Integrated static runner passed 36 Python guards and project inventory checks. No Gradle/Android/Robolectric/Lint/Release/R8 build is claimed.
- Direct Kotlin compiler validation of the pure Settings Domain file and an 8-thread/800-write smoke harness passed; Android modules remain uncompiled.


## Continuation 11 — Settings consumer wiring
- Routed Stalker episode resume reads and the remove-resume UI action through the typed Settings boundary.
- Preserved `app_settings`, `pos_` key derivation, Long storage and legacy defaults.
- Settings boundary guard now covers 26 checks; integrated Python architecture/audit suite passes 36 tools.
- Gradle/Android/Robolectric/Lint/Release/R8/device verification remains unexecuted.

## Continuation 12 — Playback command and lifecycle ownership foundation
- Added Android-free `PlaybackCommandOwner191` with generation tickets, Play/Pause/Stop/Switch states, multi-request cancellation registration, stale callback admission, background/foreground lifecycle transitions, and permanent close.
- Wired the per-screen Playback feature session, actual playback selection/start adapter, and Main pause/stop/resume/destroy lifecycle adapter to the owner. Existing Media3 execution and Mini/Full surface behavior remain in their current adapters.
- Added Domain JUnit test source and an 8-check architecture guard. Existing Playback session, player, surface, ports, and Settings boundary guards passed.
- Changed Domain sources compiled with `kotlinc`; standalone executable concurrency/cancellation harness passed 7 scenarios, including 64 simultaneous switches.
- Both baseline ZIP hashes and ZIP integrity were verified; version 11 retained as the source. Project organization audit passed with 571 production files/resources.
- Gradle was attempted but DNS prevented downloading Gradle 8.5. The aggregate static runner exceeded the execution window. JUnit, Android/Robolectric, Lint, Release/R8, signing and device tests were not run.
- This is not full Playback independence: actual provider requests still need registration with the new owner, Media3 command/recovery effects remain adapter-owned, and Failover is not yet bound to the new contract.

## Continuation 23 — request-scoped protocol cancellation

- Added `CancellableTextRequestTransport` and exact Volley request cancellation handles.
- Xtream/Stalker leases now own their physical request cancellation resources and retire them on completion/source switch.
- Preserved sibling concurrency, provider request configuration, existing cancellation order, and M3U's dedicated request owner.
- Added regression tests, a dedicated source guard, and `docs/PROTOCOL-REQUEST-CANCELLATION-CONTINUATION-23.md`.
- Targeted Kotlin/Java compilation and a 128-request JVM concurrency/cancellation harness passed. No Gradle/Android/device verification is claimed.

## 2026-12-15 — continuation 24: M3U catalogue assembly Domain ownership

- Extracted M3U catalogue projection from `MainM3u` into `M3uCatalogueAssembler191` in Domain.
- Preserved the shared mutable catalogue store, folder identity conventions, episode classification, category buckets, and injected kids/adult filtering.
- Added focused Domain regression coverage and architecture wiring guard. See `docs/M3U-CATALOGUE-ASSEMBLER-CONTINUATION-24.md`.

## Continuation 25 — M3U import use case

- Introduced `M3uCatalogueImport191` to own parser-to-domain-record mapping and catalogue assembly orchestration.
- Replaced inline import orchestration in `MainM3u.parseReader135` with the Domain use case.
- Added focused tests for metadata/order/category preservation and partial import semantics.

## Continuation 26 — M3U remote download runner

- Extracted the remote M3U download/request lifecycle into the Android-free Domain runner `M3uRemoteDownloadRunner191`.
- Rewired the production `MainM3u.fetchM3U` path to use injected worker and callback dispatchers while preserving source/request ownership and screen effects.
- Added tests for success transfer, stale temporary-file cleanup, and failure completion; added `tools/verify_m3u_remote_runner191.py`.
- Targeted Kotlin compilation, executable JVM lifecycle harness, and the 7-check architecture guard passed. Full Android/Gradle and device verification remains outstanding.

## Continuation 27 — Xtream login coordinator

- Extracted Xtream's ordered preflight and `get_user_info` login transition into Domain `XtreamLoginCoordinator191`.
- Rewired the production screen entry point while retaining Android UI effects, the existing request transport, source lease, and failover behavior.
- Added focused regression tests and `tools/verify_xtream_login_coordinator191.py`; targeted Kotlin compilation, JVM harness, and 7-check guard passed. Full Android/Gradle/device verification remains outstanding.

## Continuation 28 — Xtream series-info coordinator

- Extracted the ordered single-series request/import/completion lifecycle into Android-free Domain `XtreamSeriesInfoCoordinator191`.
- Rewired the production series-detail entry point while retaining the existing HTTP request adapter, episode parser/data adapter, season folder identity, kids filtering, and UI effects.
- Added three regression test cases and `tools/verify_xtream_series_info_coordinator191.py`.
- Focused Kotlin compilation, executable JVM harness, 6-check production-wiring guard, and 580-file project organization audit passed. Gradle/Android/Robolectric/Lint/R8/signing/device validation remains outstanding.

## Continuation 29 — local M3U acquisition/import ownership

- Added Domain-only `M3uLocalReaderProvider191`, `M3uLocalImportCoordinator191`, and explicit imported/failed results. The coordinator now owns local reader acquisition, closure, parser/import sequencing, and exception-to-result conversion.
- Rewired `MainM3uScope191.readLocalM3U` to provide the Android `ContentResolver` reader and translate the Domain result into the existing refresh/mode/Arabic error effects. Existing URI handling, synchronous execution, shared catalogue identity, kids policy, parser semantics, and refresh success rule remain unchanged.
- Added `M3uLocalImportCoordinator191Test` for successful import, reader closure, missing stream, and provider failure, plus `verify_m3u_local_import_coordinator191.py` and integrated it into the static verification runner.
- Verification: full Domain Kotlin production compilation PASS; executable JVM harness PASS (`import, reader-close, null-stream, provider-failure`); local import guard PASS (7/7); project organization audit PASS (581 production files/resources assigned, no unknown owners).
- Not run: Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, Release/R8, APK/signing, or physical-device tests. Local M3U is now extracted as a vertical slice; broader Catalogue/Search/Favorites/History, Settings/Downloads, Stalker end-to-end, Playback/Failover, and Cast/DLNA integration remain open.


## Continuation 30 — Stalker bootstrap lifecycle ownership

- Added Android-free `StalkerBootstrapCoordinator191` to own the legacy handshake → profile fallback → settings request sequence, retry scheduling, timeouts, token admission, and stale-source checks.
- Rewired `MainStalkerSessionScope191.performHandshake` to supply the existing Volley transport, current source activation lease, session token mutation, reconnect/content completion, and existing failover/UI effects.
- Preserved the 191 endpoint candidate order, 5-second handshake timeout, 300-second profile/settings timeout, 500 ms retry delay, profile fallback behavior, and `get_settings` completion semantics.
- Added four Domain regression test cases and `tools/verify_stalker_bootstrap_coordinator191.py`.
- Verification: focused Kotlin compilation PASS; executable JVM harness PASS (request sequence, timeout policy, stale-response rejection, retry retirement); new architecture guard PASS (7/7).
- Not run: Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, Release/R8, APK/signing, or physical-device tests. Stalker catalogue paging/content parsing, credential refresh integration and broader feature independence remain open.

## Continuation 31 — Stalker series request candidates

Wired the existing Domain `StalkerRequestCandidates` into production series-tree and episode-fetch paths. Kept Android URI encoding injected and preserved candidate order, season fallback, data parsing, kids filtering, and UI effects. Added a production-wiring architecture guard. Full Domain Kotlin compilation, executable request-candidate harness, guard, and project audit passed. Android/Gradle and device validation remain outstanding.

## Continuation 42 — Stalker candidate traversal ownership

Moved sequential ordered-endpoint fallback for Stalker series-tree and episode-candidate loading into Android-free Domain `StalkerCandidateTraversal191`; both production Data repositories now delegate to it. The traversal guards duplicate transport callbacks, terminal completion, candidate advancement and source invalidation. Focused Kotlin compilation and an executable six-assertion JVM harness passed; the production wiring verifier passed 8/8; the Stalker session/content guards and project organization audit passed (584 files/resources assigned). Full Domain compilation timed out; Gradle/Android/Robolectric/Lint/R8/release/signing/device checks remain unrun. This is not completion of comprehensive reengineering.

## Continuation 43 — Stalker synchronous transport failure boundary
- Updated `StalkerCandidateTraversal191` so a request-submission exception before callback consumption advances to the next candidate exactly once, subject to current-source and terminal checks.
- Preserved exception propagation after callback consumption; response/completion callback failures are not silently converted into transport fallback.
- Added regression tests for both cases and expanded the static verifier.

## Continuation 48 — Search multi-source ownership

- Added connection/stream cancellation ownership and per-provider cancellation to `CrossSourceSearch191`, with incremental JSON object parsing and validity checks through streaming, scoring, and result admission.
- Wired the Xtream cross-source recovery lookup to Nova selection and source/lifecycle cancellation; snapshotted mutable source inputs before worker execution and guarded UI publication by generation and cancellation-owner identity.
- Added active-generation admission during `CatalogueSearch191` normal/voice traversal and guarded `MainSearch` state publication.
- Added focused cancellation, stale-generation, source-isolation, duplicate-pass, and catalogue-generation regressions. The empty remembered-server path now searches each provider only once.
- Verification: batch checkpoint PASS; 15 Search source/wiring checks PASS; full Domain and focused Search compilation PASS; Search test source type-check PASS using local API-compatible stubs; live local-HTTP cancellation harness PASS; catalogue harness PASS (3 assertions).
- Gradle 8.5 could not be downloaded because `services.gradle.org` DNS/network was unavailable. Gradle/JUnit, Android, Robolectric, Lint, R8, APK/signing and device checks are not claimed.

## Continuation 49 — Playback transport cancellation registration lifetime

- Added uniquely identified, idempotently closeable cancellation registrations to `PlaybackCommandOwner191`, allowing completed requests to unregister without waiting for a future playback generation.
- Preserved the existing Boolean registration API for generation-lifetime callers and retained callback invocation outside the owner monitor.
- Wired the Stalker episode `create_link` Volley request to unregister its cancellation handle on both success and error; stale registration is rejected before enqueue.
- Added three Domain regressions for completion cleanup, active-request invalidation, and stale registration rejection.
- Verification: Playback command guard 12/12; feature-session guard 4/4; recovery wiring 13/13; failover ownership 12/12; player ownership 9/9; package identity guard 7/7; batch checkpoint completed; full Domain production Kotlin compilation PASS; focused test-source compile and local execution of all 13 test methods PASS using an assertion-compatible JUnit stub; standalone cancellation harness PASS (6 assertions).
- The local stub harness is not the Gradle/JUnit runner. Gradle/JUnit, Android app compilation, Robolectric, Lint, R8, APK/signing and device tests remain unrun.

## Continuation 54 — Playback Recovery / Reconnect Ownership

- Injected the screen-scoped `PlaybackCommandOwner191` into `NovaRecoveryAdapter191Scope191`.
- Guarded delayed HTTP 429/403 retry, 3-second reconnect, and Stalker link-failure renewal callbacks with Playback generation, ACTIVE state, Nova sequence, channel identity, and source activation ownership.
- Added domain `RecoveryAttemptOwner191` so a stale recovery attempt cannot clear a newer attempt's busy flag.
- Added regression tests for stale-attempt completion and concurrent monotonic attempt ownership.
- Added the new domain source to `docs/generated/PROJECT-FILES.tsv` and the recovery ownership verifier to the batch checkpoint.
- Static checkpoint and standalone domain compile/smoke checks passed. Gradle/JUnit execution remains blocked because the wrapper distribution could not be downloaded in this network-isolated environment.

## Continuation 55 — Nova watchdog callback generation ownership

- Added a watchdog-specific `RecoveryAttemptOwner191` to `MainNovaSession191`; it is separate from the delayed reconnect attempt owner so stopping/re-arming the watchdog cannot interfere with an in-flight reconnect.
- Each `novaArmGuard9()` run captures a token and checks it before any watchdog work or rescheduling. `novaStopGuard9()` advances the token as well as clearing the compatibility Boolean, invalidating already-dispatched callbacks from the prior watchdog lifecycle.
- Added `stoppedAndRearmedWatchdogRejectsPreviouslyDispatchedCallback` and expanded the Nova recovery source guard to 12 checks.
- Validation: Nova recovery ownership guard PASS (12/12); cumulative checkpoint scripts executed; package/identity guard PASS; organization audit PASS (586 production files/resources); full Domain Kotlin production compilation PASS with existing warnings.
- `:app:testDebugUnitTest` was attempted and remains BLOCKED before Gradle configuration because the Gradle 8.5 wrapper download cannot resolve `services.gradle.org` (`UnknownHostException`). Android compilation, JUnit execution, Robolectric, Lint, R8, Release/signing and device tests remain unverified.

## Continuation 58 — Failover readiness atomic delivery

- Closed the check-then-act window between readiness validity checks and failover side effects.
- `FailoverReadinessPoller` now commits readiness/timeout effects through an injected atomic delivery gate and serializes explicit cancellation against that delivery.
- Wired the production gate to the exact playback failover lease, with source activation validity checked inside the lease-protected delivery.
- Preserved the existing poll cadence, thresholds, replay behavior, and failover progression.
- Added an atomic stale-delivery regression and executable JVM harness. Focused poller tests: 17/17; full Domain Kotlin compilation: PASS; Failover cancellation guard: 9/9; Playback/Failover ownership guard: 12/12; package identity guard: 7/7; organization audit: 586 production files/resources assigned.
- Gradle app tests remain blocked before startup by `UnknownHostException: services.gradle.org`; Android/Robolectric/Lint/R8/Release/device checks remain unverified. See `docs/FAILOVER-ATOMIC-READINESS-DELIVERY-CONTINUATION-58.md`.

## Continuation 60 — atomic Xtream/Stalker response delivery

- Closed the check-then-deliver race in the shared `SourceRequestCoordinator191.RequestLease`: response callbacks now execute through `deliverIfCurrent`, serialized by the same shared protocol gate that advances the session generation.
- Updated Xtream success/error delivery and Stalker transport success/error delivery to use the atomic gate; each lease is retired before invoking the consumer callback so callback exceptions cannot retain cancellation ownership.
- Updated global source invalidation to advance all generations while holding the shared protocol delivery/capture gate, then retire/cancel the captured protocol requests outside that gate. One shared gate avoids cross-protocol lock-order deadlocks if a response callback re-enters source invalidation. M3U, Playback, Cast, DLNA and catalogue generations retain their previous global invalidation behavior.
- Corrected the stale M3U registration regression to assert that a rejected stale physical resource is actively cancelled, rather than asserting that its cancellation callback must never run.
- Added regressions for delivery-vs-invalidation serialization and rejection of a stale response after protocol replacement.
- Verification: full Domain Kotlin production compile PASS; all Domain Java production sources compile PASS; all 16 `SourceRequestCoordinator191Test` methods executed and passed using a local assertion-compatible JUnit runner (not Gradle/JUnit discovery); protocol request completion guard PASS (12/12); cumulative batch checkpoint PASS (including 586-file project organization audit, package identity, Playback/Failover/Recovery, Catalogue, Settings, Downloads, Stalker, DLNA, Cast and Search guards).
- Not run: Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, R8, Release/APK/signing, Cast/DLNA receiver integration, or physical Android/TV tests. The batch checkpoint is a static/source verification suite, not a full application build.
- This is a focused source-ownership hardening increment. Comprehensive reengineering remains incomplete.


## Continuation 61 — atomic Recovery callback delivery and source-scoped watchdog

The two delayed live recovery callbacks (the 1.1s duplicate-error retry and 2s source reprepare) now execute through `PlaybackRecovery191.deliverIfCurrent`, holding the playback-generation and recovery-attempt ownership gate through the callback side effect. This removes the previous split validity-check/action window. The watchdog recovery key now includes the active source server ID as well as channel identity, so failover does not inherit another server's cooldown or rescue count. Existing delay values, watchdog cadence, error checks and channel identity checks remain unchanged. Added a source-switch regression test and a dedicated static guard, and updated the existing recovery wiring guard to enforce atomic callback delivery. Verification: new guard 6/6; recovery wiring 14/14; Playback command ownership 12; Playback/Failover ownership 12/12; Nova recovery ownership 12; feature session 4; player owner 9; surface owner 6; Sources/Playback isolation PASS; project inventory 586 files/resources PASS; package identity 7/7; cumulative batch checkpoint PASS (Catalogue, Settings, Downloads, Stalker, DLNA, Cast, search and protocol guards); full Domain Kotlin (101 files) and Java (4 files) compilation PASS. Gradle/JUnit, Android, Robolectric, Lint, R8/Release, signing, DLNA/Cast integration and device tests remain unrun. This is an incremental recovery hardening step, not completion of the full architecture scope.

## Continuation 64 — atomic Nova recovery retry dispatch

- Closed the final check-then-dispatch gap in the delayed 3-second Nova reconnect: `finishIfCurrent` now encloses both busy-state release and the Playback-generation/Nova-selection/channel identity check plus asynchronous `novaFetchLink9` dispatch.
- A selection/stop invalidation that wins the recovery-attempt gate prevents the stale callback from starting a new link request. Existing delay, retry order, reconnect policy and UI/player behavior are unchanged.
- Added a production source guard for atomic retry dispatch.
- Verification: Nova recovery ownership 16 checks; Playback Recovery Delivery 6/6; Playback Recovery Wiring 14; Playback Command Owner 12; Playback/Failover ownership 12/12; cumulative batch checkpoint completed; full Domain Kotlin production compilation PASS with existing warnings.
- Gradle/JUnit, Android, Robolectric, Lint, R8/Release, signing, receiver integration and device tests remain unrun. Comprehensive reengineering remains incomplete. See `docs/NOVA-RECOVERY-ATOMIC-RETRY-DISPATCH-CONTINUATION-64.md`.

## Continuation 65 — Stalker bootstrap/reconnect attempt ownership

- Added a domain-owned monotonic `StalkerSessionAttemptOwner191` ticket so a replacement Stalker handshake revokes delayed retries and response callbacks from the prior attempt even when the active server is unchanged.
- Wired each production `performHandshake` to a fresh ticket composed with the existing source activation lease. Global source cancellation invalidates the attempt owner alongside the existing protocol request owner and Volley queue cancellation.
- Kept physical Volley cancellation in `SourceRequestCoordinator191`; the new owner supplements it with logical bootstrap-sequence identity. Existing endpoints, headers, timeout/retry policy and reconnect behavior are unchanged.
- Added four JVM regression tests and a dedicated 10-check source guard, included in the cumulative checkpoint. Project organization audit assigned 587 production files/resources; full Domain Kotlin and Java production compilation passed.
- JUnit/Gradle execution, Android compilation, Robolectric, Lint, R8/Release, signing, receiver integration and device testing remain unrun. Comprehensive architecture work remains incomplete.

## Continuation 66 — Stalker content-generation response ownership

- Carried the Stalker content-generation lease from `fetchStalkerContent` into the genre, live-channel, movie-category, and series-category request adapters.
- Category decoders receive the validity lease during iteration; live-channel decoding composes content validity with the active-source lease and rechecks validity at per-item admission and immediately before shared catalogue writes. Stale error completion is rejected.
- Preserved reconnect top-up behavior through default-validity overloads; request URLs, timeout/header behavior, parsing, lane order, and UI policy remain unchanged.
- Added a regression for a content-generation replacement while a request is in flight, a focused 9-check production wiring guard, and integrated the guard into the cumulative batch checkpoint.
- Validation: focused Stalker content delivery guard 9/9; session attempt guard 12/12; session replacement guard PASS; workflow port guard 21/21; bootstrap coordinator guard PASS. Full batch checkpoint and full Domain compilation are run below only if their outputs are recorded in this continuation.
- Android/Gradle/JUnit/Robolectric/Lint/R8/Release/APK/signing/device and DLNA/Cast receiver checks are not claimed. Comprehensive architecture remains incomplete.

## Continuation 67 — Stalker reconnect top-up generation ownership

- Added `StalkerReconnectTopUp.topUpOwned191`, retaining the existing parallel movie/series top-up behavior while guarding cache clearing, request launches, and late completion publication with a current-generation lease.
- Production `finishStalkerReconnect` now issues a fresh Stalker content ticket composed with the active-source lease and passes it into both category loaders and UI publication. Starting a reconnect top-up retires older content-generation work even on the same server.
- Added three JUnit regressions for stale launch suppression, late callback suppression, and preservation of both current parallel requests; standalone Kotlin harness passed 6 assertions.
- Verification: Stalker content delivery guard 11/11; content-generation guard PASS; session-attempt guard 12/12; session replacement PASS; workflow ports 21/21; cumulative batch checkpoint PASS (587 production files/resources assigned); full Domain Kotlin production compilation PASS with existing warnings.
- Gradle/JUnit discovery, Android, Robolectric, Lint, R8/Release/APK/signing, receiver integration and device tests remain unrun. Comprehensive architecture remains incomplete. See `docs/STALKER-RECONNECT-TOPUP-OWNERSHIP-CONTINUATION-67.md`.

## Continuation 68 — Stalker reconnect policy extraction

- Extracted the 191 Stalker reconnect eligibility, force-refresh ordering, endpoint preparation handoff, session transition and legacy exception reset into the Android-free `StalkerReconnectCoordinator191` Domain policy.
- Wired the production `MainStalkerSession` reconnect path through the new coordinator and kept `StalkerSessionState191.reconnect191` only as a compatibility adapter delegating to that policy. Existing state keys, endpoint preparation, headers, reconnect flag behavior and handshake dispatch remain caller-owned.
- Added focused regression tests for non-Stalker rejection, active-session short-circuit, forced refresh ordering, reconnect-only short-circuit, missing endpoint and exception reset. Added the coordinator guard to the cumulative checkpoint and assigned the new production source in the project file manifest.
- Domain Kotlin production compilation with Kotlin 1.9.0/JVM 17: PASS (existing warnings only). Static reconnect extraction guard: 10/10 PASS; Stalker session attempt ownership: 12/12 PASS; Stalker content delivery ownership: 11/11 PASS.
- JUnit/Gradle and Android app compilation remain unrun; Android/Robolectric/Lint/R8/Release/APK/device validation are not claimed.

## Continuation 70 — One-shot terminal delivery for source protocol requests

- Hardened `SourceRequestCoordinator191.RequestLease.deliverIfCurrent` with an atomic terminal-delivery gate. Every Xtream/Stalker HTTP request lease now admits at most one terminal success/error callback, including duplicate and concurrent transport callbacks.
- Production Xtream and Stalker adapters already share this lease boundary, so the fix applies to both without changing URLs, retries, timeouts, headers, cache policy, parsing, or cancellation semantics.
- Added sequential duplicate, concurrent duplicate, and success-then-error regression tests; expanded the protocol completion verifier to 16 checks.
- Validation: protocol completion guard 16/16; Stalker bootstrap 8/8; reconnect 10/10; session-attempt 12/12; organization audit 588; all 102 Domain Kotlin and 5 Domain Java production sources compiled; standalone 32-thread runtime harness passed.
- Gradle/JUnit, Android app, Robolectric, Lint, R8/Release, APK signing, receiver integration and physical-device tests remain unrun. Full architecture scope remains incomplete. See `docs/PROTOCOL-REQUEST-ONE-SHOT-DELIVERY-CONTINUATION-70.md`.

## Continuation 71 — Xtream request lease retirement

- Closed two request-lease retention paths in the production Xtream adapter: stale success/error transport callbacks now retire the logical lease instead of being silently discarded while still active; synchronous fetch/transport setup exceptions retire the lease before propagation.
- Kept the shared one-shot terminal delivery gate and physical cancellation registration intact; no endpoint, header, timeout, cache, parsing, or UI behavior changed.
- Added `verify_xtream_request_retirement191.py` (8/8) and wired it into the cumulative checkpoint. Protocol terminal delivery guard remains 16/16; cumulative batch checkpoint passed with 588 production files/resources assigned.
- This increment has source-wiring verification only for the Android adapter. Gradle/JUnit, Android app compilation, Robolectric, Lint, R8/Release, APK signing, receiver integration and device tests remain unrun. Comprehensive reengineering remains incomplete. See `docs/XTREAM-REQUEST-RETIREMENT-CONTINUATION-71.md`.

## Continuation 72 — M3U remote worker and terminal callback hardening

- Continued from the exact version 71 archive (input SHA-256 verified). Hardened the existing production `M3uRemoteDownloadRunner191` against duplicate worker invocation, duplicate terminal callbacks, executor rejection, and callback-dispatch failure.
- Ensured failed callback dispatch releases request ownership and deletes an untransferred downloaded file. Duplicate delivery no longer deletes the file while the first accepted consumer may be parsing it.
- Corrected two stale source-wiring test assertions to match the real production `SourceRequestCoordinator191.beginM3uPlaylist` entry point.
- M3U guards passed: assembler 6/6, import 5/5, Data boundary PASS, episode classifier 5/5, local import coordinator 7/7, remote runner 7/7, source coordinator 8/8, source cancellation boundary 10/10. Android-free Kotlin runner compilation and standalone concurrency/failure harness passed.
- Gradle/JUnit could not run because Gradle 8.5 could not be downloaded (`UnknownHostException: services.gradle.org`). Android compilation, Robolectric, Lint, R8/Release, APK/signing and device tests remain unverified. Comprehensive reengineering remains incomplete. See `docs/M3U-REMOTE-DOWNLOAD-RUNNER-CONTINUATION-72.md`.
- Cumulative checkpoint `tools/verify_batch_checkpoint191.sh` completed with exit status 0 (588 production files/resources assigned; package identity and existing Playback, failover, Catalogue, Settings, Downloads, Stalker, DLNA/Cast, Search, protocol and Xtream guards rechecked). The broader integrated R5 script exceeded its 120-second execution window and is not claimed as complete.

## Continuation 73 — Xtream catalogue one-shot callback ownership

- Hardened production `XtreamCatalogueLoader` with a one-shot start gate and per-request atomic success/error terminal delivery.
- Duplicate category/entry callbacks can no longer repeat parsing, launch duplicate follow-up requests, or mark a lane ready more than once. Concurrent success/error delivery has one winner; synchronous request-dispatch exceptions enter the existing failure path once, while exceptions from an accepted callback consumer still propagate.
- Preserved the existing lane launch order, `liveFirst` sequencing, parsing, UI and cache effects.
- Added five Domain regression tests and an 11-check source/test guard. Kotlin 1.9.0 standalone production compilation and executable JVM harness passed. Existing Xtream request-retirement and workflow guards passed; cumulative batch checkpoint passed.
- Gradle/JUnit and all Android-specific validation remain unrun due to unavailable Gradle distribution/network. Comprehensive reengineering remains incomplete. See `docs/XTREAM-CATALOGUE-LOADER-OWNERSHIP-CONTINUATION-73.md`.

## Continuation 74 — Xtream series-info latest-request ownership

- Added a process-wide monotonic ticket to `XtreamSeriesInfoCoordinator191`, so selecting a newer series invalidates callbacks from older coordinator instances created by the production `MainXtreamScope191.fetchXtreamSeriesInfo` adapter.
- Added one atomic terminal gate per request shared by success and error. Duplicate and racing callbacks cannot import duplicate episodes or publish multiple completion/failure effects.
- Preserved the active-source lease, episode parsing, season-folder creation, kids-mode filtering, catalogue insertion, loading and rendering behavior. Synchronous dispatch failures enter the existing failure effect once; exceptions after an accepted callback remain propagated.
- Added six regression tests and a 10-check source/test guard to the cumulative checkpoint.
- Focused test compilation and six methods through a local assertion-compatible JUnit stub runner passed; full Domain Kotlin production compilation passed with existing warnings. Official Gradle/JUnit and Android-specific checks remain unrun. Comprehensive architecture remains incomplete. See `docs/XTREAM-SERIES-INFO-OWNERSHIP-CONTINUATION-74.md`.

## Continuation 75 — Xtream episode import failure ownership

- Removed broad exception swallowing from the production Xtream episode parser. Malformed response-level JSON and catalogue/storage callback failures now propagate to the series-info request owner instead of being misreported as a successful empty import.
- Isolated malformed individual episode entries, allowing later valid siblings to load while preserving missing-ID and non-array-season filtering.
- Routed episode import exceptions through the coordinator's existing one-shot failure effect; successful completion is not emitted after a failed import.
- Added regressions for malformed root JSON, malformed sibling recovery, storage callback failure, and coordinator failure-vs-completion behavior. Added an 11-check source/test verifier to the cumulative checkpoint.
- See `docs/XTREAM-EPISODE-IMPORT-FAILURE-CONTINUATION-75.md`.

## Continuation 76 — Stalker page one-shot callback ownership

- Hardened production `StalkerPageRepository.loadPage191` with one atomic terminal gate shared by success, error and synchronous dispatch failure.
- Duplicate page callbacks can no longer insert rows twice, repeat progress, decrement shared paging counters multiple times, or trigger repeated page pumping.
- Moved completion delivery outside the parsing catch so a consumer exception is propagated and never reclassified as a parse failure/retried completion.
- Preserved request URL, response envelope support, row mapping/insertion, kids filtering, page-boundary policy and existing screen-owned counters.
- Added regression coverage for duplicate success/late error, completion exceptions, and synchronous dispatch failure; added a 9-check verifier to the cumulative checkpoint.
- Kotlin production source compiled against isolated API-compatible stubs; cumulative static/source checkpoint passed. Gradle/JUnit could not run because Gradle 8.5 download failed with `UnknownHostException: services.gradle.org`; Android-specific checks remain unrun. Comprehensive reengineering remains incomplete. See `docs/STALKER-PAGE-CALLBACK-OWNERSHIP-CONTINUATION-76.md`.

## Continuation 77 — Stalker generic page request ownership

- Hardened the production `StalkerPageRepository.load` path (the generic movie/series page API, separate from the `loadPage191` adapter fixed in continuation 76) with a one-shot callback claim shared by success and error.
- Duplicate callbacks can no longer repeat parsing, insertion, progress, failure reporting or page completion.
- Added an independent terminal gate and guarded synchronous dispatch failure so accepted callbacks and completion-consumer exceptions are not retried.
- Preserved URL, metadata, mapping, filtering, insertion, page boundary and validity behavior.
- Added three regression tests and a 9-check verifier to the cumulative checkpoint. Kotlin 1.9.0 source compilation against isolated JSON stubs and actual Domain contracts passed; Android/Gradle tests remain outstanding.
- See `docs/STALKER-LEGACY-PAGE-OWNERSHIP-CONTINUATION-77.md`.

## Continuation 77 — Stalker content-stage callback ownership

- Hardened the production Domain `StalkerContentCoordinator` used by `MainStalkerSessionScope191.fetchStalkerContent`: every foreground genres/live/movies/series callback now has an atomic one-shot continuation, preventing duplicate downstream requests, pending-counter decrements, progress and terminal UI effects.
- Applied the same callback ownership to the silent delayed top-up chain and its movie/series stages while preserving the 1500 ms delay, post ordering, save behavior and source/content validity checks.
- Also hardened the generic `StalkerPageRepository.load` helper with separate callback and terminal gates; the current production adapter continues to use `loadPage191`.
- Added foreground/silent duplicate-stage tests and generic page callback regressions. `StalkerContentCoordinatorTest` passed 14 methods via a local assertion-compatible stub runner (not official Gradle/JUnit). Kotlin Data source compilation against isolated JSON stubs and actual Domain contracts passed. The cumulative static checkpoint passed.
- See `docs/STALKER-CONTENT-STAGE-OWNERSHIP-CONTINUATION-77.md`.

## Continuation 78 — Stalker category request terminal ownership

- Routed live genres, movie categories, and series categories through one production helper with a per-request atomic terminal gate.
- Success claims ownership before decoding; duplicate success/error callbacks cannot repeat category decoding or completion. Synchronous dispatch failure shares the same terminal claim, while exceptions escaping an already accepted callback are propagated rather than retried.
- Preserved source-validity checks, category destination maps, response decoding, and request URL construction.
- Added a 14-check source-contract verifier to the cumulative static checkpoint. Android/Gradle integration remains unverified.
- See `docs/STALKER-CATEGORY-CALLBACK-OWNERSHIP-CONTINUATION-78.md`.

## Continuation 79 — Stalker live-group refresh callback ownership

- Added a reusable Domain atomic callback owner and wired it into the production live-group refresh path.
- Every handshake/profile/settings wire request now has one success/error/dispatch-failure winner; the overall refresh has a separate one-shot `done(true|false)` terminal gate.
- Preserved source validity, existing request URLs/timeouts, token/header mutations, retry and delay policy, and catalogue rendering behavior.
- Added three regression tests for duplicate claims, concurrent success/error races, and independent request owners, plus a 12-check focused verifier in the cumulative checkpoint.
- Official Gradle/JUnit, Android/Robolectric, Lint, R8/Release, APK/signing, receiver and device checks remain outstanding unless separately reported. Comprehensive reengineering remains incomplete.
- Verification detail: full Domain Kotlin/JVM 17 compilation and standalone concurrent runtime harness passed; project audit assigned 589 files/resources; focused verifier 12/12. The full cumulative script exceeded the execution time limit during later Xtream checks and is not claimed as a complete pass.

## Continuation 80 — Stalker live-group refresh generation ownership

- Added a binding-scoped Domain generation lease for live-group credential refreshes. A newer refresh now retires the previous handshake/profile/settings chain, including late token updates and delayed retry actions.
- Wired generation validity into all refresh-side effects and the session coordinator while retaining the existing source-validity predicate and one-shot per-request/overall callback owners.
- Added three regression tests (overlap, invalidation, independent owners) and a 16-check source-contract verifier to the cumulative checkpoint.
- See `docs/STALKER-LIVE-GROUP-REFRESH-GENERATION-CONTINUATION-80.md`. Official Gradle/JUnit and Android/device validation remain outstanding; comprehensive reengineering remains incomplete.

- Validation note: Domain Kotlin/JVM compilation and the three new ownership tests via a local assertion-compatible stub runner passed; the focused 16-check verifier passed. A subsequent full cumulative batch run exceeded the execution time limit, and Gradle 8.5 download failed with `UnknownHostException`, so Android compilation and official Gradle/JUnit are not claimed.

## Continuation 81 — Stalker live catalogue terminal ownership

- Added one production terminal owner to the all-live-channel `get_all_channels` fetch. Duplicate success/error callbacks cannot decode and insert the same full catalogue more than once or complete the bootstrap more than once.
- Success, error and synchronous dispatch failure share one atomic claim. Accepted success retains the existing `finally` completion behavior; exceptions from accepted callbacks are propagated rather than replayed as transport failures.
- Preserved URL, request tag, timeout/retry, source validity, kids filtering, channel mapping and synchronized catalogue insertion.
- Added a 10-check source-contract verifier to the cumulative checkpoint. This is not a substitute for official Android/Gradle integration tests; comprehensive reengineering remains incomplete.
- See `docs/STALKER-LIVE-CATALOGUE-TERMINAL-OWNERSHIP-CONTINUATION-81.md`.

## 82 — Stalker live catalogue terminal lifecycle → Domain
Added `domain/.../StalkerLiveCatalogueLoad191.java` and its JUnit test; `fetchStalkerLive` delegates to it. Behaviour preserved (kids filter, source-guarded insertion, single completion). Verification limits are listed in REENGINEERING-PROGRESS-191.md.

## 83 — Movies/Series page lifecycle unified; tooling corrections
Added `StalkerCategoryKind191`; one shared page-request lifecycle for Movies and Series; fixed two verifiers that were stale since before v81 and wired one into the checkpoint.


## Continuation 84
- Fixed missing `import android.net.Uri` in `feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerCatalogue.kt`.
- Added `domain/src/main/java/com/rabie/tv2/domain/sources/StalkerCategoryLoad191.java` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerCategoryLoad191Test.kt`.
- Updated `MainStalkerCatalogue.loadStalkerCategories191` to bind `sourceActivationLease` and delegate terminal lifecycle to `StalkerCategoryLoad191.run`.
- Updated `tools/verify_stalker_category_callback_ownership191.py` (15/15 checks pass).


## Continuation 85
- Added `domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaEndpointPolicy191.java` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaEndpointPolicy191Test.kt`.
- Delegated `DlnaEndpoint162.java` to `DlnaEndpointPolicy191` and removed unused cross-feature imports.
- Added `tools/verify_dlna_endpoint_domain191.py`.

## Continuation 86
- Added `domain/src/main/java/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191.java` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191Test.kt`.
- Delegated `LiveCastSource159.java` to `LiveCastSourcePolicy191` and removed unused `features.main.runtime.*` import.
- Added `tools/verify_cast_source_domain191.py`.


## Continuation 87
- Added `domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaSoapPolicy191.java` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaSoapPolicy191Test.kt`.
- Delegated `DlnaSoap163.java` to `DlnaSoapPolicy191` and removed unused `core.storage.*` and `domain.sources.*` imports.
- Added `tools/verify_dlna_soap_domain191.py`.

## Continuation 88
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflinePreflightPolicy191.kt` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/downloads/OfflinePreflightPolicy191Test.kt`.
- Delegated `OfflineDownloadPreflight148.kt` header sanitization and content-length resolution to `OfflinePreflightPolicy191`.
- Added `tools/verify_offline_preflight_domain191.py`.


## Continuation 89
- Added `domain/src/main/java/com/rabie/tv2/domain/cast/CastSwitchPolicy191.java` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/cast/CastSwitchPolicy191Test.kt`.
- Delegated `CastSwitch167.java` to `CastSwitchPolicy191` and removed unused `features.main.runtime.*` import.
- Added `tools/verify_cast_switch_domain191.py`.

## Continuation 90
- Added `domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaControlPolicy191.java` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaControlPolicy191Test.kt`.
- Delegated `DlnaControl161.java` fault/exception classification to `DlnaControlPolicy191` and removed unused cross-layer imports.
- Added `tools/verify_dlna_control_domain191.py`.


## Continuation 91
- Added `domain/src/main/java/com/rabie/tv2/domain/dlna/MovieXmlPolicy191.java` and `tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/MovieXmlPolicy191Test.kt`.
- Delegated `MovieXml174.java` and `MovieRelay174.java` (`features`, `contentType`, `mime`, `extension`) to `MovieXmlPolicy191`.
- Added `tools/verify_dlna_movie_xml_domain191.py`.


## Continuation 92
- Added `canHandoff` to `domain/src/main/java/com/rabie/tv2/domain/cast/LiveCastSourcePolicy191.java` and `LiveCastSourcePolicy191Test.kt`.
- Delegated `LiveCastHandoff160.java` to `LiveCastSourcePolicy191.canHandoff` and removed unused `features.main.runtime.*` and `domain.account.*` imports.
- Added `tools/verify_cast_handoff_domain191.py`.


## Continuation 93
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaMediaRedirectPolicy191.kt` and `DlnaMediaRedirectPolicy191Test.kt`.
- Delegated `DlnaMediaHttp191.kt` redirect/hop/TLS-downgrade checks to `DlnaMediaRedirectPolicy191`.
- Added `tools/verify_dlna_media_redirect_domain191.py`.


## Continuation 94
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaDiscoveryPolicy191.kt` and `DlnaDiscoveryPolicy191Test.kt`.
- Delegated `DlnaDiscovery191.kt` SSDP request/location/XML parsing helpers to `DlnaDiscoveryPolicy191`.
- Added `tools/verify_dlna_discovery_domain191.py`.


## Continuation 95
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/favorites/HomePicksPolicy191.kt` and `HomePicksPolicy191Test.kt`.
- Delegated `HomePicksPreferences191.kt` to `HomePicksPolicy191` and removed unused `features.main.runtime.*` import.
- Added `tools/verify_home_picks_domain191.py`.


## Continuation 96
- Added `domain/src/main/java/com/rabie/tv2/domain/dlna/DlnaRelayHeaderPolicy191.java` and `DlnaRelayHeaderPolicy191Test.kt`.
- Delegated `DlnaRelay163.java` origin/header policy to `DlnaRelayHeaderPolicy191` and removed 5 unused cross-layer imports.
- Added `tools/verify_dlna_relay_header_domain191.py`.


## Continuation 97
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/cast/LiveCastUrlPlanner191.kt` and `LiveCastUrlPlanner191Test.kt`.
- Delegated `LiveCast142.kt` to `LiveCastUrlPlanner191` and removed 4 unused cross-layer imports.
- Added `tools/verify_cast_url_planner_domain191.py`.

## Continuation 98
- Delegated `MovieRelay172.java` `mime`/`extension` to `MovieXmlPolicy191` and removed 5 unused cross-layer imports.
- Added `tools/verify_dlna_movie_relay172_domain191.py`.


## Continuation 99
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaHlsPlaylistPolicy191.kt` and `DlnaHlsPlaylistPolicy191Test.kt`.
- Delegated `DlnaLiveStream191.kt` HLS playlist/segment parsing to `DlnaHlsPlaylistPolicy191` and removed unused `presentation.adapters.*` import.
- Added `tools/verify_dlna_hls_playlist_domain191.py`.


## Continuation 100
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaSendPolicy191.kt` and `DlnaSendPolicy191Test.kt`.
- Delegated `DlnaSend191.kt` fallback candidate ordering and SOAP/DIDL envelope construction to `DlnaSendPolicy191`.
- Added `tools/verify_dlna_send_policy_domain191.py`.


## Continuation 101
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflinePlaybackFormat191.kt` and `OfflinePlaybackFormat191Test.kt`.
- Delegated `OfflinePlayerPresentation191.kt` time formatting and seek progress to `OfflinePlaybackFormat191` and removed unused `features.main.runtime.*` import.
- Added `tools/verify_offline_playback_format_domain191.py`.


## Continuation 102
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/downloads/OfflineLibraryStatusFormatter191.kt` and `OfflineLibraryStatusFormatter191Test.kt`.
- Delegated `OfflineLibraryPresentation191.kt` download status formatting and progress percentage calculation to `OfflineLibraryStatusFormatter191` and removed unused `features.main.runtime.*` import.
- Added `tools/verify_offline_library_status_domain191.py`.


## Continuation 103
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/updates/UpdatePolicy191.kt` and `UpdatePolicy191Test.kt`.
- Delegated `HomeActivityUpdates.kt` and `LoginActivityUpdates.kt` update policy checks, dialog formatting, Base64 part cleaning, progress calculation, and APK version gating to `UpdatePolicy191`, removing unused `features.sources.m3u.*` / `core.memory.*` imports.
- Added `tools/verify_updates_policy_domain191.py`.


## Continuation 104
- Added `domain/src/main/kotlin/com/rabie/tv2/domain/guide/MatchRowFormatter191.kt` and `MatchRowFormatter191Test.kt`.
- Delegated `PremiumMatchRow152.kt` team splitting and accessibility content description to `MatchRowFormatter191`, added explicit `import com.rabie.tv2.R`, and removed unused `features.main.runtime.*` and `core.storage.*` imports.
- Added `tools/verify_match_row_domain191.py`.


## Continuation 105
- Cleaned unused Android/Media3/Volley/Cast/`MainActivity`/`core.storage` imports from `MainUtils.kt`.
- Added `docs/ARCHITECTURE-STATUS-191.md` with exact verified module, test, verifier, and cross-feature coupling counts.


## Continuation 106
- Removed 654 unused explicit (non-wildcard) imports across 57 files in `app/src/main/java/com/rabie/tv2`.
- Kept all wildcard imports untouched to avoid blind compile breaks without `kotlinc`.
- All 93/93 `tools/verify_*.py` guards and `tools/audit_project.py` passed.


## Continuation 107
- Added `tools/analyze_main_imports191.py` static symbol analyzer for `features.main.*` imports.
- Removed 5 zero-match wildcard imports (`CastOptionsProvider.kt`, `MainPlayerAspect191.kt`, `MainPlayerMedia191.kt`, `MainPlayerResume191.kt`, `MainServerManagementUi191.kt`).
- Remaining `features/* -> features.main` imports reduced from 207 to 202.
