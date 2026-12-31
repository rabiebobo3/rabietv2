# RabieTV2 191 — source refactoring progress

## Scope of this archive
This archive contains the full project source plus incremental source-only architecture passes. It is not represented as a completed comprehensive reengineering.

## Earlier production changes retained
- Removed stale direct `MainActivity` imports from Sources and Playback implementation files.
- Removed additional unused imports from Playback player/recovery files.
- Removed unused cross-feature imports from screen-scoped session owners.
- Added architecture guards for feature session ownership, Sources/Playback activity isolation, Stalker live-group boundaries, failover probe boundaries, and source request ownership.
- `SourceFeatureSession191` owns `ServerScreenResources191` and `HttpServerReachabilityProbe191`; screen teardown closes the source session.
- The live failover reachability contract resides in Domain, with its HTTP adapter owned by Sources rather than Playback.

## 2026-12-15 production changes
- Removed stale feature/UI imports from `DlnaDiscovery191`; low-level SSDP and description discovery now has no Android, presentation, or feature-to-feature imports.
- Removed stale Main/runtime, diagnostics wildcard, and account wildcard imports from `CastSessionOwner191`; SDK listener lifecycle remains delegated to the Domain `SessionLifecycle191` contract.
- Added `tools/verify_receiver_transport_isolation191.py` and included it in the standard static verification sweep.
- See `docs/REENGINEERING-EXECUTION-2026-12-15.md` for exact changes and verification limits.

## Verification history / current pass
- Project organization audit currently passes: 542 production files/resources assigned; no unknown source owners.
- Dependency graph currently passes: 403 files, 452 symbols, 91 edges, 0 ambiguous edges.
- All 22 `tools/verify_*191.py` guards passed individually in the latest pass.
- Standalone Kotlin compilation of `DlnaDiscovery191.kt` passed with JVM target 17; one Java URL constructor deprecation warning remains.
- The complete integrated shell runner, Android/Gradle compilation, Robolectric, Lint, Release/R8, APK, and physical-device tests are not claimed as completed.

## Work still outstanding — do not treat this as complete
- Playback still has substantial direct coupling to Main and Sources; the latest lexical inventory reports 60 `features.main` and 26 `features.sources` imports from Playback.
- M3U, Xtream, and Stalker workflows still need deeper separation from Main, Catalogue, and Android UI.
- Cast and DLNA low-level lifecycle/transport boundaries have improved, but screen workflows and proxy/service paths retain dependencies on Main, Sources, and Playback. Real receiver integration remains untested.
- Catalogue, search, favorites, downloads, and settings still need staged extraction of use cases, state ownership, and persistence boundaries.
- `MainScreenComposition191` remains 229 lines with 54 binding providers and needs further staged graph extraction.

## Compatibility invariants
`namespace` / `applicationId` remain `com.rabie.tv2`; `versionCode` remains `191`; `versionName` remains `10.9-mac148-complete-191`. Existing behavior and persistence formats were not intentionally redesigned in these narrow passes. No Gradle or APK build was run.

## Additional continuation work — cloud server CSV boundary

- Extracted cloud-server CSV decoding from `MainServers.kt` into the Android-free `CloudServerCsvParser191` component.
- The parser now owns record/field tokenization, escaped quotes, quoted commas, CRLF, multiline quoted fields, BOM handling, and malformed/blank row filtering.
- `MainServersScope191.parseCsvAndDisplayCloud` now owns only app-specific type mapping and Android view creation/activation; it delegates raw CSV decoding to the pure parser.
- Added JVM unit coverage for quoted commas/quotes, multiline fields, CRLF, BOM, header-only input, malformed rows, and optional MAC values.
- Added `verify_cloud_server_csv_boundary191.py` to prevent Android/UI dependencies from leaking back into the parser.
- Verification performed in this continuation: standalone Kotlin compilation of the parser passed; executable parser regression harness passed; project organization audit and the available feature boundary guards passed. Xtream workflow guard passed separately. The full aggregate guard command exceeded the execution window after printing the Xtream section, so it is not claimed as a complete aggregate run.
- This is one real boundary extraction, not completion of the comprehensive reengineering. Main server management, remaining Main composition, Playback/Failover, Cast/DLNA integration tests, and Catalogue/Downloads/Settings separation still require work. No Gradle or APK build was run.

## Additional continuation — server workflow split

- Split account and Firebase/cloud server workflows into `MainServerAccountAndCloud191.kt`.
- Split server manager/editor/file-picker UI into `MainServerManagementUi191.kt`.
- Kept existing `MainServersScope191` extension names and binding graph callers unchanged.
- Reduced `MainServers.kt` from 334 lines in the incoming source tree to 141 lines; it retains repository compatibility, server activation/deletion, home-summary export, and speed-test entry points.
- Added `verify_server_workflow_split191.py` to the integrated static guard runner.
- The complete integrated static runner now passes: 28 Python audit/architecture guards; project organization audit 554 assigned production files/resources; dependency graph 414 files / 463 symbols / 91 edges / 0 ambiguous edges.
- Compiled `CloudServerCsvParser191.kt` independently with `kotlinc` and ran a smoke harness successfully for quoted commas, embedded newlines, and escaped quotes.
- Still not complete: Main composition, deeper Playback/Failover and protocol workflow separation, Cast/DLNA integration/device testing, Catalogue/Downloads/Settings extraction, Android/Robolectric, Gradle, Lint, R8, APK, and physical-device validation. No Gradle or APK build was run.

## 2026-12-15 continuation — Failover replay matching moved to Domain

- Added `domain/.../sources/FailoverChannelMatcher191.kt`. The pure Domain policy now owns the failover catalogue lookup: eligible-channel filtering, exact-name preference, and the legacy bidirectional substring fallback. It uses the existing `ChannelKind191` policy and preserves the incoming catalogue order.
- Updated `MainFailoverExecution191.replayOnFailover` to take a synchronized catalogue snapshot and delegate selection to the Domain matcher. The Main/Android adapter retains only synchronization and the resulting playback/failover action; it no longer contains matching policy.
- Added `FailoverChannelMatcher191Test.kt` for exact-over-fuzzy ordering, both substring directions, deleted/wrong-kind filtering, empty candidate behavior, and misses.
- Added `tools/verify_failover_channel_matcher191.py` and wired it into `tools/verify_r5_integrated_source.sh`.
- Verification: targeted Kotlin/JVM compilation of the new Domain matcher with its model dependencies PASS; standalone runtime harness PASS (5 scenarios); new static boundary guard PASS (6 checks); project organization audit PASS (565 production files/resources); package identity guard PASS; Main Graph guard PASS (38 providers / 10 graph files); existing Playback player/surface, Sources Data ports, and source-cancellation boundary guards PASS.
- The Gradle/JUnit test suite was not run. A full Domain compilation attempt exceeded the execution window; the targeted matcher compilation is the only new Kotlin compile claim. Android compile, Robolectric, Lint, Release/R8, signing and real-device Cast/DLNA tests remain unverified.

### Remaining architecture scope — still open

This increment does not claim comprehensive completion. Playback session/lifecycle/player/surface/recovery ownership still needs further separation; Failover activation and Firebase acquisition still have Android/application coupling; M3U/Xtream/Stalker parsing/network/auth/repository boundaries need completion; Cast/DLNA receiver integration and lifecycle acceptance remain open; Catalogue/Search/Favorites/History state and persistence, Downloads, and Settings still need independent ownership work. Preserve this list as open until production wiring and corresponding tests prove otherwise.

## Additional continuation — M3U episode classification policy extraction

`MainM3uScope191.addM3UItem` previously embedded all series/season title recognition regexes and fallback naming rules inside the Android-facing adapter. These rules now live in the singleton, Android-free Domain component `M3uEpisodeClassifier191`. The adapter delegates classification and retains the existing catalogue-folder creation and mutation sequence. Matching precedence is preserved for Latin and Arabic title patterns, as are season-one defaults for `Episode N`, trailing `-`/`_` cleanup, and group-name fallback.

Added six Domain JUnit regression tests and a static architecture guard. Targeted `kotlinc` compilation and a standalone 7-case runtime harness passed. The project organization audit passed with 566 assigned production files/resources. The new JUnit source, Android integration, and full Gradle suite were not executed. This is one completed Domain policy extraction; the wider M3U/Xtream/Stalker repository workflows and other outstanding features remain incomplete.

## Downloads — policy ownership continuation 04

`OfflinePolicy148` has been moved from the Android app feature package into the pure Kotlin/JVM Domain module. All production callers now depend on `com.rabie.tv2.domain.downloads.OfflinePolicy148`; the full regression test class has moved into the Domain test source set. HTTP connection execution remains in the Android-facing preflight adapter, while DownloadManager and persistence remain behind their existing adapters. The 10-check offline boundary guard, targeted Kotlin compilation, and a 7-case executable runtime harness passed. This completes only the shared download-policy boundary; the Downloads feature is not yet fully independent, and Gradle/JUnit/Android integration remains unverified.

## Downloads lifecycle continuation 05

Implemented in this continuation: Domain lifecycle states and failure categories; `OfflineDownloadPlatform191`; Android DownloadManager adapter mapping; generation-token operation ownership; production facade wiring; UI decoupling from Android status codes; lifecycle tests and architecture guard updates.

Validation performed: all Domain production Kotlin sources compile with the installed Kotlin compiler. Gradle wrapper execution was attempted but could not download Gradle 8.5 because this environment has no DNS/network access to `services.gradle.org`; therefore Gradle unit tests, Android compilation, Robolectric, Lint, Release/R8, signing, and device tests are not claimed.

Remaining Downloads work: execute Gradle/JVM tests and Robolectric in a network-enabled Android build environment; add adapter-level Robolectric coverage; evaluate a separately approved transfer-engine migration if explicit user-controlled resume is required.

## Settings continuation 06

A real Settings boundary was added for the existing Kids Mode preference: Domain snapshot/port/session, Data SharedPreferences adapter, app composition helper, and production wiring for bootstrap, dialog mutation, Offline Library, and Offline Player. The existing `app_settings` / `kids_mode` persistence contract is preserved. Added Domain and Robolectric test sources plus a 12-check architecture guard. Static guard and inventory audit passed; no Gradle, Robolectric, Android build, Lint, Release/R8, signing, or physical-device validation was executed. The broader Settings area remains partially coupled and is not marked complete.

### Settings continuation 07 — typed repository and consumer wiring

Implemented a typed Settings Domain snapshot/repository/session with key-level set/remove and external-change observation; implemented the matching SharedPreferences Data adapter; wired data-saver, user quality, aspect mode, selected background, cache migration marker, and home background selection to the boundary. Added Domain and adapter test sources, expanded the Settings architecture guard to 15 checks, and documented preference namespaces/key patterns. Verification: integrated 36-guard static sweep and organization audit passed; direct Domain and adapter Kotlin smoke harnesses passed. Gradle could not start because `services.gradle.org` DNS resolution failed. This does not complete the remaining cache/server/player-progress/home-picks/guide/session Settings scope.

## Playback command ownership — continuation 12

Added a per-screen, Android-free Playback command owner with generation-scoped cancellation and stale callback admission, then wired Switch/Play and lifecycle Pause/Stop/Foreground/Destroy transitions into the existing production playback and Main lifecycle adapters. Added concurrency/cancellation/lifecycle JUnit source and architecture guards. Changed Domain sources compile; a standalone runtime harness passed seven scenarios, including 64 concurrent switches. Existing Playback player/surface/session guards and Settings boundary guard passed; project inventory passed with 571 production files/resources.

The complete Gradle suite remains blocked by DNS while fetching Gradle 8.5. The aggregate static sweep exceeded the execution window. The JUnit sources, Android build, Robolectric, Lint, Release/R8, signing and device tests were not run. Actual Stalker/Xtream/M3U playback request producers still use their existing source request owners rather than registering cancellation with the new Playback owner; the remaining Media3 lifecycle/command/recovery effects also remain in Android adapters. Failover is not yet connected to this contract.

## Failover playback ownership — continuation 15

- Added a Domain-only failover playback lease that advances the active playback generation before stopping the current player and rejects stale failover readiness/replay callbacks after a newer selection or lifecycle invalidation.
- Wired the lease into the existing production `MainFailoverExecution191` path while retaining the established source-activation readiness lease and failover workflow.
- Added stale-callback, competing-failover, and concurrent-selection regression tests.
- Focused adapter/command-owner/surface-owner/source-isolation/Settings guards and project organization audit pass; focused Kotlin/JVM harness passed 32-way concurrent selection.
- Full Android/Gradle/JUnit/Robolectric/Lint/Release/R8/device verification remains outstanding. See `docs/FAILOVER-PLAYBACK-LEASE-CONTINUATION-15.md`.

## Playback recovery generation wiring — continuation 16

- Connected `MainRecoverySession191` to the exact `PlaybackCommandOwner191` instance owned by `PlaybackFeatureSession191`; the recovery policy no longer observes a separate command generation.
- Wired generation-scoped recovery attempts into the production live-player error and live-watchdog paths. Stale delayed retries, reprepare actions, and backup attempts are rejected after a newer playback command.
- Added atomic `deliverIfGeneration` / `deliverIfCurrent` admission in Domain to close the check-then-act gap for recovery effects.
- Preserved legacy recovery timings and thresholds: 7-second cooldown, 120-second event window, third-event backup threshold, 1.1-second duplicate error check, and 2-second retry delay. `Int.MAX_VALUE` is used only as a bookkeeping ceiling, not a new behavioral retry limit.
- Added regression JUnit source and a dedicated production-wiring guard. Focused recovery guard (11 checks), feature-session guard (4), playback command guard (11), failover lease guard, surface guard (6), source isolation guard, and project organization audit (573 assigned production files/resources) passed.
- Focused `kotlinc` compilation and executable harness passed for the actual command owner/session/recovery sources, including bounded attempt policy, generation invalidation/reset, atomic stale delivery, and 32 concurrent attempt numbers.
- Gradle/JUnit/Android/Robolectric/Lint/Release-R8/signing/device verification remains unperformed because Gradle 8.5 cannot be downloaded in this offline environment. Overall reengineering remains incomplete.

## Source catalogue generation invalidation — continuation 17

- Corrected a stale-work gap in the shared `RequestGenerations191.advanceAll()` owner: source retirement now advances the catalogue-request generation alongside portal playback and Cast generations.
- This runs at the existing source-cancellation boundary before tagged Volley cancellation and playlist cancellation. Delayed catalogue/session callbacks holding a pre-switch ticket now fail `isCatalogueRequestCurrent`, without changing request order, protocol, parser, queue, retry, timeout, or UI behavior.
- Added regression coverage for catalogue-ticket invalidation and monotonic re-issuance; expanded the source-cancellation architecture guard.
- Focused Java compilation and executable JVM harness passed, including 64 concurrent source-retirement invalidations. Source-cancellation guard passed (9 checks); project organization audit passed (573 production files/resources assigned).
- Full Gradle/JUnit/Android/Robolectric/Lint/Release-R8/signing/device verification remains outstanding. Overall M3U/Xtream/Stalker extraction and request-owner migration remain incomplete.

## Continuation 18 — source protocol generation delivery

- Added dispatch-generation guards to Xtream request validation and both callback paths.
- Added generation-bound wrappers around all Stalker HTTP transport variants (ordinary, catalogue, portal), rejecting stale success and error callbacks after source retirement.
- Preserved M3U's dedicated `PlaylistRequestOwner191`/`m3uGeneration` ownership path.
- Added `SourceProtocolGeneration191Test` and `verify_protocol_generation_delivery191.py`.
- Verified source-cancellation boundary (9 checks), source data-port boundary, playback/activity isolation, protocol callback guard, and project organization audit (573 files/resources).
- Gradle/JUnit/Android/Robolectric/Lint/R8/signing/device tests remain unexecuted in this environment.


### Continuation 19 — centralized M3U request generation
- Removed the duplicate app-local M3U generation counter and moved playlist tickets into `RequestGenerations191`.
- Source retirement now invalidates M3U, Xtream, and Stalker response generations through the shared request owner; M3U still retains `PlaylistRequestOwner191` for serialized request ownership and downloader cancellation.
- Added regression coverage for replacement, source-switch invalidation, and concurrent invalidation.

## Continuation 20 — domain source-request coordinator

- Added Domain-only `SourceRequestCoordinator191` to own the shared request-generation authority and M3U playlist lease owner without Android, Volley, Activity, or View references.
- Added atomic-at-the-call-site `beginM3uPlaylist(BooleanSupplier)` so M3U generation issuance and playlist request registration are no longer split across `MainM3u.fetchM3U`.
- Converted app `SourceRequests191` to a resource adapter/delegating facade. Existing Xtream/Stalker call sites remain source-compatible through delegated `generations`/`playlist` accessors while their explicit request-lease migration remains pending.
- Added coordinator regression tests for replacement, source lease revocation, generation invalidation plus physical cancellation, and 48 concurrent request registrations.
- Focused Kotlin compilation of the playlist owner and Java compilation of the generation/coordinator classes passed. Executable JVM harness passed replacement, invalidation/cancellation, and 64 concurrent registrations with exactly one current lease.
- `verify_source_request_coordinator191.py` passed 8 checks; source-cancellation boundary passed 10 checks; feature-session, data-port and playback/activity isolation guards passed; project organization audit passed with 574 production files/resources assigned and no unknown owners.
- Full Gradle/JUnit/Android/Robolectric/Lint/Release-R8/signing/device verification remains outstanding. Xtream/Stalker still use compatibility generation accessors and require dedicated request-owner/transport migration. Overall reengineering remains incomplete.


## 2026-12-15 continuation 21 — Xtream and Stalker request leases

- Added independent monotonic Xtream and Stalker source-generation counters to `RequestGenerations191`; the existing `SourceCancellation191` production flow already calls `advanceAll()` before Volley queue cancellation, so source replacement now revokes these leases before physical cancellation without changing the established cancellation order.
- Added immutable `SourceRequestCoordinator191.RequestLease` capture APIs. Capturing a lease does not increment the shared generation, allowing multiple concurrent requests for the same active protocol/source to coexist.
- Wired `XtreamHttpRequestAdapter191` and `StalkerHttpTransportAdapter191` to capture protocol-specific leases and gate both success and error callbacks. Existing Volley queues, tags, timeouts, retry policy, parsing, and M3U resource ownership remain unchanged.
- Added Domain JUnit coverage for concurrent sibling leases and source-wide invalidation, plus `verify_protocol_request_leases191.py`.
- Verification: protocol lease guard PASS (9 checks); project organization audit PASS (574 production files/resources); targeted Kotlin compilation of `PlaylistRequestOwner191` and Java compilation of `RequestGenerations191` / `SourceRequestCoordinator191` PASS; executable JVM harness PASS (128 concurrent Xtream/Stalker leases coexist and all are revoked by source invalidation); ZIP integrity PASS.
- Not run: Gradle/Android build, JUnit execution, Robolectric, Lint, R8, APK/signing, and physical-device tests. The full three-protocol workflow is still not independent end-to-end; M3U, Xtream, and Stalker still retain compatibility and screen-level orchestration boundaries.

## Continuation 22 — unified protocol request lease boundary

- Added a shared `SourceRequestCoordinator191.Protocol` API and `captureRequest(Protocol)` boundary for Xtream and Stalker. Both production HTTP adapters now use this common Domain entry point while retaining their independent generation counters and stale success/error callback guards.
- Kept `captureXtreamRequest()` and `captureStalkerRequest()` as compatibility delegates to avoid breaking remaining call sites.
- Fixed a defective regression test: it previously advanced a separately-created `RequestGenerations191` object unrelated to the coordinator under test. It now advances `owner.generations()` and proves that the actual owner invalidates both leases.
- Verification: protocol lease guard (10 checks), protocol delivery guard, coordinator guard (8), source cancellation guard (10), source feature-session guard (6), source data-port boundary, source/playback isolation, Playback command guard (11), Playback surface guard (6), Settings boundary guard (26), and project audit (574 production files/resources) all passed. Focused Kotlin/Java compilation passed. Executable JVM harness passed with 128 concurrent Xtream/Stalker leases and source-wide invalidation.
- Not run: Gradle/JUnit, Android build, Robolectric, Lint, Release/R8, signing, and physical-device tests. Full independent end-to-end protocol workflows and Catalogue/Search/Favorites/History extraction remain incomplete. See `docs/UNIFIED-PROTOCOL-LEASE-BOUNDARY-CONTINUATION-22.md`.

## Continuation 23 — exact Xtream/Stalker request cancellation

- Added a platform-neutral cancellable text transport contract. The two Volley transports now return cancellation handles for the exact enqueued `Request` without changing tags, queues, headers, timeout, retry, or callback policy.
- Extended `SourceRequestCoordinator191.RequestLease` to own request-scoped cancellation callbacks, retire completed requests without cancelling them, cancel late-registered resources immediately, and revoke active handles on source invalidation.
- Wired Xtream and all Stalker HTTP adapter variants to their exact request leases. The existing source cancellation order remains intact: generation advancement, per-request physical cancellation at `SourceRequests191.cancelTagged`, then the existing queue-wide cancellation fallback.
- Added three coordinator regression tests and `verify_protocol_request_cancellation191.py`.
- Targeted Kotlin/Java compilation passed. An executable JVM harness passed sibling-lease, exact-once cancellation, late-registration, completed-request, and 128-concurrent-request scenarios. The protocol lease, generation-delivery, and new cancellation guards passed.
- Gradle/JUnit, Android/Volley compilation, Robolectric, Lint, Release/R8, signing, and device tests were not run. Full protocol workflow extraction and Catalogue/Search/Favorites/History remain open.

## Continuation 24 — M3U catalogue assembly moved into Domain

- Added `M3uCatalogueAssembler191` as a platform-neutral Domain owner for M3U catalogue projection: normalization, kids-policy admission, explicit series/season folders, inferred episode folders/linkage, folder reuse/logo propagation, and live/movie/series bucket insertion.
- Rewired `MainM3u.parseReader135` to use the Domain assembler while preserving the same `CatalogueStore191` object, parser streaming/order, UI refresh callbacks, and injected adult-content policy.
- Added Domain regression tests and a dedicated production-wiring guard; updated the episode-classifier guard to follow the new Domain ownership.
- Verification: targeted `kotlinc` compilation PASS; executable JVM harness PASS (3 scenarios); M3U catalogue assembler guard PASS (6); episode classifier guard PASS (5); M3U data boundary PASS.
- Not run: Gradle/JUnit discovery, Android compilation, Robolectric, Lint, R8, signing, or physical-device tests. The remaining M3U local/remote load orchestration and end-to-end workflow extraction are still open.

## Continuation 25 — M3U parser-to-catalogue import ownership

- Added `M3uCatalogueImport191` in Domain to own the complete text-record-to-`ChannelRecord` projection and assembler invocation. The operation clears the previous catalogue using the existing in-place store clear, obtains each record order from the live database size, maps every legacy field, and delegates all category/folder/kids-policy rules to `M3uCatalogueAssembler191`.
- `MainM3uScope191.parseReader135` is now a thin composition adapter; it no longer owns parser iteration, record mapping, or assembler sequencing.
- Preserved reader ownership at the caller, streaming parsing, URL acceptance, partial-import behavior on malformed input, insertion order, and the exact legacy record fields.
- Added `M3uCatalogueImport191Test` for field/order/category projection and replacement/partial-import behavior.
- Targeted Kotlin compilation of the new import path passed. Android/Gradle integration and JUnit discovery have not been run in this environment.

## Continuation 26 — M3U remote-download lifecycle ownership

- Added Android-free `M3uRemoteDownloadRunner191` to own the asynchronous transport lifecycle: worker scheduling, request-scoped cancellation registration, cancellation checks during download, callback dispatch, stale-result rejection, temporary-file cleanup for stale results, and lease completion on success/failure.
- Rewired `MainM3u.fetchM3U` to compose the runner with the existing Android Thread/UI dispatchers and retain only screen-specific catalogue import, refresh state, loading indicator, and Toast effects.
- Preserved the existing source activation lease, atomic M3U request registration, temporary-file ownership for accepted results, refresh completion behavior, retry reset, and stale-request loading ownership.
- Added Domain regression tests for current-result transfer, stale-result cleanup, and failure completion, plus `verify_m3u_remote_runner191.py`.
- Verification: targeted Kotlin compilation PASS; executable JVM harness PASS (`current-result, stale-cleanup, failure-completion`); new remote-runner guard PASS (7/7).
- Not run: Gradle/JUnit discovery, Android compilation, Robolectric, Lint, R8, signing, or physical-device tests. Local URI acquisition remains an Android adapter; Xtream/Stalker workflow/session extraction and the remaining Catalogue/Search/Favorites/History, Downloads/Settings, Playback/Failover, Cast/DLNA work remain open.

## Continuation 27 — Xtream login and source-validity policy

- Added Android-free `XtreamLoginCoordinator191` to own the ordered offline gate, loading/debug/configuration sequence, credential validation, `get_user_info` authentication request, and source-generation checks before catalogue loading or failure delivery.
- Rewired `MainXtream.fetchXtreamData` as a platform adapter. It retains the existing source activation lease, Xtream HTTP request adapter, exact Arabic Toast text, UI-thread dispatch, loading behavior, and failover trigger.
- Added regression tests for preflight ordering, offline and missing-credential short-circuiting, and stale success/error callback rejection, plus `verify_xtream_login_coordinator191.py`.
- Verification: focused Kotlin compilation PASS; executable JVM harness PASS (`ordered-preflight, offline, stale-auth`); Xtream login guard PASS (7/7); project audit PASS (579 production files/resources assigned).
- Not run: Gradle/JUnit discovery, Android compilation, Robolectric, Lint, R8, signing, or device tests. Xtream category/content pipeline and Stalker handshake/content orchestration remain separate follow-up work.

## Continuation 28 — Xtream series-detail request/import ownership

- Added Android-free `XtreamSeriesInfoCoordinator191` in Domain to own the single-series detail lifecycle: admission, loading transition, `get_series_info` request, stale-response rejection, episode import, and completion/failure delivery.
- Rewired `MainXtreamScope191.fetchXtreamSeriesInfo` to compose that coordinator with the existing Xtream request adapter and episode data adapter. Season-folder identity, episode parser, kids-mode admission, insertion order, loading text, and series-gallery refresh remain in their existing adapters/effects.
- Added focused Domain regression tests and `tools/verify_xtream_series_info_coordinator191.py`.
- Verification: focused `kotlinc` compilation PASS; executable JVM harness PASS for ordered import and stale success/error rejection; new architecture guard PASS (6/6); project organization audit PASS (580 production files/resources assigned, no unknown owners).
- Not run: Gradle/JUnit discovery, Android app compilation, Robolectric, Lint, Release/R8, signing, APK, or physical-device tests. Xtream full category/detail parity, Stalker handshake/content lifecycle, local M3U acquisition, remaining feature-session persistence, Playback/Failover, and Cast/DLNA integration remain outstanding.

## Continuation 29 — local M3U import vertical slice

Local M3U loading now uses a Domain-owned reader-provider/import coordinator. Android `ContentResolver` remains an adapter, while reader lifetime, parser/import invocation, and failure result are Domain-owned. Existing synchronous loading and refresh/mode/error effects are preserved. Full Domain Kotlin compilation and an executable JVM harness passed; the dedicated architecture guard passed 7/7; project inventory now assigns 581 production files/resources. Gradle/JUnit/Android/Robolectric/Lint/R8/signing/device checks remain unexecuted. This closes the local M3U acquisition slice only, not the complete project reengineering.


## Continuation 30 — Stalker bootstrap lifecycle

The production Stalker initial handshake path now delegates to the Android-free `StalkerBootstrapCoordinator191`. The coordinator owns retry sequencing, endpoint candidate selection, token decoding/admission, profile fallback, settings request and stale-source callback admission. Android composition still owns the existing Volley transport, current source lease, session mutation, reconnect/content effects and UI/failover. Legacy endpoint order, timeouts and retry delay are preserved. Focused Kotlin compilation, executable JVM harness and the 7-check architecture guard passed. JUnit discovery and all Android/Gradle/device validations remain unexecuted. This is a Stalker session vertical slice, not complete Stalker workflow independence.

## Continuation 31 — Stalker series and episode candidate production wiring

- Connected the existing Android-free `StalkerRequestCandidates` policy to the production Stalker series-tree and episode-fetch entry points in `MainStalkerSeries.kt`.
- Android `Uri.encode` remains injected as the platform encoder. The Domain policy now supplies the ordered series/VOD/series-id fallbacks, colon-series compatibility candidate, optional season candidate, and selected `portal.php` endpoint handling for the actual production calls.
- Kept response transport, data decoding, season-folder identity, episode insertion order, kids-mode filtering, and UI/loading effects in their existing adapters; this stage changes request-candidate ownership only.
- Added `tools/verify_stalker_series_candidates_wiring191.py`; it confirms production delegation and that legacy candidate order/parameter behavior remains covered by the existing `StalkerRequestCandidatesTest`.
- Verification: full Domain Kotlin source compilation PASS (existing legacy warnings only); executable candidate harness PASS (`tree-order, episode-fallback, season-candidate, portal-endpoint`); new architecture guard PASS (6/6); project audit PASS (582 production files/resources assigned, no unknown owners).
- Not run: app/Android compilation, Gradle/JUnit discovery, Robolectric, Lint, R8, signing, APK build, Cast/DLNA integration tests, or physical-device tests. This is one additional Stalker vertical slice; all six remaining workstreams are not yet complete.

## Latest continuation — Stalker candidate traversal 42

The ordered fallback loop previously duplicated in the Stalker series-tree and episode-candidate Data repositories is now owned by Android-free Domain `StalkerCandidateTraversal191`. Both production Data paths delegate to it. The policy consumes each transport callback once, advances sequentially only while the source is current, and completes accepted/exhausted outcomes at most once. Focused Kotlin compilation, an executable six-assertion JVM harness, the 8-check production-wiring verifier, existing Stalker session/content guards and project organization audit (584 assigned production files/resources) passed. Full Domain compilation timed out; Gradle/JUnit, Android/Data compilation, Robolectric, Lint, R8, release/signing and device checks remain unrun. Comprehensive reengineering remains incomplete.

## Continuation 43 — Stalker candidate transport failure
- [x] Handle synchronous request-submission exceptions as a single candidate failure before callback consumption.
- [x] Preserve exceptions raised after callback consumption rather than swallowing them or retrying.
- [x] Add focused JVM regression coverage and static wiring checks.
- [ ] Full Gradle/Android/JUnit/Robolectric/Lint/R8/signing/device verification remains outstanding.

## Continuation 45 — catalogue name-cleaning policy ownership

Moved cross-catalogue identity de-duplication for name normalization into the Android-free Domain `CatalogueNameCleaning191`, and wired the production `MainSearchScope191.cleanAllNames()` path to use one policy instance across database/live/movie collections. Existing synchronization, source order, name-map preference adapter, and UI diagnostic remain in the feature adapter. Added Domain regression tests for shared object identity across collections, per-pass lifetime, and unchanged values. Full `verify_batch_checkpoint191.sh` passed; full Domain Kotlin compilation passed with pre-existing warnings; focused executable JVM harness passed 5 assertions; organization audit assigned 585 production files/resources. Android Gradle/app build, Gradle JUnit, Robolectric, Lint, R8, APK/signing and device checks remain unrun. See `docs/REENGINEERING-CONTINUATION-45.md`.

## Continuation 48 — Search multi-source request ownership

- Inspected `SearchSession191`, `CatalogueSearch191`, `MainSearch.kt`, every production `CrossSourceSearch191` call site, and existing Search tests. `MainSearch` is an in-memory active-catalogue filter; the only production cross-source HTTP lookup is the Xtream backup lookup in `NovaSourceAdapter191.novaBuildCross9`.
- Added global and per-server cancellation to `CrossSourceSearch191`. The request owner disconnects the active connection and closes the registered response stream; one cancelled server no longer prevents later servers from being searched.
- Changed the JSON response traversal to decode one object at a time and check request/source validity between entries and immediately before adding results. Kept the existing match threshold, caps, timeout policy, endpoint shape and remembered-server-first ordering. Fixed the empty-memory traversal to avoid issuing the same provider search twice.
- Wired cancellation into Nova selection/recovery/Cast sequence changes and the existing source-switch/lifecycle cancellation sequence. Snapshot server metadata and result capacity before the worker starts; UI delivery requires the same active generation and cancellation owner.
- Added generation admission to `CatalogueSearch191` and guarded `MainSearch` publication, including voice suggestion traversal.
- Added MockWebServer/JUnit regressions for whole-request cancellation, cancellation during scoring, out-of-order old/new generations, per-server cancellation with later-source continuation, source failure isolation, and duplicate provider traversal; added catalogue generation regressions.
- Verification: `verify_batch_checkpoint191.sh` PASS (exit 0, now includes the 15-check Search verifier); full Domain Kotlin production compilation PASS; focused Search Domain compilation PASS; CrossSourceSearch production Kotlin compile against isolated Android/JSON API stubs PASS; both changed Search test sources type-checked against local API-compatible JUnit/MockWebServer stubs PASS; live local-HTTP JVM harness PASS for per-server cancellation and continuation; catalogue generation harness PASS (3 assertions).
- Gradle wrapper attempted to fetch Gradle 8.5 but `services.gradle.org` was unreachable (`UnknownHostException`). Therefore Gradle/JUnit execution, Android APK build, Robolectric, Lint, R8, signing-certificate comparison and device tests remain unrun.

## Continuation 49 — Playback transport cancellation registration lifetime

A completed Stalker episode link-resolution request previously left its cancellation callback retained in the active playback generation until a later command. Added a closeable per-request registration handle to `PlaybackCommandOwner191`; the Stalker Volley success and error paths now unregister immediately, while switch/pause/stop/destroy still cancel outstanding requests. Existing Boolean generation-lifetime registration remains available. Added three lifecycle regressions. Verification: command-owner guard 12/12; Playback feature-session guard 4/4; recovery guard 13/13; failover ownership 10/10; player owner 9/9; package guard 7/7; batch checkpoint completed; full Domain production Kotlin compile PASS; all 13 command-owner test methods executed through a local assertion-compatible JUnit stub harness PASS; standalone cancellation harness 6 assertions PASS. This is not a Gradle/JUnit runner or Android integration test. Gradle/Android/Robolectric/Lint/R8/APK/signing/device checks remain unrun. Only the Stalker episode link request currently uses this Playback cancellation handle; other provider requests still use their existing source owners. See `docs/PLAYBACK-TRANSPORT-CANCELLATION-REGISTRATION-CONTINUATION-49.md`.

## Continuation 55 — Nova watchdog lifecycle lease

The Nova watchdog now has an independent generation lease. A watchdog callback dispatched before `novaStopGuard9()` cannot continue or schedule itself after the watchdog is armed again. The change preserves the existing watchdog cadence and decision thresholds. The focused Nova recovery guard passes 12/12, package/identity validation passes, the organization audit assigns all 586 production files/resources, and the complete Domain Kotlin source compiles. Gradle/JUnit and Android-specific validation remain blocked/unrun because Gradle 8.5 cannot be downloaded in this environment (`services.gradle.org` DNS failure). This is a targeted lifecycle ownership hardening, not completion of the full Playback or project reengineering.

## Continuation 58 — Failover readiness atomic delivery

- The final readiness side effects (busy/silent state, channel replay, and next-server progression) are now delivered only through an atomic ownership gate, rather than a check-then-act validity test.
- Production wiring uses the exact `FailoverPlaybackAdapter191.Lease` and checks the source activation lease inside that gate.
- Explicit poller cancellation is serialized with the final delivery operation.
- Preserved legacy readiness timing and thresholds.
- Verification: 17/17 focused poller test methods via local assertion-compatible stub runner; executable Playback lease/Stop harness PASS; full Domain Kotlin production compilation PASS; focused failover cancellation guard 9/9; playback/failover ownership guard 10/10; package identity guard 7/7; organization audit 586 files/resources assigned.
- Gradle app tests remain blocked by DNS failure resolving `services.gradle.org`; Android, Robolectric, Lint, R8, Release, signing, Cast/DLNA integration, and device validation remain unrun.

## Continuation 59 — protocol request completion/cancellation race

- Fixed `SourceRequestCoordinator191.RequestLease` to distinguish normal completion from source invalidation. A cancellation handle returned after a synchronous callback has already completed the request is now discarded instead of being invoked against a completed transport; late handles after invalidation are still cancelled immediately.
- Preserved synchronized registration/retirement and invocation of cancellation callbacks outside the lease lock.
- Added two regression cases for synchronous completion-before-handle-return and late registration after invalidation.
- Added `verify_protocol_request_completion191.py` to the batch checkpoint.
- Full Domain Kotlin production compile, focused Java compile of the changed owner and generation class, and executable JVM race harness passed. Full batch checkpoint and organization audit results are recorded in the continuation delivery report.
- Gradle/JUnit, Android/Robolectric, Lint, R8, Release/signing, and physical-device checks remain unrun because Gradle 8.5 cannot be downloaded (`services.gradle.org` DNS failure). Comprehensive reengineering remains incomplete.

## Continuation 73 — Xtream catalogue callback ownership

The production Xtream catalogue loader now admits one start per loader instance and one terminal success/error callback per category/entry request. This prevents duplicate category parsing, duplicate entry requests, duplicate readiness effects and success/error races. Synchronous dispatch failure is routed once to the existing failure path; accepted callback-consumer exceptions retain their propagation behavior. Five JUnit regressions and an 11-check source/test guard were added. Standalone Kotlin compile/runtime harness, all 13 Xtream catalogue validity test methods via a local assertion-compatible runner, Xtream request/workflow guards, cumulative batch checkpoint, and full Domain Kotlin production compilation passed (existing warnings only). Gradle/JUnit runner, Android/Robolectric/Lint/R8/release/signing and device tests remain unverified. See `docs/XTREAM-CATALOGUE-LOADER-OWNERSHIP-CONTINUATION-73.md`.

## Continuation 74 — Xtream series-info ownership

- [x] Latest-series ticket invalidates older detail callbacks across coordinator instances.
- [x] Atomic one-shot terminal delivery prevents duplicate success/error side effects.
- [x] Preserve active-source validity and existing episode import/UI adapter behavior.
- [x] Add six regression tests, focused verifier, and cumulative checkpoint wiring.
- [ ] Official Gradle/JUnit, Android app, Robolectric, Lint, R8/Release, APK/signing, receiver and device validation remain outstanding.

## Continuation 75 — Xtream episode import failure ownership

- [x] Report malformed root JSON to the series request owner rather than silently treating it as an empty success.
- [x] Skip malformed individual episode objects without suppressing later valid episodes.
- [x] Allow season-folder and catalogue/storage callback failures to propagate.
- [x] Route import failures through the coordinator's one-shot failure effect and avoid false completion.
- [x] Add parser/coordinator regressions and cumulative source guard.
- [ ] Official Gradle/JUnit, Android app, Robolectric, Lint, R8/Release, APK/signing, receiver and device validation remain outstanding.

## Continuation 76 — Stalker page callback ownership

- [x] Added one-shot terminal ownership to the production Stalker movie/series page response handler.
- [x] Prevented duplicate success/error callbacks from repeating row insertion, progress and paging completion.
- [x] Kept completion-consumer exceptions outside parse recovery; synchronous dispatch failure completes once.
- [x] Added duplicate callback, completion exception and dispatch failure regressions.
- [x] New callback-ownership verifier 9/9; cumulative checkpoint PASS; changed Data source Kotlin compilation against isolated API-compatible stubs PASS.
- [ ] Official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing/APK and physical-device validation remain outstanding (Gradle distribution unavailable due to DNS).
- [ ] Full Stalker catalogue/content workflow independence and broader architecture reengineering remain incomplete.

## Continuation 77 — Stalker generic page request ownership

- [x] Added one-shot callback ownership to the generic Stalker page loader used for movie/series category paging.
- [x] Prevented duplicate success/error callbacks from repeating row mapping, insertion, progress or finish effects.
- [x] Added separate terminal completion protection and synchronous dispatch failure handling.
- [x] Added duplicate callback, completion exception and dispatch failure regression tests plus a 9-check verifier.
- [x] Changed Data Kotlin source compiled against isolated JSON stubs and actual Domain contracts with Kotlin 1.9.0.
- [ ] Official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing/APK and physical-device validation remain outstanding.
- [ ] Full Stalker catalogue/session and source-to-Playback architecture remains incomplete.

## Continuation 77 — Stalker content-stage callback ownership

- [x] Production Stalker foreground genres/live/movies/series continuations are atomic one-shot callbacks.
- [x] Silent delayed top-up movie/series callbacks are one-shot and preserve existing ordering/timing.
- [x] Duplicate callbacks cannot repeat downstream requests, pending decrements or stage completion effects.
- [x] Added foreground and silent duplicate-stage regressions; 14 coordinator test methods passed through a local assertion-compatible runner (not Gradle/JUnit).
- [x] Generic Stalker page loader also received one-shot transport callback and terminal completion guards.
- [x] New source guards integrated into cumulative checkpoint; Kotlin Data source compilation against isolated JSON stubs passed.
- [ ] Official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing/APK and physical-device validation remain outstanding.
- [ ] Full Stalker catalogue/session and source-to-Playback architecture remains incomplete.

## Continuation 78 — Stalker category callback ownership
- Centralized the production live/movie/series category fetch completion path in `loadStalkerCategories191`.
- Added a one-shot terminal gate covering success, error, and synchronous dispatch failure, preserving source validity and all existing destination maps.
- Added `tools/verify_stalker_category_callback_ownership191.py` (14/14 source-contract checks) to the batch checkpoint.
- This is a narrow callback-ownership increment, not completion of Stalker extraction or comprehensive reengineering. Android/Gradle and device validation remain outstanding.

## Continuation 79 — Stalker live-group refresh callback ownership
- [x] Added Domain `StalkerRequestCallbackOwner191` with atomic first-terminal-wins semantics.
- [x] Wired per-request ownership across live-group refresh handshake/profile/settings transport callbacks.
- [x] Added a separate overall refresh terminal gate to prevent duplicate caller completion.
- [x] Added three regression tests and a 12-check focused verifier to the cumulative checkpoint.
- [ ] Official Gradle/JUnit, Android app, Robolectric, Lint, R8/Release, signing/APK, receiver integration and physical-device validation remain outstanding.
- [ ] Full Stalker catalogue/session extraction and source-to-Playback architecture remain incomplete.
- [x] Full Domain Kotlin/JVM 17 production compilation and standalone atomic-race runtime harness passed.
- [x] Project organization audit: 589 production files/resources assigned.
- [ ] Full cumulative checkpoint did not finish within the execution time limit; it is not marked PASS.

## Continuation 80 — Stalker live-group refresh generation ownership
- [x] Added binding-scoped generation leases; beginning a newer refresh retires older refresh work.
- [x] Guarded refresh transport callbacks, delayed retries, token/header mutation, cache invalidation and completion with current-generation plus source validity.
- [x] Added overlap, invalidation and independent-owner regression tests and 16 source-contract checks.
- [ ] Official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing/APK, receiver integration and physical-device validation remain outstanding.
- [ ] Stalker catalogue extraction, shared source request lifecycle and complete source-to-Playback reengineering remain incomplete.

- [x] Full Domain Kotlin/JVM 17 production compilation passed (existing warnings only); the three new ownership test methods passed with a local assertion-compatible stub runner (not official JUnit); focused verifier passed 16/16.
- [ ] Full cumulative checkpoint exceeded the execution time limit on a later run; official Gradle/JUnit and Android compilation remain unverified because Gradle 8.5 could not be downloaded (`UnknownHostException: services.gradle.org`).

## Continuation 81 — Stalker live catalogue terminal ownership
- [x] Added one-shot ownership to the production Stalker all-live-channel fetch; duplicate success/error callbacks cannot re-decode or complete twice.
- [x] Kept source validity, kids filtering, URL/request configuration, insertion locks and accepted-success finally semantics.
- [x] Added `tools/verify_stalker_live_catalogue_terminal191.py` (10 source-contract checks) to the cumulative checkpoint.
- [ ] Official Gradle/JUnit, Android compilation, Robolectric, Lint, R8/Release, signing/APK, receiver integration and physical-device validation remain outstanding.
- [ ] Stalker catalogue extraction, source request lifecycle unification and complete source-to-Playback reengineering remain incomplete.

## Continuation 82 — Stalker live catalogue terminal lifecycle moved to Domain
- [x] Added Domain `StalkerLiveCatalogueLoad191` (pure JVM/Java): first-terminal-wins ownership across success, error and synchronous dispatch failure; stale source/generation callbacks never decode or complete; accepted success decodes once and completes once in `finally`; decode failures are reported once; accepted-callback exceptions propagate unreplayed.
- [x] `MainStalkerCatalogue.fetchStalkerLive` now only supplies transport, decode policy (kids filtering, source-guarded database/live insertion) and diagnostics; it no longer owns a terminal gate.
- [x] Added `StalkerLiveCatalogueLoad191Test` (10 JUnit methods incl. 300-round 16-thread race) and rewrote `tools/verify_stalker_live_catalogue_terminal191.py` (14 checks).
- [x] The new Java class was really compiled with the JDK 21 compiler (`-source/-target 17`, `-Xlint:all`, no errors) and a behaviour-equivalent harness passed 10/10 including 5000 races x 16 threads (exactly one completion). The harness used a Java copy of the 3-member Kotlin `StalkerRequestCallbackOwner191`; the Kotlin test file itself was NOT executed.
- [x] Project organization audit PASS (591 files). All 19 `verify_stalker_*191.py` verifiers pass.
- [ ] Kotlin compilation of the changed app file, Gradle/JUnit, Android build, Robolectric, Lint, R8/Release, signing/APK and device validation NOT performed (no Kotlin compiler, Gradle distribution or network in this session).
- [ ] Pre-existing, not caused by this change: `verify_protocol_generation_delivery191.py` already fails on v81 (Xtream string assertion).
- [ ] Remaining: Stalker catalogue state extraction from MainActivity, Movies/Series split, unified request lifecycle, source-to-Playback ownership, Downloads/Settings/DLNA/Cast passes.

## Continuation 83 — Stalker movies/series page lifecycle unified; stale verifiers corrected
- [x] Added Domain `StalkerCategoryKind191` (MOVIES→`vod`, SERIES→`series`). `loadStalkerMoviesPage`/`loadStalkerSeriesPage` are now thin wrappers over ONE private request lifecycle (`loadStalkerCategoryPage191`): same source lease + per-kind page lease, same scoped transport, same kids policy, same finish/pump semantics; Movies and Series keep separate state and stores. Exactly one production `loadPage191` call remains for category pages. (Single-terminal delivery of a page was already owned by the Data page loader.)
- [x] Correction of earlier-session tooling: `verify_protocol_generation_delivery191.py` and `verify_protocol_request_leases191.py` asserted text from an older adapter shape and failed already on v81; production code (lease `deliverIfCurrent` + `complete()` + cancellation attach + sync-failure release) was correct, so the verifiers were rewritten/fixed. `verify_protocol_generation_delivery191.py` is now part of the checkpoint (13 checks).
- [x] `verify_stalker_catalogue_request_policy191.py` updated for the unified path; new `verify_stalker_category_page_unification191.py` (14 checks) added to the checkpoint.
- [x] All 72 `tools/verify_*191.py` plus `verify_feature_binding_ownership_r5.py` pass; project organization audit PASS (592 files).
- [x] `StalkerCategoryKind191` compiled with the JDK 21 compiler (-source/-target 17, -Xlint:all) and checked at runtime (4/4); live-catalogue harness re-run 10/10. `StalkerCategoryKind191Test.kt` was NOT executed.
- [ ] NOT performed: Kotlin compilation of `MainStalkerCatalogue.kt` (refactored in 82 and 83), Gradle/JUnit, Android build, Robolectric, Lint, R8/Release, signing/APK, device validation — no Kotlin compiler, Gradle distribution or network here. The Kotlin edits are source-verified only and must be built before trusting them.
- [ ] Remaining: Catalogue state extraction from MainActivity, unified Live/Movies/Series request ownership, source-to-Playback ownership, Downloads/Settings/DLNA/Cast passes.


## Continuation 84 — Stalker category load terminal lifecycle moved to Domain; Uri import fix
- [x] Fixed missing `import android.net.Uri` in `MainStalkerCatalogue.kt` (previously causing `Unresolved reference: Uri` at `Uri::encode` call sites).
- [x] Added Domain `StalkerCategoryLoad191` (pure JVM/Java): first-terminal-wins ownership across success, error and synchronous dispatch failure; stale source/validity callbacks never decode or complete; accepted success decodes once and completes once in `finally`; decode failures are reported to `Diag.swallowed` and still complete once; accepted-callback exceptions propagate unreplayed.
- [x] `MainStalkerCatalogue.loadStalkerCategories191` (serving Live genres, Movie categories, and Series categories) now binds `sourceActivationLease(sourceRuntime191.activeServerId)` and delegates terminal ownership to `StalkerCategoryLoad191.run`; it no longer owns a local `AtomicBoolean` gate.
- [x] Added `StalkerCategoryLoad191Test` (6 JUnit methods including 300-round x 16-thread concurrency race) and updated `tools/verify_stalker_category_callback_ownership191.py` (15 checks).
- [x] Project organization audit PASS; all 73/73 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Kotlin/Java compilation, Gradle/JUnit execution, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, unified Live/Movies/Series request ownership, source-to-Playback ownership, Downloads/Settings/DLNA/Cast passes.


## Continuation 85 — DLNA UPnP AVTransport endpoint policy moved to Domain
- [x] Extracted pure-JVM XML/URI endpoint resolution (`DlnaEndpointPolicy191.java`) into `domain/dlna`, preserving XXE/DOCTYPE/userinfo/fragment guards.
- [x] Updated `DlnaEndpoint162.java` to delegate `resolve`/`parse` to `DlnaEndpointPolicy191` and removed unused `domain.sources.*`, `features.sources.m3u.*`, and `presentation.adapters.*` imports.
- [x] Added `DlnaEndpointPolicy191Test.kt` and `tools/verify_dlna_endpoint_domain191.py`.

## Continuation 86 — Live Cast source selection policy moved to Domain
- [x] Extracted pure-JVM `LiveCastSourcePolicy191.java` into `domain/cast`.
- [x] Updated `LiveCastSource159.java` to delegate `select`/`http` to `LiveCastSourcePolicy191` and removed unused `features.main.runtime.*` import.
- [x] Added `LiveCastSourcePolicy191Test.kt` and `tools/verify_cast_source_domain191.py`.
- [x] Project organization audit PASS; all 75/75 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Downloads/Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 87 — DLNA SOAP/DIDL-Lite writer moved to Domain
- [x] Extracted pure-JVM `DlnaSoapPolicy191.java` into `domain/dlna`.
- [x] Delegated `DlnaSoap163.java` to `DlnaSoapPolicy191` and removed unused `core.storage.*` and `domain.sources.*` imports.
- [x] Added `DlnaSoapPolicy191Test.kt` and `tools/verify_dlna_soap_domain191.py`.

## Continuation 88 — Offline download preflight header & size policy moved to Domain
- [x] Extracted pure-JVM `OfflinePreflightPolicy191.kt` into `domain/offline` (`safeHeaders`, `expectedBytes`).
- [x] Delegated `OfflineDownloadPreflight148.kt` header sanitization and byte-range parsing to `OfflinePreflightPolicy191`.
- [x] Added `OfflinePreflightPolicy191Test.kt` and `tools/verify_offline_preflight_domain191.py`.
- [x] Project organization audit PASS; all 77/77 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 89 — Cast switch observation policy moved to Domain
- [x] Extracted pure-JVM `CastSwitchPolicy191.java` into `domain/cast`.
- [x] Delegated `CastSwitch167.java` to `CastSwitchPolicy191` and removed unused `features.main.runtime.*` import.
- [x] Added `CastSwitchPolicy191Test.kt` and `tools/verify_cast_switch_domain191.py`.

## Continuation 90 — DLNA SOAP fault & exception classification moved to Domain
- [x] Extracted pure-JVM `DlnaControlPolicy191.java` into `domain/dlna`.
- [x] Delegated `DlnaControl161.java` fault/error parsing to `DlnaControlPolicy191` and removed unused `core.storage.*`, `domain.sources.*`, and `presentation.adapters.*` imports.
- [x] Added `DlnaControlPolicy191Test.kt` and `tools/verify_dlna_control_domain191.py`.
- [x] Project organization audit PASS; all 79/79 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 91 — DLNA Movie XML & MIME policy moved to Domain
- [x] Extracted pure-JVM `MovieXmlPolicy191.java` into `domain/dlna` (`soap`, `metadata`, `features`, `contentType`, `mime`, `extension`).
- [x] Delegated `MovieXml174.java` and `MovieRelay174.java` helpers to `MovieXmlPolicy191` and removed unused `core.storage.*` import from `MovieXml174.java`.
- [x] Added `MovieXmlPolicy191Test.kt` and `tools/verify_dlna_movie_xml_domain191.py`.
- [x] Project organization audit PASS; all 80/80 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 92 — Live Cast handoff policy moved to Domain
- [x] Moved `canHandoff` policy into `LiveCastSourcePolicy191.java` in `domain/cast`.
- [x] Delegated `LiveCastHandoff160.java` to `LiveCastSourcePolicy191.canHandoff` and removed unused `features.main.runtime.*` and `domain.account.*` imports.
- [x] Expanded `LiveCastSourcePolicy191Test.kt` and added `tools/verify_cast_handoff_domain191.py`.
- [x] Project organization audit PASS; all 81/81 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 93 — DLNA media redirect & TLS-downgrade policy moved to Domain
- [x] Extracted pure-JVM `DlnaMediaRedirectPolicy191.kt` into `domain/dlna` (hop limit, relative URL resolution, TLS downgrade block, 2xx check).
- [x] Delegated `DlnaMediaHttp191.kt` redirect and status validation to `DlnaMediaRedirectPolicy191`.
- [x] Added `DlnaMediaRedirectPolicy191Test.kt` and `tools/verify_dlna_media_redirect_domain191.py`.
- [x] Project organization audit PASS; all 82/82 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 94 — DLNA SSDP discovery & description parsing policy moved to Domain
- [x] Extracted pure-JVM `DlnaDiscoveryPolicy191.kt` into `domain/dlna` (`request`, `location`, `tag`, `parse`, `TARGETS`, `PORTS`, `PATHS`).
- [x] Delegated `DlnaDiscovery191.kt` companion protocol helpers to `DlnaDiscoveryPolicy191`.
- [x] Added `DlnaDiscoveryPolicy191Test.kt` and `tools/verify_dlna_discovery_domain191.py`.
- [x] Project organization audit PASS; all 83/83 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 95 — Home picks / favorites pinning policy moved to Domain
- [x] Extracted pure-JVM `HomePicksPolicy191.kt` into `domain/library` (`key`, `contains`, `toggle`, dual-format CSV serialization).
- [x] Delegated `HomePicksPreferences191.kt` to `HomePicksPolicy191` and removed unused `features.main.runtime.*` import.
- [x] Added `HomePicksPolicy191Test.kt` and `tools/verify_home_picks_domain191.py`.
- [x] Project organization audit PASS; all 84/84 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 96 — DLNA live relay origin & header sanitization policy moved to Domain
- [x] Extracted pure-JVM `DlnaRelayHeaderPolicy191.java` into `domain/dlna` (`http`, `effectivePort`, `sameOrigin`, `forwardHeaders`).
- [x] Delegated `DlnaRelay163.java` origin checks and header sanitization to `DlnaRelayHeaderPolicy191` and removed 5 unused cross-layer imports.
- [x] Added `DlnaRelayHeaderPolicy191Test.kt` and `tools/verify_dlna_relay_header_domain191.py`.
- [x] Project organization audit PASS; all 85/85 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 97 — Live Cast URL planning policy moved to Domain
- [x] Extracted pure-JVM `LiveCastUrlPlanner191.kt` into `domain/cast` (Xtream `.ts` -> `.m3u8` candidate planning preserving query bytes, MIME detection, HTTP(S) check).
- [x] Delegated `LiveCast142.kt` to `LiveCastUrlPlanner191` and removed 4 unused cross-layer imports (`core.memory`, `features.main.runtime`, `domain.sources`, `presentation.adapters`).
- [x] Added `LiveCastUrlPlanner191Test.kt` and `tools/verify_cast_url_planner_domain191.py`.

## Continuation 98 — MovieRelay172 delegated to Domain MIME/extension policy
- [x] Delegated `MovieRelay172.java` (`mime`, `extension`) to existing `MovieXmlPolicy191` in `domain/dlna` and removed 5 unused cross-layer imports (`core.memory`, `core.storage`, `domain.sources`, `features.playback.player`, `presentation.adapters`).
- [x] Added `tools/verify_dlna_movie_relay172_domain191.py`.
- [x] Project organization audit PASS; all 87/87 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 99 — DLNA live HLS playlist & segment resolution moved to Domain
- [x] Extracted pure-JVM `DlnaHlsPlaylistPolicy191.kt` into `domain/dlna` (`resolveUrl`, `selectVariant`, `parseMediaSegments`).
- [x] Delegated `DlnaLiveStream191.kt` HLS variant selection and segment URL resolution to `DlnaHlsPlaylistPolicy191` and removed unused `presentation.adapters.*` import.
- [x] Added `DlnaHlsPlaylistPolicy191Test.kt` and `tools/verify_dlna_hls_playlist_domain191.py`.
- [x] Project organization audit PASS; all 88/88 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 100 — DLNA send candidate ordering & SOAP envelope policy moved to Domain
- [x] Extracted pure-JVM `DlnaSendPolicy191.kt` into `domain/dlna` (`planCandidates`, `escapeXml`, `stopEnvelope`, `playEnvelopes`, `setUriEnvelope`).
- [x] Delegated `DlnaSend191.kt` candidate ordering and SOAP/DIDL envelope construction to `DlnaSendPolicy191`.
- [x] Added `DlnaSendPolicy191Test.kt` and `tools/verify_dlna_send_policy_domain191.py`.
- [x] Project organization audit PASS; all 89/89 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 101 — Offline playback time formatting & progress bounds moved to Domain
- [x] Extracted pure-JVM `OfflinePlaybackFormat191.kt` into `domain/offline` (`formatTime`, `progressPermille`).
- [x] Delegated `OfflinePlayerPresentation191.kt` time formatting and seek-bar progress calculation to `OfflinePlaybackFormat191` and removed unused `features.main.runtime.*` import.
- [x] Added `OfflinePlaybackFormat191Test.kt` and `tools/verify_offline_playback_format_domain191.py`.
- [x] Project organization audit PASS; all 90/90 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 102 — Offline library status formatting & progress percentage moved to Domain
- [x] Extracted pure-JVM `OfflineLibraryStatusFormatter191.kt` into `domain/offline` (`formatStatus`, `progressPercent`).
- [x] Delegated `OfflineLibraryPresentation191.kt` download status text and progress percentage calculation to `OfflineLibraryStatusFormatter191` and removed unused `features.main.runtime.*` import.
- [x] Added `OfflineLibraryStatusFormatter191Test.kt` and `tools/verify_offline_library_status_domain191.py`.
- [x] Project organization audit PASS; all 91/91 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 103 — Update metadata, Base64 chunk & APK version-gate policy moved to Domain
- [x] Extracted pure-JVM `UpdatePolicy191.kt` into `domain/updates` (`isInAppPartsValid`, `formatUpdateDialogMessage`, `cleanBase64Part`, `partProgressPercent`, `isApkFileComplete`, `isApkNewerThanInstalled`).
- [x] Delegated `HomeActivityUpdates.kt` and `LoginActivityUpdates.kt` update validation, dialog formatting, chunk cleaning/progress, and APK version checks to `UpdatePolicy191`, and removed unused `features.sources.m3u.*` / `core.memory.*` imports.
- [x] Added `UpdatePolicy191Test.kt` and `tools/verify_updates_policy_domain191.py`.
- [x] Project organization audit PASS; all 92/92 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 104 — Match row team splitting & accessibility description moved to Domain
- [x] Extracted pure-JVM `MatchRowFormatter191.kt` into `domain/guide` (`splitTeams`, `formatContentDescription`).
- [x] Delegated `PremiumMatchRow152.kt` to `MatchRowFormatter191`, added explicit `import com.rabie.tv2.R`, and removed unused `features.main.runtime.*` and `core.storage.*` imports.
- [x] Added `MatchRowFormatter191Test.kt` and `tools/verify_match_row_domain191.py`.
- [x] Project organization audit PASS; all 93/93 `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Catalogue state extraction from MainActivity, cross-feature coupling reduction inside `app` (Playback/Sources/Main), Settings/Library/DLNA/Cast runtime session extraction.


## Continuation 105 — Structural consolidation & accurate architecture inventory
- [x] Cleaned dead cross-layer imports from `feature/src/main/java/com/rabie/tv2/features/main/util/MainUtils.kt` (removed unused `android.os.*`, `android.view.*`, `android.widget.*`, `androidx.media3.*`, `androidx.recyclerview.*`, `com.android.volley.*`, `com.google.android.gms.cast.*`, `java.io.*`, `MainActivity`, and `core.storage.*` imports).
- [x] Generated `docs/ARCHITECTURE-STATUS-191.md` with exact module counts (`app`: 288, `data`: 52, `domain`: 132, `domain/test`: 122, `app/test`: 119), `domain` package breakdown, and remaining `features.main` cross-feature import inventory (207 total imports).
- [x] Project organization audit PASS (`611` production files/resources assigned; 0 unknown owners); all `93/93` `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: Reducing the 207 remaining `features/* -> features.main` imports (`sources`: 81, `playback`: 60, `catalogue`: 30), final `MainActivity` state extraction, and full Gradle/device build verification.


## Continuation 106 — Safe dead explicit import cleanup across `app`
- [x] Removed **654** definitely unused explicit (non-wildcard) imports across **57** Kotlin/Java files in `app/src/main/java/com/rabie/tv2` (skipping `R` and Kotlin operator/delegation identifiers).
- [x] Preserved all wildcard imports (`.*`) because removing them safely requires `kotlinc` resolution.
- [x] Project organization audit PASS (`611` production files/resources assigned; 0 unknown owners); all `93/93` `tools/verify_*.py` architecture guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).
- [ ] Remaining: 207 cross-feature wildcard imports into `features.main` (`sources`: 81, `playback`: 60, `catalogue`: 30, etc.) to be resolved inside an Android Studio / Gradle environment.


## Continuation 107 — Static analyzer for `features.main` wildcard imports & zero-match cleanup
- [x] Added `tools/analyze_main_imports191.py` indexing exported symbols across `features.main.*` packages.
- [x] Removed the **5** verified zero-match wildcard imports into `features.main.*` (`CastOptionsProvider.kt`, `MainPlayerAspect191.kt`, `MainPlayerMedia191.kt`, `MainPlayerResume191.kt`, `MainServerManagementUi191.kt`).
- [x] Reduced remaining `features/* -> features.main` imports from **207** to **202** (`8` explicit `MainActivity`, `111` small 1–3 symbol wildcards, `83` heavy 4+ symbol wildcards, `0` zero-match wildcards).
- [x] Project organization audit PASS (`611` production files/resources assigned); all `93/93` `tools/verify_*.py` guards pass.
- [ ] NOT performed in this session: Gradle/Kotlin/JUnit compilation, Android build, Robolectric, Lint, R8/Release, signing/APK and physical-device validation (no Android SDK, Kotlin compiler, Gradle distribution or network in the sandbox).

## Continuation 108 — Stalker paging policy moved to Sources ownership

- Moved the Stalker catalogue paging defaults (`window=3`, `maxPages=40`) out of Main's shared mutable statics into `:feature:sources` as `StalkerPagingPolicy191`; production paging and the compatibility regression test now depend on the feature-owned policy.
- Removed five analyzer-confirmed unused wildcard imports from Main in Cast, Player and Server-management files. (One zero-match import remains in Nova's binding; it is being left untouched pending symbol/compiler confirmation.)
- Preserved existing paging values and dispatch behavior; added a focused policy test and regenerated project/dependency inventories.
- Verification: integrated static runner PASS (101 Python audit/guard tools); architecture contracts PASS (187 checks); Gradle graph PASS (24 modules, 52 edges, 0 cycles). Main-import analyzer now reports 203 references (down from 210 in the immediately preceding snapshot).
- Gradle/Android/JUnit execution for this increment is pending CI; static verification does not prove compilation or runtime behavior.

## Continuation 109 — Cache lifetime ownership moved to Catalogue and Sources

- Moved the smart-catalogue, link, live-link, and Xtream request cache lifetimes from `MainStatics.kt` into feature-owned `CatalogueCachePolicy191` and `XtreamCachePolicy191`.
- Preserved existing values (catalogue 6h, link 2h, live link 5m, Xtream 5m); removed the unused `SMART_CACHE_KEY` global. Production callers now read the owning feature policy objects.
- Added JVM unit tests for these defaults. Integrated static verification PASS (101 Python audit/guard tools); architecture contracts PASS (187 checks); Gradle graph remains 24 modules / 52 edges / 0 cycles. Project inventory now assigns 641 production files/resources with no unknown owners.
- Android/Gradle test and build validation for this increment is pending CI.

## Continuation 110 — Remove Main's last shared statics

- Moved the legacy Kids Mode default PIN into the Settings feature and added a regression test preserving `1234`.
- Moved the once-per-process splash flag from `MainStatics.kt` into a private Main bootstrap session owner, preserving its prior lifetime and behavior.
- Removed `MainStatics.kt` after confirming both globals had no other production callers; there are no remaining `KIDS_PIN` or `SESSION_SPLASH_SHOWN` references.
- Integrated static verification PASS (101 Python audit/guard tools); architecture contracts PASS (187 checks); Gradle graph remains 24 modules / 52 edges / 0 cycles. Gradle/Android CI validation for this increment is pending.

## Continuation 111 — Cancellation during late response-stream registration

- The CI run for continuation 110 found one failure in `CrossSourceSearch191Test.cancellingOneSourceDisconnectsItAndContinuesWithRemainingSources`: a provider cancelled just as its response stream was being registered could synchronously close that stream on the search worker and delay progress to the next provider.
- Changed rejected/late stream cleanup to use the same daemon close path as active cancellation; cancellation no longer performs a potentially blocking stream close on the worker that must continue to remaining providers.
- Focused search ownership guard PASS (15 checks), architecture contracts PASS (187 checks), and module graph PASS (24/52/0). The full static runner also passed (101 audit/guard tools); Android/Gradle confirmation for this fix is pending CI.

## Continuation 112 — Remove an unused cross-feature wildcard

- Removed the analyzer-confirmed zero-match `features.main.navigation.*` wildcard from Nova source adapter scope; all navigation helpers used by the file are provided through its explicit action interface, so the import was not a dependency.
- Remaining `features/* -> features.main.*` imports: 202 (9 explicit, 193 wildcard); analyzer reports no zero-match wildcards.
- Feature binding ownership checks PASS (54 contracts / 8 owners), feature session boundaries PASS, integrated static verification PASS (101 checks). Build/test validation remains pending CI.

## Continuation 113 — Home-to-Main navigation dependency inversion

- Added framework-free `HomeMainRequest191` / `HomeMainNavigator191` contracts to `:feature:home` so the Home presentation and row picker no longer import or instantiate `MainActivity`.
- Moved Activity targeting, legacy intent extras, and `SINGLE_TOP` / `REORDER_TO_FRONT` flags to the Home app composition adapter; preserved the three existing navigation forms (home mode, home action, row auto-search).
- Added a feature unit test and a 5-check architecture guard. Feature contracts, 187 architecture checks, binding ownership (54 contracts / 8 owners), module graph (24 modules / 52 edges / 0 cycles), and integrated static checks PASS (102 tools).
- Cross-feature Main imports reduced from 202 to 200 (explicit MainActivity imports: 9 to 7). CI run `50926014146` passed debug APK, debug+release unit tests, Release/R8, and Android Lint; only existing non-blocking lint warnings were reported.

## Continuation 114 — Offline-download eligibility moved into Domain

- Moved the download eligibility rule (`movie`, `episode`, non-root series, and favorite exclusion) from the Android-facing downloads adapter into `OfflinePolicy148` in Domain.
- Added regression coverage for each eligibility case and extended the downloads architecture guard to enforce delegation and test presence.
- Removed the unused direct `MainActivity` import and corrected the stale comment in `MainDownloads.kt`; cross-feature Main imports now total 199 (six explicit).
- Focused checks pass: offline boundary (20), Home navigation boundary (5), and architecture contracts (187). CI run `50928321542` passed debug APK, standalone-package validation, debug+release unit tests, Release/R8, and Android Lint.

## Continuation 115 — Remove stale Activity coupling from scoped screen adapters

- Removed unused direct `MainActivity` imports from Cast UI, DLNA UI, and Search adapters; updated their old comments to accurately identify the feature-scoped binding contracts.
- Added a guard confirming those screen adapters stay Activity-independent while Cast/DLNA notification services preserve their existing Main activity targets.
- Remaining cross-feature Main imports reduced from 199 to 196 (explicit imports: 6 to 3). Focused ownership checks pass (5 screen-boundary, 15 search ownership, 54 binding contracts), and the integrated static runner passes all 103 audit/guard tools.
- The Gradle/Android CI run for `0c13052` had started its debug build; the next pushed increment requires its own full validation. Local Java/Gradle execution is unavailable.

## Continuation 116 — Catalogue mode selection moved to the owning feature

- Extracted the post-load mode decision from the Main refresh adapter into pure-JVM `:feature:catalogue` policy `CatalogueModePolicy191`.
- Preserved pending-mode priority, current-mode retention, the supported set (`live`, `movie`, `series`, `fav`, `history`), and fallback to `live`; the app adapter still owns refresh activity guards, cleanup, queued-mode reset, UI rebuild, and `setMode` fallback behavior.
- Added feature unit tests for priority, retention, empty/unsupported inputs and a six-check architecture guard. Integrated source verification passes all 104 audit/guard tools; architecture contracts remain at 187 checks and the Gradle graph at 24 modules / 52 edges / 0 cycles.
- Awaiting a fresh CI run for compilation, unit tests, Debug APK, Release/R8, and Lint; local Gradle cannot run without Java.

## Continuation 117 — Panel server lookup moved behind Domain/Data boundary

- Added a framework-neutral Domain contract and immutable result model for resolving the current assigned panel server.
- Moved Firebase Realtime Database HTTP/JSON lookup, blocked-account and missing-assignment validation, numeric legacy server-key fallback, protocol mapping, response-size cap, and timeout behavior into a Data repository. Main refresh keeps account-session access, UI/server model mapping, and its existing load/rollback flow.
- Wired the repository through the Main refresh binding's explicit constructor dependency. Existing assigned-server IDs, current-account lookup (rather than stale login cache), `fb_server_id` commit timing, and unassigned-server fast path remain unchanged.
- Added MockWebServer unit-test source covering successful field mapping, numeric-key fallback, blank account, blocked account, missing assignment, unsupported protocol, and HTTP mapping behavior; added an architecture guard and regenerated source ownership/dependency inventories.
- Static validation: project organization audit PASS (645 files/resources), integrated source runner PASS (105 audit/guard tools), architecture contracts PASS (187), and module graph PASS (24 modules / 52 edges / 0 cycles). `git diff --check` passes. CI run `50933016344` built the Debug APK but found an ordering mistake in the new legacy-key test's request assertions; it was corrected to assert user lookup, numeric server key, then legacy server key. The rerun for commit `e321f70` passed Debug APK build/standalone verification, Debug+Release unit tests, Release/R8, and Android Lint: https://github.com/rabiebobo3/rabietv2/actions/runs/50934226562. APK and Release artifacts were uploaded; local download again failed with blob-storage EOF, so no APK was saved to the workspace.

## Continuation 118 — Queued server activation policy moved to Domain

- Extracted the pure protocol/defaulting policy for the legacy `pending_server` payload into `PendingPanelServerPolicy191`; JSON extraction and Firebase session access remain in the app adapter, and Android resource/type mapping remains at the screen boundary.
- Preserved exact case-sensitive `xtream`/`mac` recognition, unknown-type M3U fallback, MAC-only `portal` fallback when the URL is empty and the field exists, empty resolved-URL rejection, and protocol-specific credential assignments.
- Added Domain regression tests for credentials/name, MAC portal conditions, explicit URL precedence, fallback protocol, and empty URL. Added an architecture guard and regenerated inventory files.
- Static validation: integrated runner PASS (106 Python audit/guard tools), project organization PASS (646 production files/resources), architecture contracts PASS (187), module graph PASS (24/52/0), and `git diff --check` clean. CI run `50937363010` for commit `6b57bba` passed Debug APK/standalone validation, Debug+Release unit tests, Release/R8, and Android Lint: https://github.com/rabiebobo3/rabietv2/actions/runs/50937363010. Lint reported existing warnings only; no failure.

## Continuation 119 — Failover rescue identity moved to Domain

- Moved key/name/alias normalization and exact identity matching for both legacy backup rows and panel rescue rows into `RescueChannelIdentityPolicy191`.
- Kept Firebase `DataSnapshot` decoding and link extraction in the Android adapter, and preserved the existing normalized target, per-row exception isolation, link extraction only after a match, legacy URL fallback, URL ordering, and `backupAddUrl116` filtering.
- Added Domain tests for key/name/alternative-name matching, delimiter handling, Arabic digit normalization, exact-match behavior, and blank targets; updated the existing matcher guard and added a wiring guard.
- Static verification: integrated runner PASS (107 audit/guard tools), project organization PASS (647 production files/resources), architecture contracts PASS (187), module graph PASS (24 modules / 52 edges / 0 cycles). First CI run `50945901344` built Debug APK but failed compiling a typo in one Domain test fixture (`PanelRescueChannelIdentityPolicy191`); corrected it to `PanelRescueChannelIdentity191`. Rerun `50946938861` for `4d4f12a` passed Debug APK/standalone verification, Debug+Release tests, Release/R8, and Android Lint: https://github.com/rabiebobo3/rabietv2/actions/runs/50946938861. Lint reported only existing warnings.

## Continuation 120 — Failover rescue decision ordering moved to Domain

- Added the pure `FailoverRescuePolicy191` decision table and wired `tryBackupForCurrent` to it, while keeping primary-live signaling, request generation/reset effects, playback, Firebase requests, and timeout scheduling in the App adapter.
- Preserved precedence: ineligible channel → current request busy → next cached link → exhausted matches → fetch; a changed channel identity resets stale request state before other actions.
- Added six Domain regression tests and an architecture guard. Static validation: integrated runner PASS (108 audit/guard tools), project organization PASS (648 production files/resources), architecture contracts PASS (187), module graph PASS (24/52/0), `git diff --check` clean. CI run `50951869093` for commit `c21be89` passed Debug APK/standalone verification, Debug+Release tests, Release/R8, and Android Lint: https://github.com/rabiebobo3/rabietv2/actions/runs/50951869093. Lint reported existing warnings only.

## Continuation 121 — Dual rescue source completion ownership moved to Domain

- Moved completion counting, stale-result admission, and timeout-vs-final-result arbitration for the parallel panel and legacy rescue lookups into synchronized Domain owner `RescueSourceCompletionOwner191`.
- Kept Firebase reads, decoding, request validity, playback, and final side effects in the App adapter; failed lookups still count as completed sources, and only one terminal result/timeout can finish.
- Added five tests, including concurrent terminal delivery. The first CI run failed because the concurrency test waited for 64 tasks while only 8 worker threads could reach the barrier; the barrier was corrected and covered by commit `81b720e`.
- CI run `50958860015` passed Debug APK/standalone verification, Debug+Release unit tests, Release/R8, and Android Lint: https://github.com/rabiebobo3/rabietv2/actions/runs/50958860015. Debug and release APK artifacts were uploaded; local retrieval failed with blob-storage EOF, so no APK was saved in the workspace.
- Current static verification passes 110 audit/guard tools, project organization audit (650 production files/resources), architecture contracts (187 checks), and Gradle module graph (24 modules / 52 edges / 0 cycles). This does not close the wider reengineering scope.

## Continuation 122 — Rescue link collection policy moved to Domain

- Extracted the rescue-link acceptance predicate from the Android adapter into `RescueLinkCollectionPolicy191`; the adapter retains mutable-list ownership and diagnostics.
- Preserved the exact existing case-sensitive `startsWith("http")` check and exact-string duplicate suppression, including legacy edge semantics.
- Added Domain unit cases for null/unsupported schemes, HTTP and HTTPS, case sensitivity, exact duplicates, slash variants, and the existing broad `http` prefix behavior; added a wiring/compatibility guard and regenerated the ownership inventory.
- Integrated source verification passes 110 Python audit/guard tools; project organization audit assigns 650 production files/resources; architecture contracts pass 187 checks; module graph is 24 modules / 52 edges / 0 cycles; `git diff --check` passes. CI run `51017886246` for commit `d6a9008` was superseded by the next commit before validation completed.

## Continuation 123 — Stalker episode download request decision moved to Domain

- Moved the decision and identity mapping for Stalker `create_link` lookups from the Downloads Android adapter into `StalkerEpisodeDownloadLinkPolicy148`.
- Preserved exact command-prefix/case checks, episode-only behavior, the `movieId` series extraction, last-colon season extraction, blank-season fallback, and raw stream ID. JSON creation, Base64 and Android URI encoding, network, UI, source guards, and download enqueue remain in the adapter.
- Added Domain tests for request mapping, blank-season behavior, direct-command bypass and incomplete inputs; added a production-wiring guard and listed the new policy in the ownership inventory.
- Integrated static verification passes 111 audit/guard tools; organization audit assigns 651 production files/resources; architecture contracts pass 187; module graph is 24 modules / 52 edges / 0 cycles; `git diff --check` passes. CI run `51018130827` for commit `6c4e0f0` passed Debug APK/standalone verification, Debug+Release unit tests, Release/R8, and Android Lint: https://github.com/rabiebobo3/rabietv2/actions/runs/51018130827. APK artifacts were uploaded but could not be copied locally because the Actions blob download returned EOF.

## Continuation 124 — Source activation ownership moved out of Main runtime

- Moved all three source-activation composition extensions—lease capture, activation invalidation/cancellation, and failover activation notification—from `features/main/runtime` into the Sources-owned App adapter package `features/sources/runtime`.
- Preserved the generation, finishing/destroyed lifecycle, expected-server identity checks, cancellation order, and failover activation behavior. Updated the seven lease graphs, two invalidation graphs, and one failover graph to import the Sources owner; the 14 feature-level call sites remain routed through existing binding contracts.
- Removed the now-empty Main-owned composition file, updated screen-capability and scope inventories, and removed one unused `features.main.runtime.*` import. The lexical Main-import estimate moved from 196 to 195; this heuristic does not imply full Main decoupling.
- Static validation passes 112 audit/guard tools; project organization assigns 651 production files/resources; architecture contracts pass 187 checks; module graph is 24 modules / 52 edges / 0 cycles; `git diff --check` passes.
- After an initial scope-inventory failure (run `51022668098`, before compilation), the inventory was corrected and the expanded source lifecycle move passed CI run `51023568795`: Debug APK/standalone verification, Debug+Release unit tests, Release/R8, and Android Lint all succeeded. Artifacts were uploaded by CI: https://github.com/rabiebobo3/rabietv2/actions/runs/51023568795.

## Continuation 125 — Source cancellation composition moved to Sources

- Moved the App-side `SourceCancellation191` wiring and `cancelSourceRequests` adapter from `features/main/runtime` to `features/sources/runtime`; the Domain coordinator still owns cancellation ordering, and relay/DLNA effects remain injected at the App composition edge.
- Updated composition imports, source-scope inventory, screen-capability mapping, and the existing cancellation/search architecture guards without changing cancellation order or callbacks.
- Targeted cancellation, cross-source-search, screen-graph, source-activation, and organization checks pass; integrated static verification passes 113 guards, organization audit assigns 651 production files/resources, architecture contracts pass 187, and the graph remains 24 modules / 52 edges / 0 cycles. The lexical Main-import estimate remains 195.
- CI run `51027810281` for commit `de8c9bb` reached Debug APK build; it is being superseded by the adjacent portal-composition ownership change below, and cannot validate that follow-up.

## Continuation 126 — Portal host composition moved to Sources

- Relocated `MainPortalComposition191`'s two Android host-composition extensions from `features/main/runtime` into `features/sources/runtime`, beside the Sources-owned activation and cancellation adapters.
- Preserved the weak screen reference, lifecycle checks, narrow `PortalScreenPort191` bridge, Stalker renewal callback, and Cast/DLNA route behavior. Updated both DI graph imports, screen capability/scope inventories, and added a wiring/ownership guard. Removed the now-unused Main runtime wildcard import from the Sources portal binding; the binding contract is now explicitly guarded as Main-independent.
- Targeted portal, cancellation, activation, and screen-graph guards pass; integrated verification passes 113 guards; project audit assigns 651 production files/resources; architecture contracts are 187; module graph is 24/52/0. Gradle/Android CI for the combined update is pending.

## Continuation 127 — Shared Stalker episode identity normalization

- Extracted the common Stalker series/season identifier parsing to `StalkerEpisodeIdentityPolicy191` in Domain and routed both Stalker playback and the previously Domain-owned download-link request policy through it.
- Preserved legacy substring/trim behavior and blank-season fallback (`1`); added Domain unit coverage and a source guard. Integrated static verification passes 114 audit/guard tools. Organization audit currently assigns 652 production files/resources; module graph remains 24 modules / 52 edges / 0 cycles.
- CI run `51028103351` exposed two duplicate source-cancellation inventory rows introduced during the prior source move; Gradle stopped at `verifyMainScreenArchitecture` before compilation. The duplicate rows are removed in this worktree; run logs could not be downloaded (GitHub results receiver returned EOF). A fresh CI run is required for this correction and the identity-policy change.
- Follow-up from run `51028103351`: GitHub check annotations confirmed the failure was solely `verifyMainScreenArchitecture` reporting duplicated `SourceCancellation191` scope rows (not Kotlin compilation). Removed the duplicates and independently reproduced an exact 352-entry scope-inventory match; integrated source verification again passes 114 guards. The correction is staged for a fresh CI run.

## Continuation 128 — Shared Stalker direct-command classification

- Consolidated legacy Stalker direct-playback and failover fallback command classification in Android-free `StalkerPlaybackCommandPolicy191`; episode playback, episode download-link selection, and failover fallback adapters now use the same owner.
- Preserved exact case-sensitive `http`, `ffmpeg`, `rtmp`, and `mms` prefixes; the failover path still strips only `ffmpeg ` and trims only that payload, while returning plain `http` candidates unchanged. Added Domain regression tests and a production-wiring guard; the ownership inventory records the shared identity/command Domain policies.
- Integrated static verification passes 115 audit/guard tools; project organization assigns 653 production files/resources; module graph remains 24 modules / 52 edges / 0 cycles. Local Java/Gradle is unavailable, so JUnit was not run here.
- CI run `51039876354` built and uploaded the standalone Debug APK for `409a970`, but failed one new policy test: the fixture incorrectly expected `httpsomething` to be rejected even though the preserved legacy `startsWith("http")` rule intentionally accepts it. Corrected the test to lock the broad-prefix behavior; production code was unchanged. Release/R8 and Lint did not run after the test failure. The APK artifact is available from that run, though local retrieval through GitHub's blob redirect returned EOF.

## Continuation 129 — Catalogue folder protocol dispatch moved to Domain

- Extracted the protocol decision for opened catalogue folders to `CatalogueFolderPlaybackPolicy191`. Main navigation now dispatches the result through its existing Xtream/Stalker adapters; it retains navigation history, rendering, loading state, server credentials/URL handling, callbacks, and UI behavior.
- Preserved Xtream parent selection for season folders, Stalker season-ID fallback to the current channel ID, session-readiness checks, series-tree routing, and unknown/empty-input no-op behavior. Added Domain route-matrix tests, a production-wiring guard, and registered the policy in the feature ownership inventory.
- Integrated static verification passes 116 audit/guard tools; organization audit assigns 654 production files/resources; module graph remains 24 modules / 52 edges / 0 cycles. JUnit/Android compilation cannot be run locally because Java/Gradle are absent; CI is needed for compiler/test confirmation.

## Continuation 130 — Feature binding contracts isolated from Main implementations

- Removed 81 stale `features.main.*` imports from 29 feature binding contracts. These contracts are now self-contained against Domain, core lifecycle, data-independent types and their feature-owned ports; implementation extensions remain behind the existing App composition wiring.
- Added `verify_feature_binding_main_isolation191.py`, covering all 40 feature binding contracts, and the integrated runner includes it automatically. The lexical Main-import count falls from 194 to 113 (heuristic only; not a full dependency graph).
- Integrated static verification passes 117 audit/guard tools; full architecture contracts and compile remain subject to CI. No runtime behavior or binding signatures changed.

## Continuation 131 — Removed stale Main wildcard imports across feature implementations

- Removed 110 wildcard imports of `features.main.*` from 48 non-Main feature files. These imports exposed only scope extensions whose receivers are Main-owned binding contracts, not the feature-specific scopes used at those call sites; no feature API or runtime statement changed.
- The lexical Main-import inventory dropped from 113 to 3. The remaining explicit `MainActivity` references are confined to Cast notification/provider and DLNA service navigation targets. Added a guard banning wildcard Main imports and allowlisting those three host-class references.
- Integrated static verification passes 118 audit/guard tools. This removes import-level coupling; actual cross-feature callback/port relationships remain inventoried and are not described as fully decoupled. CI compilation is required to confirm removal safety.

## Continuation 132 — MainActivity host references confined to App composition

- Added `MainActivityEntryPoint191` under App composition to provide the Main class name to Cast SDK and create notification content intents for Cast/DLNA services. This preserves the existing `MainActivity` destination and `FLAG_ACTIVITY_SINGLE_TOP` behavior.
- Removed the final direct `MainActivity` imports from Cast/DLNA services and a stale import from a presentation dialog. The feature-side analyzer now reports 0 `features.main.*` imports outside the Main feature; the remaining cross-feature communication is through existing scopes/ports, not wildcard imports.
- Updated boundary guards to allow direct Activity naming only in the app composition host and to preserve Cast/DLNA notification routing. Integrated source verification passes 118 guards; Android compilation/receiver tests remain for CI/device validation.

## Continuation 133 — Core and Presentation separated from Main imports

- Removed 17 stale Main wildcard imports from 12 Core/Presentation/navigation files; shared hosts, view adapters, dialog utilities, and navigation support no longer import screen-feature implementation packages.
- Added a shared-layer import-isolation guard covering 18 files. Integrated static verification passes 119 audit/guard tools; no API or runtime behavior changed by this import-only cleanup.

## Continuation 134 — Live failover probe policy extracted to Domain

- Extracted live mirror candidate rotation, probe query construction, and primary probe URL selection into Android-free `LiveFailoverProbePolicy191`.
- Kept the existing behavior: advance only one mirror slot (even when it is active or has no URL), do not scan ahead, trim mirror URLs, append a unique query token correctly, prefer primary URL over MAC, and retain the legacy case-insensitive broad `http` prefix rule.
- Updated the player recovery adapter to delegate those decisions and added Domain unit tests plus a wiring guard. The integrated static verifier passes 120 audit/guard tools and the ownership audit assigns 656 production files/resources. Local Domain JUnit execution remains unavailable in this environment; CI must compile/run the new tests.

## Continuation 135 — Updated source-cancellation tests for ownership move

- Latest CI run (`51045839767`) built and verified the standalone Debug APK, then exposed four JVM test failures caused by tests still opening the former `features/main/runtime/MainSourceCancellation191.kt` path after the coordinator wiring had moved to Sources runtime.
- Updated the source-ownership, cancellation-wiring, and playlist integration tests to target `features/sources/runtime/SourceCancellationComposition191.kt`, and adjusted the unique-facade filename assertion. No production behavior changed.
- Fresh CI run `51047785354` on commit `171a7d6` passed unit tests (debug + release), standalone Debug APK build/package verification, Release APK with R8, and Android Lint. This closes the stale-path failures; CI lint emitted pre-existing warnings but the workflow passed.

## Continuation 136 — Stalker live route classification centralized in Domain

- Added Android-free `PlaybackRoutePolicy191` and routed both initial playback and recovery reprepare through it instead of duplicating protocol/type checks in the player feature.
- Preserved the case-sensitive `live` type check and exact `movie`/`episode` exclusions; feature code still owns player/source side effects. Added JVM route-matrix tests and a production-wiring guard.
- Static validation and the integrated source audit are being rerun for this continuation. Android/JUnit verification is required from the next CI run.

## Continuation 137 — Active Stalker server matching moved into Domain

- Added `StalkerServerSelectionPolicy191` to own exact active-server id and legacy localized protocol-label matching, replacing the source feature's inline server-list loop.
- Kept the adapter's early empty-id return and pass-through of the existing `R.string.server_mac` label, preserving legacy storage/localization semantics. Added Domain tests for exact/case-sensitive matching, duplicate records, and empty ids, plus a production-wiring guard.
- The previous commit (`95c3a19`) passed CI including Debug, Unit tests, Release/R8 and Lint. This continuation needs a fresh CI build/test run after commit.

## Continuation 138 — Live failover probes moved from Playback to Sources

- Moved mirror-race and return-to-primary probe orchestration out of `features/player/recovery` into the existing Sources failover adapter. Playback heartbeat now requests those actions through the Sources failover binding at the App composition edge.
- Removed the reachability-probe and smart-mirror-index dependencies from the live-recovery scope; Sources now owns the probe contract injection, mirror index, source lease, and failover transition. Data still owns the HTTP probe transport and SourceFeatureSession its lifetime.
- Preserved the request methods/timeouts, one-slot mirror selection, debug reporting, source-lease stale callback suppression, primary-return gates, UI-thread dispatch, and exact failover label. Updated scope inventory and boundary guard.

## Continuation 139 — Source reachability verification moved into Sources

- Moved the live-server verification adapter from Playback recovery into `MainServersScope191`. Bootstrap UI lifecycle retries now route through the Sources binding.
- Removed navigation and server-verification dependencies plus reload/load callbacks from the player recovery scope; Sources retains the same verification lease, reload flags, catalogue reload and Firebase welcome flow. Added an ownership guard and updated scope inventory.
- The first CI compile caught one stale `startLiveVerify` action override in the Sources graph after removing it from `MainServersScope191Actions`. Removed that obsolete override and corrected the ownership guard.
- Final verification: `tools/verify_live_server_verification_owner191.py`, the failover boundary and activation-lease checks, and the integrated 123-tool static suite passed. Organization audit, dependency graph audit, import analysis (`TOTAL_IMPORTS: 0`) and `git diff --check` also passed.
- CI run `51062928376` for the corrected tree completed successfully: Debug APK + standalone package verification, debug/release unit tests, Release/R8 APK, and Android Lint. Its current-source Debug APK is published as the `RabieTV2-debug-CI-standalone` artifact; this sandbox cannot fetch GitHub Actions artifact payloads because the download redirects to a host outside the permitted network allowlist. Do not substitute an older workspace APK.

## Continuation 140 — Remaining Sources/Data and host seams

- `SourceFeatureSession191` now receives the reachability probe through Domain's `ServerReachabilityProbe191`; the Data-backed HTTP implementation is constructed at Main composition and the source session still owns/ closes it. This removes Sources-session → Data implementation coupling.
- Moved the provider-neutral portal playback contract (`SessionKey`, leases, destinations, media kind, credential filtering and handoff gate) from Data to Domain without changing its package or behavior. Cast, DLNA and Sources ports no longer reference the Data portal contract.
- Replaced JSON parser objects crossing Stalker Data ports with an opaque `StalkerPayload191`; parsing and serialization stay inside Data adapters. Moved Stalker episode command JSON/Base64 encoding into Data, and changed episode create-link HTTP dispatch to the injected cancellable transport, preserving the 300-second timeout, retry count, lazy legacy headers, request tag and playback-ticket cancellation.
- Routed logout-to-login destination construction through App composition (retaining NEW_TASK/CLEAR_TASK flags), removing Sources → LoginActivity references and stale imports.
- Moved reusable Android binding-context adapters from the App source tree into `core:lifecycle`; host interfaces/package names and runtime behavior remain unchanged. Added boundary guards and regression tests for the session, portal contract, and episode command encoding.
- Static checks for these seams passed individually. The first CI run (`51069884781`) stopped before compilation because `tools/main-screen-scope-inventory191.txt` still listed the now-removed unused `extractStalkerArray` wrapper; removed that stale inventory row. A fresh CI run is required for Android compile/tests/R8/Lint. The next CI attempt (`51070692609`) reached Kotlin compilation and found two composition receiver labels unsupported in the generated graph plus the new Stalker Data port missing from `MainStalkerScope191`; routed login through `host.context` and added the port to the scope/actions graph. The follow-up run (`51071793170`) compiled and packaged Debug successfully, then the JVM suite exposed one stale expected extension count: the audited inventory is 351 after removal of `extractStalkerArray`, while `FeatureBoundaries191Test` expected 352. Updated that assertion and the current acceptance ledger to 351; rerun CI to confirm tests, Release/R8 and Lint.

## Continuation 141 — DLNA redirect policy moved to Domain

- Moved `MediaRequestPolicy` from Data to Domain; it remains in the same package/API and the Data Portal runtime still consumes it through the existing `data -> domain` dependency.
- This removes the last direct `feature:dlna -> data` edge. Added Domain tests for same/cross-origin header handling, effective ports, malformed URLs, and CR/LF injection. Removed an unused DLNA service import from Cast's proxy service.
- The previous CI (`51074042899`) passed Debug, the complete Debug/Release unit-test batch, Release/R8, and Lint. Continuation 141 is a new unbuilt change and requires fresh CI.

## Continuation 142 — Home-to-Guide capability boundary

- Added `HomePrayerAccess191` to `:feature:home` as a narrow Home-facing contract for prayer timing/location/weather and match fetches.
- Injected the existing `PrayerManager` implementation only from `HomeScreenComposition191`; Home's UI/workflow classes now depend on the Home contract rather than importing the Guide runtime singleton. The match-row UI was subsequently reassigned to Home because it has no other feature consumer; its shared style drawable moved to Core UI.
- Preserved the existing computation, persistence, network request, callback, and UI behavior by delegating each method/property through the app composition adapter.
- Added `verify_home_guide_port191.py`; updated the Home navigation guard and module ownership documentation. Focused Home Guide guard, Home navigation guard, architecture guards, package guard, project inventory, and `git diff --check` pass. Inventory assigns 661 production files/resources; current graph has 512 files, 581 symbols, 177 edges, and zero ambiguous symbols.
- CI for the previous source commit `be700ab` passed Debug APK, Debug/Release unit tests, Release/R8, and Lint. This continuation is newer and still requires fresh CI; no local Java runtime is available in this sandbox.

## Continuation 143 — Home-to-Updates capability boundary

- Added the Home-owned `HomeUpdateAccess191` contract and injected it into `HomePresentation191`.
- Moved Home's direct use of `HomeUpdateBinding191` / `HomeUpdateState191` and update feature extensions to the App composition adapter. The adapter preserves the screen-scoped pending APK state, install permission gate, file-existence gate, clear-before-install ordering, and existing denial toast behavior.
- Added `verify_home_updates_port191.py`; updated the Home ownership note and existing Home/Guide/navigation checks.
- Focused Home Guide, Updates, and Main-navigation guards pass. Current project audit assigns 662 production files/resources; dependency graph scans 513 files, 582 symbols, 177 edges, and 0 ambiguous symbols. Full integrated static verification and fresh CI are pending for this continuation.

## Continuation 144 — Home-to-Downloads entry capability

- Added `HomeOfflineDownloadsAccess191` and routed the Home offline-library button setup through it.
- Moved the direct `OfflineDownloads148` reference out of Home presentation logic; App composition remains responsible for mapping the Home capability to the Downloads implementation. The same context/view and click-to-open behavior are preserved.
- Added `verify_home_downloads_port191.py`; updated Home constructor boundary guards and ownership documentation. Focused guards, full source audit and CI are pending.

## Continuation 145 — Match-row and shared tile ownership correction

- Moved `PremiumMatchRow152` from Guide to Home: repository search showed Home is its sole feature consumer, so Guide no longer owns unrelated Home presentation.
- Moved the reusable `premium_tile152` drawable into Core UI because it is also used by Core's dialog styling and App layouts. Updated the row and dialog builder to reference the correct module-owned resources; visual content and formatter behavior are unchanged.
- Updated architecture/ownership guards and module documentation. The lexical graph falls from 176 to 174 owner edges (514 files, 583 symbols, 0 ambiguous); the architecture verifier now passes 188 checks. Full integrated sweep and fresh CI are required for the latest resource/module move.

## Continuation 146 — Shared Home/Main splash ownership

- Removed Main bootstrap's direct dependency on Home's top-level `WELCOME_SHOWN` flag and eliminated the duplicate Main-only splash-session state.
- Added `WelcomeSplashSession191` to `core:lifecycle` as a synchronized process-lifetime owner for distinct Home and Main admission gates; Main-first still permits Home's legacy welcome, while Home-first suppresses Main's duplicate animation.
- Added lifecycle unit tests for both Home-first and Main-first entry order, plus `verify_welcome_splash_session191.py`. Static verification passed. The first CI attempt (`51107190044`) caught a Kotlin expression-body issue after removing the duplicate state assignment; added an explicit `Unit` result to keep splash presentation behavior unchanged. Corrected CI run `51108297158` passed Debug, Debug/Release unit tests, Release/R8, and Android Lint.

## Continuation 147 — Home navigation moved behind App composition

- Replaced direct Main and Login imports/references to `HomeActivity` with `HomeActivityEntryPoint191` in App composition. Main's return-to-home and settings row-picker continue using `REORDER_TO_FRONT | SINGLE_TOP`; Login continues a plain Home launch followed by its fade transition and finish.
- Added architecture guard coverage for these cross-screen boundaries and updated the generated dependency graph. Lexical graph now reports 515 source files, 583 symbols, 173 owner edges, and zero ambiguous names; project organization audit assigns 665 production files/resources.
- Full static verification passed (`verify_architecture_contracts191.py`: 189 checks; integrated static suite: 129 tools). CI `51113059664` on commit `246d3fa` passed Debug standalone APK, Debug/Release unit tests, Release/R8, and Android Lint. This closes the direct HomeActivity feature references in Main and Login; it does not imply the entire repository's structural migration is complete—remaining cross-feature references in Main/Sources/Player and their binding scopes remain to be reduced under the wider refactoring request.

## Continuation 148 — Downloads entry actions routed through explicit bindings

- Login presentation no longer imports `OfflineDownloads148`; its `LoginOfflineEntryAccess191` capability is injected at the LoginActivity composition boundary. Existing button behavior is delegated unchanged. CI `51118608163` for commit `9230b27` passed Debug package verification, Debug/Release unit tests, Release/R8, and Lint.
- Main settings no longer names `OfflineLibraryActivity148` or constructs its intent. Added `openOfflineLibrary148()` to the Main settings binding actions and implemented it only in `MainScreenUiPresentationGraph191`, preserving the same destination/context.
- Main settings also consumes `kidsModePin191()` / `setKidsMode191()` actions rather than importing Settings feature policy/access implementation; App composition binds those actions to the existing defaults and preference adapter.
- Architecture contracts now assert these capability boundaries. Static verification passes (`191` architecture checks, `666` assigned production files/resources, dependency graph `516` files / `584` symbols / `173` edges / `0` ambiguous, integrated suite `129` guards). CI `51123273635` for commit `02f25d4` passed Debug standalone package verification, Debug/Release unit tests, Release/R8, and Android Lint. Removed additional stale imports from Main settings and Guide PrayerManager; added guards proving they do not reappear. Latest source-only architecture verifier now passes 192 checks; this cleanup still needs CI. The repository-wide structural migration remains open; 173 lexical cross-owner edges remain for prioritization and incremental reduction.

## Continuation 149 — Remove remaining provably unused screen imports

- Source-level usage scan found and removed two exact unused imports: `LoginContinuation191` in Login presentation and `MainActivity` in Main utilities. Also removed stale Player/Playback imports from `PrayerManager` and Cast/Downloads/Sources imports from Main settings in the preceding cleanup.
- Removed direct Downloads-package imports from Main adapter UI/scopes; the existing `canDownload148` / `askDownload148` actions remain the only UI-facing capabilities and their implementations stay in composition. Removed redundant Cast and M3U wildcard imports from the settings binding as well.
- Added architecture assertions against these regressions. Architecture verifier passes 193 checks, project audit assigns 666 files/resources, integrated static suite passes 129 guards, and dependency graph remains 516 files / 584 symbols / 173 edges / 0 ambiguous.
- CI `51132475006` on commit `55fd3fe` passed the standalone Debug package build, Debug/Release unit tests, Release/R8, and Android Lint after these import/capability-boundary changes.

## Continuation 150 — Player heartbeat uses a Guide capability

- Replaced Player watchdog's direct `PrayerManager` call with the typed `checkPrayer191()` action on `MainHeartbeat191Scope191`; App composition binds it to Guide using the same host Activity context.
- Removed stale Search extension imports from Main bootstrap/input; both already invoke Search through their typed binding action surfaces. Added guards for the Search and Guide capability paths.
- These changes remove Player → Guide and Main → Search source-level implementation references while preserving the existing callbacks. Static checks passed: architecture verifier `195` checks, project audit `666` files/resources, integrated suite `129` guards, dependency graph `516` files / `584` symbols / `172` edges / `0` ambiguous. CI `51141525141` for commit `3daaff8` passed Debug APK, unit tests, Release/R8 and Lint; its APK artifact is available on the run.

## Continuation 151 — Main bootstrap and remote scope imports narrowed

- Removed unused Favorites loader imports from Main bootstrap/runtime scopes; the existing Main bootstrap actions still dispatch to the Favorites implementation through composition.
- Removed duplicate imports from Main Input and Remote scopes where their existing action surfaces already provide `showSettingsMenu`, navigation-order actions and Player remote-control actions. No runtime behavior changed.
- A package-symbol scan identified and removed 46 more unused wildcard feature imports from binding scopes across Main, Player, Sources, Catalogue, Cast and DLNA. Added a generic verifier rule to prevent wildcard imports without any referenced symbols in a binding scope.
- Architecture contracts pass `198` checks, integrated static verification passes `129` guards, and the graph remains `516` files / `584` symbols / `172` edges / `0` ambiguous. CI `51153898813` for commit `84ecd55` passed Debug APK/package verification, Debug/Release unit tests, Release/R8, and Android Lint. The run uploaded a current `RabieTV2-debug-CI-standalone` APK. Broader catalogue/source/player migrations remain open.

## Continuation 152 — Catalogue-facing access boundaries for Sources and Player

- Added the narrow `SourceCatalogueAccess191` and `PlaybackCatalogueAccess191` surfaces. Sources no longer imports/depends on Catalogue's `CatalogueScreenState` or `ScreenNavigationState191`; Player no longer imports those UI state classes either. Its workflows now receive only the list, mode, Kids-mode flag, EPG cache, side-expansion id, and load-session flag actually consumed.
- App composition adapts these capabilities to the existing screen-scoped Catalogue and navigation owners; no state ownership or behavior moved. Existing source-load reset, verification reload, Stalker/Xtream kids filtering, playback next/previous, EPG caching, and expansion reset semantics remain delegated to the same mutable objects.
- Added `tools/verify_source_catalogue_access191.py` with 8 checks and updated four affected static contracts to follow the new access names. Also corrected the stale Settings guard to verify that its write is dispatched through the existing Main capability and bound to the Settings session in composition.
- Verification: architecture contracts `198` checks; project ownership audit `668` files/resources; integrated static verification `130` tools; `git diff --check` clean. Dependency graph: `518` files / `586` symbols / `171` edges / `0` ambiguous.
- Initial CI (`51159990391`) caught one wrongly substituted provider in the unrelated `MainSurfaceCoordinator191` binding; restored that binding to the Catalogue state owner and pushed `efedb30`. CI `51160991798` then passed Debug standalone APK/package verification, Debug/Release tests, Release/R8, and Android Lint. The new Debug artifact is `RabieTV2-debug-CI-standalone`, ID `17591636362`, SHA-256 `66719f6412e869b64258f5050ecc1ffd9487faa50ac5169919b096d27c1b4bad` (11,757,504 bytes). The sandbox's artifact download failed with EOF because the GitHub transfer redirects to an external blob host; use the CI run page to retrieve it. Broader structural work remains open.

## Continuation 153 — Main and Catalogue no longer own Sources resource types

- Added `MainSourceRuntimeAccess191` as a Main-owned capability for request queues, generation fencing, network callback, file-picker state, and lifecycle cleanup. Main bootstrap/lifecycle bindings and workflows no longer reference `SourceRequests191` or `ServerScreenResources191`; App composition adapts those operations to the same screen-scoped owners.
- Added `CatalogueSourceRuntimeAccess191` for only the Volley queue and request generations used by Catalogue refresh/staleness checks. Catalogue bindings and reload workflows no longer depend on Sources' `SourceRequests191` implementation.
- Added focused guards (5 checks each) and included them in the automatic integrated verifier. Architecture contracts pass `198`; integrated static suite passes `132`; audit assigns `670` production files/resources; graph is `520` files / `588` symbols / `169` owner edges / `0` ambiguous. The lexical `app-host:main -> app-host:sources` and `app-host:catalogue -> app-host:sources` edges are now absent.
- CI `51165917445` for `010741c` successfully built and verified the standalone Debug APK, then its JVM batch found one stale architecture-test expectation (`SourceOwnershipArchitecture191Test#lifecycleStopsAllOwnedQueues`) still naming the old `sourceRequests191` calls. Updated that test to assert the new Main capability in `d44d428`. The rerun `51168478397` was not started because GitHub Actions reported account payments failed or the spending limit needs increasing; full tests/Release/R8/Lint remain pending.
- The Debug APK artifact from the successful build step is `RabieTV2-debug-CI-standalone`, ID `17594170130`, 11,760,509 bytes, digest `sha256:8fdd1399f401ede93cc20096b0375d219208c7a598130e18f7882e5bfe2aa725`; it contains the production code from `010741c` (same production code as current `d44d428`, which only changes the test assertion). Local Android compilation remains unavailable (no Java/SDK). Remaining Player/Sources references and other cross-owner edges still need scoped reduction.

## Continuation 154 — Player is isolated from Sources request and portal owners

- Added `PlaybackSourceRuntimeAccess191` for Player's narrow queue, request-tag/generation and live-portal preparation needs. `MainPlayer` and `NovaSourceAdapter` no longer depend on `SourceRequests191`; Player no longer sees `Ultimate187Host` or its screen snapshot. App composition owns the adapter and delegates to the existing screen-scoped SourceRequests/portal host, preserving selection generation, request tagging, host synchronization, validity closures and local/failure callbacks.
- Main/Sources, Catalogue/Sources and Player/Sources implementation edges are now all absent in the lexical feature graph. Current graph: `521` files / `589` symbols / `166` edges / `0` ambiguous; Player-to-Sources owner edges: `0`.
- Focused capability guards pass (5 Player checks, 8 Catalogue-state checks, 5 Main-source checks); architecture verifier `198`, integrated static suite `133`, project audit `671`, and `git diff --check` pass.
- GitHub Actions remains blocked: the latest check (`51175543739`) failed before starting because of the repository account payment/spending-limit notice (the same blocker affected `51168611105`). This code batch needs a fresh build after billing is restored; no local Android runtime/SDK is available.

## Continuation 155 — إزالة آخر اقترانات الوحدات الشقيقة

- أُزيلت وحدة `:feature:settings` التي كانت تعمل كواجهة إعدادات مشتركة عابرة للميزات؛ أصبحت `SettingsFeatureAccess191` و`KidsModeDefaults191` في `:core` مع الاختبارات في مهام Core، وظل Domain مالك الجلسة والعقد وData مالك SharedPreferences. أزيل اعتماد App وHome على وحدة Settings من ملفات Gradle وسير CI.
- انتقلت `HomePicksPreferences191` من ملكية Home إلى Favorites لأنها تُستهلك في سير Favorites، وأضاف Favorites اعتماد Core المباشر اللازم لبوابة Shared Settings. بقيت مفاتيح `picks` و`picks_str` وسلوك المزامنة بين الصيغتين دون تغيير.
- نُقل dispatch بين Live/Movies/Series إلى App composition واختباراته إلى App؛ حُذفت اعتمادات Catalogue على وحدات المحتوى، وأصبحت App هي موضع تركيب هذه الميزات.
- أزيل النوع الملموس `PersonalLibraryPreferences191` من عقد Main عبر منفذ `MainPersonalLibraryAccess191` ضيق تنفذه App composition، مع إبقاء واجهة Favorites مستقلة.
- أضيف فشل صريح في محلل الرسم عند ظهور Feature→Feature أو Host→Host شقيق أو Host→Feature شقيق. الرسم الحالي: 525 ملفًا، 596 رمزًا، 148 حافة مرئية إجمالًا، صفر التباس؛ لا توجد أي حافة من الأنواع المحظورة. تدقيق الملكية: 675 ملف إنتاج/مورد.
- اجتاز التحقق المتكامل 133 حارسًا ساكنًا، وعقود البنية 203 فحوص، واختبار حواجز Settings 33 فحصًا، وفحص الحزم 21 جذرًا، و`git diff --check`.
- لم يُنفذ Gradle/Android/Robolectric/R8/Lint أو استخراج APK: Java غير متاح محليًا، وقيود الفوترة في GitHub Actions ما زالت عائقًا معروفًا. لذلك لا يُدعى تحقق Android لهذه الدفعة ولا يوجد APK حديث منها.

## Continuation 156 — نقل منطق مصادقة Login إلى الميزة المالكة

- نُقل `LoginAuthController191` وحالة المصادقة/watchdog من App host إلى `:feature:login`؛ الوحدة تملك الآن التحقق من الاعتماد، جلسة Firebase، استعادة الجلسة وربط إعدادات السيرفر، لا تفضيلات الدخول فقط.
- أصبح `LoginAuthState191.configure` يستقبل SharedPreferences وFirebase DatabaseReference وقارئ DataSnapshot كنقاط حقن؛ App يمرر موائم `firebaseString191` القديم ويحافظ على تطبيع القيم، بينما لا يستورد التنفيذ الجديد `application` أو يعتمد على Activity/View.
- أضيفت تبعيات Login الواضحة إلى Core وDomain وFirebase Database، ونُقل اختبار رفض بيانات الدخول الفارغة إلى اختبارات الوحدة الخاصة بالميزة؛ بقي Home navigation والواجهة وتهيئة Firebase في App composition.
- حُدّثت حواجز Gradle/المصدر لتفرض ملكية Login في الوحدة واختبارها، مع إبقاء العقدة المشتركة للواجهة.
- التحقق الساكن المتكامل مرّ (133 حارسًا)؛ عقود المعمارية 204 checks؛ وفحص الحزم 21 source roots. لا يوجد تحقق Android محلي لغياب JDK/SDK، وCI ما زال غير متاح كما سجل سابقًا.

## Continuation 157 — ضبط ملكية عقد Portal وإزالة تبعيات وحدات غير مستخدمة

- نُقل `PortalScreenPort191` ولقطة حالته من الحزمة المسماة `core.common.contracts` إلى `features.sources.stalker` داخل `:feature:sources`؛ تم تحديث جميع مستهلكي App/DI واختبارات JVM وAndroid، مع إبقاء جهة التركيب الوحيدة في App كما هي.
- حُذفت التبعيات الإنتاجية غير المستخدمة `:data` من `:feature:sources` و`:feature:dlna` و`:domain` من `:feature:guide`؛ مراجعة imports تؤكد أن مصادر Guide لا تستورد Domain، ومصادر Sources لا تستورد Data. صارت حواجز المعمارية تثبت عدم عودتها.
- حُدّث فحص DLNA المركز، توثيق الحدود، سجل التغييرات، جرد الملفات ورسم الاعتماديات. لا تغير في سلوك Portal أو DLNA أو Guide.
- نتيجة التحقق: الفحص المتكامل `bash tools/verify_r5_integrated_source.sh` مرّ بكامل 133 حارسًا؛ عقود المعمارية 204، فحص الحزم 21 جذر مصدر، Portal، Player→Sources، Stalker ports وDLNA boundary كلها تمر؛ `git diff --check` نظيف. مراجعة تبعيات جميع الوحدات feature لم تجد اعتماد مشروع مباشرًا غير مستخدم آخر وفق تحليل imports المحافظ.
- لم يُشغّل Gradle/Robolectric بسبب غياب Java؛ فهذه نتائج ساكنة فقط ولا تثبت الترجمة. ملفات ZIP/SHA-256 غير المتتبعة بقيت كما هي.

## Continuation 158 — إزالة مسارات Firebase/CSV غير المستدعاة من Servers

- راجعت كل مراجع الإنتاج لـ`fetchCloudServers` و`parseCsvAndDisplayCloud` و`fbStr`؛ لم توجد أي استدعاءات، بينما `showCloudServersDialog` الفعلي يعرض رسالة ثابتة فقط. حُذفت محولات Firebase/CSV الميتة (أكثر من 100 سطر) من `MainServerAccountAndCloud191.kt` وإزالة الاستيرادات المرتبطة، دون تغيير السلوك القابل للوصول.
- بقي محلل CSV المحايد واختبارات CSV في Domain. عُدّل الحارس ليؤكد بقاء اختبارات المحلل وعدم عودة جسر UI/Firebase غير الموصول، وحُدّث جرد دوال Main وتحقق فصل Server workflows.
- أظهرت مراجعة مراجع الإنتاج أيضاً أن `logoutToLogin` و`showAccountCheckDialog` ودالتي M3U `getM3UAttr`/`addM3UItem` لا مستهلك لها؛ حُذفت، وأزيلت Actions الخاصة بإطلاق Login وحفظ موضع التشغيل التي لم يعد لها مستهلك. عُدّل scope inventory وحارس Server workflow لتثبيت عدم عودة هذه المسارات اليتيمة.
- اجتازت الحراس المركزة ثم المجموعة المتكاملة كاملة (133 حارسًا)، عقود المعمارية 204، فحص الحزم 21 جذر مصدر، وفحص تقسيم Screen Graph 38 مزودًا/10 ملفات؛ الرسم lexical هبط من 149 إلى 148 حافة، صفر التباس، و`git diff --check` نظيف. فحص Gradle module graph: 24 وحدة، 49 اعتمادًا، صفر دورات. هذه نتائج ساكنة؛ لا ترجمة Android/Robolectric بسبب Java المفقود.

## Continuation 159 — جعل حدود Gradle قواعد تنفيذية

- عُدّل `architecture_module_graph191.py` ليكشف إضافة دورات وحدات أو اعتماد Feature إنتاجيًا على Feature شقيق/App/Data، واعتماد Core/Data/Playback للخارج؛ تظل تبعيات Data في نطاق الاختبارات مسموحة.
- أُدرج هذا الفحص في `verify_r5_integrated_source.sh`، وأضيف `verify_gradle_module_boundary191.py` بحالات اختبار اصطناعية لكل اتجاه ممنوع وبحالة Data الاختبارية المسموحة.
- الرسم الحالي يثبت 24 وحدة و49 اعتمادًا مباشرًا، صفر دورات وصفر حواف إنتاجية محظورة؛ يلزم إعادة المجموعة المتكاملة بعد الإضافة.

## Continuation 160 — Startup composition boundary and catalogue-order policy

- Moved process-wide Settings and Stalker response adapter registration out of `RabieTV2Application` into `application/composition/ApplicationStartupComposition191`; the manifest component and initialization order (`super.onCreate()` before installation) remain unchanged.
- Tightened the architecture contract so production code outside the App composition roots cannot reference concrete Data adapters. `RabieTV2Application` is now a thin entrypoint; Data construction and installation are owned in application composition.
- The preceding commit `068cb1b` removed the unused `OrderPolicy156` App facade and its facade-equivalence test; Catalogue/Main call the pure Domain policy directly. Updated the generated inventory, dependency graph, and architecture documentation; retained Domain policy coverage and the legacy-order regression test.
- Verification: integrated source suite **137** Python audit/guard tools PASS; architecture contracts **204** PASS; project inventory **675** production files/resources with no unknown owners; Gradle module graph **24 modules / 49 direct project edges / 0 cycles / 0 forbidden production edges**; `git diff --check` PASS.
- Local Android/Gradle/JUnit/Robolectric/Lint/R8/APK validation remains unavailable: this workspace has no JDK or Android SDK. GitHub Actions for `068cb1b` was blocked before starting by the repository billing/spending-limit restriction; no APK from this continuation is claimed.

## Continuation 161 — Xtream callback contract ownership correction

- Source inspection found a concrete stale package reference: player, Xtream workflow, and composition code imported `features.sources.stalker.XtreamCallback191`, but the only declaration is the shared Core contract `core.common.contracts.XtreamCallback191`.
- Updated all 17 production signatures/import references across 14 files to consume the existing Core contract. No callback method, dispatch path, or error/success behavior changed; the fix removes Player's dependence on a type falsely attributed to Sources and corrects an unresolved-symbol risk that static ownership checks had missed.
- Added `verify_xtream_callback_core_contract191.py` to require exactly one Core owner, consistent consumers, and no stale package references; regenerated the lexical dependency graph.
- Verification: the integrated source suite passed **139** Python audit/guard tools; architecture contracts **204** PASS; module graph remains **24 modules / 49 direct project edges / 0 cycles / 0 forbidden production edges**; the dedicated callback guard passes **5/5**. Android compilation remains unavailable locally (no JDK/SDK); the last known GitHub Actions run was prevented from starting by the account billing/spending-limit restriction.

## Continuation 162 — Project-local import audit and APK provenance check

- Added `verify_project_local_type_imports191.py` as a compiler-independent early warning for broken explicit `com.rabie.tv2` type imports. It resolves **1,971** project-local type imports across **529** production source files; it supplements rather than replaces Kotlin/Java compilation.
- The existing local `app/build/outputs/apk/debug/app-debug.apk` was inspected and rejected as stale: embedded Gradle output metadata reports `versionCode=134`, `versionName=6.1-clean`, not the current 191 source identity. Its SHA-256 is `8624856d615d19cdd5e4764cbc3d9c06d2958c2aeadd040eadc34e0ecdcae2af`; it was not copied or modified.
- Integrated static suite: **139** tools PASS; architecture contracts **204** PASS; module graph **24 / 49 / 0 cycles / 0 forbidden production edges** PASS; source whitespace check PASS; existing ZIP SHA-256 checks PASS.
- Attempted local build with `./gradlew -PciStandalone=true :app:assembleDebug`; it exits before Gradle starts because neither `java` nor `JAVA_HOME` exists. No Android SDK tools are installed. GitHub Actions run `51300883867` also failed before starting its job because account billing/spending-limit is blocked. No fresh APK can truthfully be delivered until one of these build environments is restored.

## Continuation 163 — Player/Sources import boundary closure

- Audited the remaining 21 Player imports from Sources across 14 files. No Player production file referenced a Sources-owned type, and no Sources source declared extensions whose receiver was a Player binding scope; the active operations were already exposed as Player binding actions/capabilities.
- Removed those 21 unused direct feature-package imports. Player now has **zero** `com.rabie.tv2.features.sources.*` references in its production tree; domain source state and the explicit `PlaybackSourceRuntimeAccess191` port remain intact.
- Added `verify_player_source_import_isolation191.py` to prevent direct imports/qualified references from returning and require the existing Core callback + Player capability wiring.
- Verification: integrated source suite **140** Python tools PASS; architecture contracts **204** PASS; Player/Sources guard **4/4**; project-local type-import audit **1,971 imports / 529 files PASS**; Gradle graph **24 modules / 49 edges / 0 cycles / 0 forbidden edges**; `git diff --check` PASS.
- No Android compile/APK claim: local build still stops before Gradle because Java/JDK is absent; the checked-in-workspace APK was version 134, not 191; latest known Actions failure is the billing/spending-limit block.

## Continuation 164 — Extend Sources boundary to adjacent features

- Follow-up audit found unused Sources-package wildcard imports remaining in Catalogue, Search, Cast and Downloads. Inspected matching source type references before removal; none were consumed by the feature files, and the operations required at runtime already flow through their binding action ports.
- Removed 17 more imports across 14 files in Catalogue (10), Search (2), Cast (3) and Downloads (2). Generalized the feature-isolation guard to cover Player, Catalogue, Search, Cast and Downloads, all with zero direct Sources package references.
- Re-ran integrated static verification: **140** tools PASS; architecture contracts **204** PASS; feature isolation **4/4**; local type-import audit **1,971 / 529**; Gradle graph **24 / 49 / 0 cycles / 0 forbidden edges**; `git diff --check` PASS. Runtime behavior still requires compilation/tests when a valid Android toolchain is available.

## Continuation 165 — Main and DLNA feature boundary

- Repository-wide sweep found unused Sources-package wildcards in Main and DLNA. Verified there were no corresponding Sources-owned type references in these files, then removed 28 unused imports (24 Main, 4 DLNA).
- Expanded the independent isolation guard across every sibling feature directory other than Sources, including Player, Catalogue, Search, Cast, Downloads, DLNA and Main. All scanned non-Sources feature production files are free of direct `features.sources` package references; capability/actions remain bound through their existing explicit seams.
- Integrated static suite remains **140** tools PASS; architecture contracts **204** PASS; local type-import audit **1,971 / 529** PASS; Gradle graph **24 modules / 49 edges / 0 cycles / 0 forbidden production edges** PASS; source diff whitespace PASS. No compilation/build claim.

## Continuation 166 — Current verification and CI availability

- Generalized the Sources-boundary guard to discover every non-Sources feature directory dynamically (**12 directories** currently), rather than maintaining a hand-picked list. All pass with zero direct `features.sources` references.
- Latest tracked source state is commit `39d9862` on `arena/c2a1f0c0-rabietv2`, pushed to origin. Static suite: **140** tools PASS; architecture contracts **204** PASS; local imports **1,971 / 529** PASS; Gradle boundary graph **24 / 49 / 0 cycles / 0 prohibited edges** PASS; ZIP SHA-256 PASS.
- GitHub Actions for `aea49f5` did trigger, but run `51302449414` failed before build job startup because GitHub reports failed recent payments or a spending-limit restriction. No run for `39d9862` appeared in the queried recent runs. This remains infrastructure-blocked; no APK is available from the final source.

## Continuation 167 — Move the Sources screen-session bundle into its owning module

- Moved `SourceFeatureSession191` from the App source tree into `:feature:sources`. The feature now constructs and owns its screen-scoped request resources, server-screen resources, Stalker/Xtream/verification/runtime session state, and the injected reachability-probe lifetime. App still creates the Data-backed probe and supplies the source-change callback from Main composition; no Android host or cross-feature orchestration was moved.
- Moved `SourceFeatureSession191Test` into Sources module tests. Updated Gradle architecture checks, source ownership guards, failover probe checks, and App test readers for the new module path.
- Full static source verification passed **140/140** tools. Architecture contracts: **206**; ownership audit: **681** production files/resources with no unknown owners; R5 graph: **531 files / 600 symbols / 145 edges / 0 ambiguous**; module graph: **23 modules / 51 edges / 0 cycles / 0 forbidden production edges**. Focused session boundary: **8/8**; failover probe boundary: **9/9**; Main session aggregate: **6/6**; `git diff --check` passed.
- Android build and module JUnit execution were not possible: this execution has no Java/JDK (`JAVA_HOME` unset and `java` absent). The move is structurally guarded but remains unverified by Kotlin/Android compilation; wider App host/composition review and final device/release validation are still open.

## Continuation 168 — Move source-runtime capabilities to their feature owners

- Moved the Catalogue-facing source request capability into `:feature:sources`, where the request queue is owned. Catalogue screen bindings receive that narrow public contract through App composition; Catalogue has no Gradle dependency on Sources and does not import `SourceRequests191`.
- Moved `PlaybackSourceRuntimeAccess191` into `:feature:playback`. The feature declares Volley as an API dependency only because the public request capability uses `RequestQueue`; App composition remains its implementation and keeps portal host details private.
- Updated exact symbol allowlisting in the lexical graph: only `CatalogueSourceRuntimeAccess191` and `PlaybackSourceRuntimeAccess191` are permitted as host-to-sibling-feature capability edges. Fixed the graph CLI exit propagation so forbidden-edge findings now fail the integrated runner instead of printing an error and returning success.
- Refreshed the full ownership inventory and architecture map. App now has **203** production sources / **145** host adapters; `:feature:playback` owns 2 implementations, `:feature:sources` 22 implementations/6 tests; local type import check **1,983 / 535**. Integrated static verification **140/140**; architecture contracts **206**; lexical graph **531 / 600 / 147 / 0 ambiguous**; Gradle graph **23 / 51 / 0 cycles / 0 forbidden production edges**.
- No Android compilation or JUnit execution is claimed: Java/JDK remains absent from this sandbox. The app still needs an Android build/release validation; Activities, UI wiring, and App composition remain in the host where their Android responsibilities require it.

## Continuation 169 — Build attempt with an available Java runtime

- Installed a Temurin 17 runtime from the allowed PyPI host to a sandbox cache and verified `java -version`. This package has no `javac`, so it is not a complete JDK; no Android SDK or `android.jar` is installed.
- Tried `JAVA_HOME=<runtime> ./gradlew :app:assembleDebug`. The wrapper could not fetch `gradle-8.5-bin.zip` from `services.gradle.org` and failed with `SSLHandshakeException` before Gradle configuration or compilation. No APK was produced. The current branch's queued GitHub Actions run did not start while observed; it is not a build result for these uncommitted workspace changes.
- The static suite remains the available verification (140 guards); this does not replace compiling the changed modules, running JUnit, or building Debug/Release.
