# Architecture — migration in progress

This is private trial178, version9.6-architecture-private-trial, prepared at the owner's request for device testing through the private GitHub repository. It is NOT authorized for subscriber OTA publication. The architecture migration remains incomplete; see the pending device and lifecycle acceptance gates below. The previous validated structural checkpoint used version177; this trial changes version metadata only, not production logic.

## Enforced module boundary

`:app` (Android UI/composition/platform engines) -> `:data` (Android storage/network adapters) -> `:domain` (Kotlin/JDK only).

`:app` also depends directly on `:domain` for ports/models. `:data` has no dependency on `:app`; its compile classpath cannot resolve MainActivity.

`domain/src/main/kotlin/com/rabie/tv2/domain/` contains standalone channel/server models, repository/transport contracts, streaming M3U parsing and selected catalogue/session/page/load coordinators. `:domain:check` runs JVM tests and rejects Android/Firebase/Gson/data/Activity dependencies. No `:app` dependency is available to domain compilation.

NEXT DEVELOPMENT CHECKPOINT (not the uploaded private APK178 source): nine platform-independent coordinators/address-preparation components and their108 characterization tests now reside in `:domain` under `com.rabie.tv2.domain.sources`. The Android adapters depend on these domain ports; their production algorithms are unchanged. The separate private178 source/APK remains frozen. This tree retains version178 metadata only until a later reviewed build; do not distribute it under that unchanged code.

The data layer is now a real Android library module, compiled independently. The presentation/platform-engine responsibilities inside `:app` are NOT yet fully decomposed. Data adapters no longer import the root CatalogueStringRequest135/OrderPolicy156 facades: the request implementation lives in data and the pure ordering policy in domain. Existing UI callers retain thin binary-name compatibility facades in app/compat/catalogue. Do not describe this checkpoint as a completed clean-architecture migration.

## Existing compatibility seams

- `MainActivity.Ch` and `MainActivity.Server` retain binary names and extend domain models. Gson persisted fields/defaults are schema compatibility constraints, covered by frozen-model tests.
- `data/storage`: Android preferences, Gson list and JSON ordering codecs.
- `data/catalogue`: scoped ordering, streaming smart-cache codec and file-cache repository. Existing schema, filenames, keys and policies preserved; writes are not newly claimed crash-atomic.
- `data/sources`: M3U HTTP download; Xtream API client, transport, catalogue/episode mapping; Stalker token/session/category/live/page/tree/episode/season mapping adapters.
- `features/*`: legacy screen adapters retain UI dispatch, lifecycle checks, catalogue locks/current state, and engine invocation. Some responsibilities remain here intentionally until individually characterized.
- `core/concurrency`: injected coalescing save worker, preserving legacy scheduling semantics.

## Refactoring rules

Keep UI/button locations, account/download/offline data, engine identities, signing identity, cache formats, source ordering and working Cast/DLNA-channel behavior. No SQL migration, codec/ABI removal or catalogue eviction as a shortcut. Structural extraction is not an unreviewed functional rewrite. Tests characterize partial-input behavior and several legacy quirks; semantic fixes require explicit dedicated tests/review.

Known legacy debt discovered by characterization: the series classifier's non-null primary `series` array assignment skips items lacking that field before intended alternative-array fallback. This behavior is retained in this structural checkpoint, NOT claimed repaired. See StalkerSeriesProcessor and frozen comparison tests.

## Gates and limitations

1. Run domain boundary/tests, app Debug and Release unit tests.
2. Review source changes and persisted-format equivalence; keep no private keystore in source/Git/ZIP.
3. Build/sign the consolidated APK with the existing private key, run R8/package/signature checks.
4. Test on a real device over the installed prior app, without uninstall/data clearing: account/lists, downloads/offline player, Cast switching, DLNA channels and known-supported films.
5. Compare installed footprint and runtime performance on the SAME device; APK size is not installed size.

Unit tests (including Release unit tests) do not run the R8-minified APK or prove actual playback. Firebase/account backend migration is intentionally last and has not been executed. No Google Play readiness, complete security or speed/installed-size reduction claim is made by this architecture checkpoint.

## Runtime failover state ownership

MainActivity holds one private FailoverState<Server> per Activity instance. Eight old internal properties forward to that owner. The owner now issues readiness-only revocable leases: activateServerScoped revokes the preceding lease, captures the new failover lease BEFORE loadData can reenter activation, and ordinary activation releases prior busy/silent flags. Failover-owned activation retains those flags. Destruction revokes leases in addition to the pre-existing cleanup. Invalid readiness polls do not read the catalogue, replay, continue scheduling or perform post-replay/timeout cleanup against a later activation. Normal timing/count/threshold logic and existing valid-scope characterization tests remain unchanged.

This is a deliberate targeted lifecycle behavior change, not mere file organization. The scope applies ONLY to alternative-server readiness polling. It does not cancel downloads, generic network requests, Stalker content/category callbacks or all older direct activeServerId assignments. Atomic lease visibility is not a complete multithreaded state machine. Existing global Handler/Volley destruction cleanup remains. Android lifecycle integration and all activation paths still need real-device/whole-presentation acceptance; domain tests exercise simulated ports, not Activity instances.


## Xtream catalogue activation validity
The activation lease is now also checked by XtreamCatalogueLoader and its screen adapter. This extends the existing activation revision; it does NOT introduce a separate source-load generation. Category and entry responses from a revoked activation cannot parse into screen collections, launch subsequent entry requests, mark ready or signal live failure. Checks after categories/entries handle synchronous reentrant activation. The initial user-info success/error and deferred ready/loading/gallery UI blocks also check their captured activation validity. Normal valid-scope request order and independent lanes are unchanged.

Limits: pending XtreamApiClient transport/cache writes are NOT cancelled or gated; spooled files and cache cleanup policy unchanged. This does not isolate refreshes within the SAME activation, fix all direct activeServerId assignment paths, or guard Stalker/M3U/series-detail callbacks. There is no atomic transaction around parsing or full thread-safety guarantee. Existing lease invalidation on scoped activation/destroy is reused without additional resets. No request URL/TTL/retry/header/timeout/auth validation/backend change. Firebase remains last. Tests are simulated domain ports, not Android lifecycle instrumentation.


## Xtream response/cache activation ownership
XtreamApiClient now accepts an optional validity predicate (default true) and the Activity fetchXtreamApi adapter passes its captured activation lease. Invalid starts do not check connectivity/build addresses/use cache/send requests. Revoked response delivery is suppressed before provider parsing/cache updates; transport/offline/provider errors are gated too. Current activation behavior retains URLs, cache keys/TTL/size threshold, provider validation, transport options and marker handling.

Discarding a stale @catalogue135 response best-effort deletes that disposable response file, following the existing marker ownership convention. @catalogue145 persistent files are NEVER deleted by this discard path. No sweep, eviction, persistent spool policy or global cancellation is added. This guards in-memory Xtream client cache delivery, NOT persistent HTTP-stack writes that may already have happened before delivery. It does not make cache maps atomic against activation racing concurrently with an already-running callback. Same-activation refresh isolation and Stalker/M3U/detail-specific generations remain separate work. No backend/Firebase security migration or device proof.


## Stalker category activation validity
StalkerCategoryRepository now has optional valid predicate(defaulttrue). The Activity category-repository factory captures its current activation lease once, so LIVE genres, MOVIE categories and SERIES categories use the same validity policy already introduced for Xtream. Invalid starts do not send requests; revoked success/error callbacks do not modify category maps or continue the loading chain. Direct decode and each item check validity; after lazy target resolution another check prevents a synchronously reentrant supplier writing into a replacement map. Current-activation URL, parsing precedence/defaults, partial results and success/failure completion behavior remain intact.

This affects category requests ONLY. Stalker handshake/profile/token refresh, live-content response parsing, movie/series page loading and playback-link callbacks are not covered by this increment. No blanket cancellation or protocol/header/token modification. Existing activation revision is reused; no same-activation per-category generation or atomic transaction/thread-confinement guarantee. Old activeServerId direct assignments still need audit. Download/offline/Cast/DLNA/Firebase untouched. Domain-port and JVM repository tests are not physical-device lifecycle acceptance.


## Stalker session handshake activation validity
StalkerSessionCoordinator optionally accepts valid(defaulttrue). It checks each handshake/profile/settings entry, handshake response before/after token decoding, retry scheduling and settings completion. Profile/error fallbacks reenter guarded methods; the SAME coordinator captures its original predicate through retries and follow-up stages. The Activity session factory captures an activation lease and also checks deferred failure UI before invoking failover. fetchStalkerMacPortal captures its lease for deferred offline retry/loading/error UI, preventing an old offline timer from starting a handshake under the next activation.

This does not modify path selection/order, retry delay/limits, request timeout/headers/cookies/token decoding or current valid-session completion on settings error. It guards ACTIVATION lifetime, not concurrent reconnect attempts within one activation. Stalker content/live/page callbacks already in flight remain a separate audit; no full source-session isolation claim. No global cancellation, download/offline/Cast/DLNA/Firebase/backend change. Checks are not atomic transactions across concurrent activation/token writes. Android deferred UI wiring is compiled and source-reviewed, not device-instrumented.


## Stalker content-chain activation validity
StalkerContentCoordinator now accepts optional valid(defaulttrue), guards load entry, each request/dispatch launch and each supplied completion/deferred action at execution time. The screen fetchStalkerContent entry captures the existing activation lease once and supplies it. This covers foreground genres->live->movies->series orchestration, pending/stage updates from stale callbacks and silent1500ms top-up/post chains. Existing current-scope ordering, early-live mode, exception/partial completion policy and delay remain unchanged.

This is orchestration ownership, NOT cancellation of StalkerLiveRepository parsing or movie/series page responses: those can still mutate their own entry collections until separately guarded. Checks are dispatch/callback boundaries, NOT atomic protection against activation/reentry partway through a running callback. It does not scope concurrent refreshes/reconnects within one activation or fix all direct activeServerId assignments. No downloads/offline/Cast/DLNA/network protocol/Firebase/backend change. Device/full-presentation acceptance remains outstanding.


## Stalker movie/series page activation ownership
StalkerPageRepository accepts explicit valid predicate and retains its old two-argument/trailing-entry-factory constructor(valid=true). Load start, response, per-item mapping/order/filter/duplicate boundaries, progress and finish check activation validity. Movie/series page screen entries capture the existing activation lease, pass it to the repository and check queued UI pumps again at execution. Stale responses/errors no longer emit entries or advance the new activation's page counters through finish. Mapping fields, ordering, duplicate/kids policy, URL/page parameters, page-length14 stop logic, current partial-result/error completion and transport configuration are unchanged.

This is activation lifetime only, NOT generation isolation between different categories or reloads within the same activation. emit writes are not atomic against concurrent activation while already executing; entries validly emitted before revocation remain. Live-channel repository parsing and playback/detail callbacks are still separate work. No lazy file-backed sequence is introduced or modified by these JSON page handlers. No broad request cancellation/download/offline/Cast/DLNA/Firebase change. JVM tests/source/compile checks do not replace on-device lifecycle acceptance.


## Stalker live-entry activation validity and cooperative spool closure
StalkerLiveRepository now accepts explicit valid with its original three-argument constructor retained(valid=true). The live-screen adapter passes ONE activation lease both to the repository and to CatalogueJson135's new two-argument elements overload. Invalid start/error/completion is suppressed; response processing skips mapping/emission when revoked and checks factory/genre/order/filter boundaries.

A consumer must NOT break out of a resource-owning Kotlin Sequence suspended at yield. The repository instead continues iteration without mapping/emission after revocation; the scoped CatalogueJson135 producer checks validity when resumed and returns from inside try/use/finally, closing the reader and disposing only @catalogue135 temporary files. @catalogue145 persistent cache is retained. Other finite supplied sequences are drained to completion without mapping/emission so their finally can run. The old elements(json) overload remains and delegates with valid=true; valid-scope parsing/envelope/deletion rules are unchanged. No per-item list materialization or whole-response buffering was added.

Limits: cooperative scope closure requires resuming the iterator; arbitrary callers abandoning elements(json) mid-yield and pre-existing current-scope mapper exceptions are NOT solved by this change. Existing partial-result exception behavior is preserved. This is activation validity, not same-activation refresh generations or atomic emit/state transactions. Already validly emitted items remain. Playback/detail callbacks, direct activeServerId assignment coverage and full presentation/device acceptance remain separate. No playback-engine/Cast/DLNA/download/offline/Firebase/backend or transport-protocol change.


## Full application lint inventory and targeted Android23 compatibility fixes
A full :app:lintDebug run (not just data lint) failed with169errors/468warnings. Reports archived without adding lint baseline/disable/suppression. Initial error groups:143Media3UnsafeOptInUsageError,12UseAppTint,8NewApi,2MissingPermission,and1each MissingSuperCall/ImpliedTouchscreenHardware/MissingLeanbackSupport/MissingPrefix. These are static findings, not169confirmed device crashes. Existing tests/R8 success never implied full lint cleanliness.

This increment changes only4reported code sites in3files: HomeActivity installer-result callback checks SDK>=26 before canRequestPackageInstalls (older devices retain initial permission=true); server deletion uses Kotlin MutableList.removeAll(predicate) instead of API24Collection.removeIf; PrayerManager's two last-known-location probes explicitly catch SecurityException before the existing general Exception catch, retaining existing fallback/denied-permission behavior. No permission requested/added, no location provider ordering or prayer-city fallback changed. Server deletion keeps same list identity, predicate, survivor ordering and persistence sequence. No engine/Media3 opt-in/resource/layout/manifest/network policy change. The remaining findings remain visible and must be reviewed, not suppressed to force green. Tests do not simulate Android SDK installer/permission branches; actual compiled guard/collection call and full lint before/after are separately checked. Real API23/API26+ device acceptance remains outstanding.


## Source activation ownership independent of failover
SourceActivationScope is now the independent framework-free owner of revocable activation identity. MainActivity owns one scope and injects it into FailoverState; failover compatibility readinessLease/invalidateReadiness delegate to that same scope. Source repositories/screen adapters now ask sourceActivationLease, not a misleading failover-readiness helper. Activity destruction invalidates the source scope directly. Existing explicit activation/reset behavior is unchanged; source identity is not owned by the failover flags anymore.

The activeServerId property setter calls sourceChanged(previous,next) before assignment. Different IDs revoke old leases for direct changes/deletion as well; equal-ID assignment does not revoke. Explicit activation still invalidates for same-ID reactivation. Central setter adds NO flag reset, reload, persistence, network or clock behavior. Scoped activation may invalidate twice on a different ID (setter then explicit activation), but captures its lease only after both and before loadData, so this does not revive or publish an intermediate scope. Initial property backing-field initialization does not call its setter. This is a deliberate local lifecycle coverage extension; no Firebase/backend callback body/protocol changed.

See ARCHITECTURE-ACCEPTANCE.md for comprehensive completion requirements. Atomic identity visibility is NOT an atomic cache/token/emit transaction; same-activation category/refresh/reconnect generations remain unspecified. Existing sequence mapper-exception/abandonment and playback/detail/presentation/device debts remain visible. Full app lint remains an independent failing gate, not solved by this owner extraction.


## Catalogue presentation state ownership
CatalogueScreenState<T> now lives in the app's presentation/catalogue package (NOT domain/data). MainActivity owns one private instance; its old currentItems/historyStack/currentCat/currentMode/currentPid properties are direct getter/setter adapters. Defaults remain ArrayList/Stack/empty/live/root. Old call sites, navigation/rendering method bodies, collection identity/replacement/aliasing, arbitrary legacy string values, persisted keys and operation ordering are unchanged. No validation/reset/copy/observer/thread/persistence/lifecycle policy is introduced.

This is a presentation ownership boundary, NOT a complete presenter/ViewModel or immutable screen-state architecture. Rendering and many extension functions still depend on Activity. No navigation/back-stack policy or UI/button/layout change is implied. Source activation and failover owners remain separate. Tests cover defaults, independent owners, list/Stack/item identity, LIFO, aliases, arbitrary string values and independent assignments. Full lint and physical-device acceptance remain separate gates.

## Final R3 continuation — 2026-12-08

`MovieRelaySession191` now owns the full active resource set for each MovieRelay172/174 generation: listener, accept thread, workers, client sockets, upstream connections/streams, and command-scoped SOAP resources. Replacing a relay or shutting it down closes the generation; a command ticket prevents old SOAP work from publishing into a later command. M3U downloads now have an explicit active-connection cancellation path on source change. Heartbeat harness evidence was corrected and recompiled from current source, with the Tick→post→postOwned path exercised on a JVM scheduler adapter.

The broader main↔playback↔sources coupling is unchanged. Heartbeat scheduling, recovery state, and Player ownership remain separate. See `docs/history/REFACTOR-EXECUTION-R3-FINAL-CONTINUATION.md` for the closure matrix, resource ownership ledger, exact command logs, and limitations. Gradle 8.5/Android SDK/signing prerequisites were unavailable; no project JUnit, Android compile, Lint, R8 Release, APK, or real receiver validation is claimed.
