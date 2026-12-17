# R3 continuation — implementation and verification record

## Source and immutable baseline

The only input source was `RabieTV2-191-r3-repair-continuation-source.zip` with SHA-256:

`ecdd69f09340e8bbf8d8e6d8e7ff02dae590002fb2776d161e0f6fdd7f22c028`

An unchanged copy is retained outside the work tree as `RabieTV2-191-r3-continuation-baseline-immutable.zip` with the same digest. Work was extracted from that archive into a separate directory. No r3-earlier or r4 source was used.

No Gradle build files, package identifiers, application ID, namespace, version values, Media3 dependency versions, provider request policies, preference keys, or storage formats were intentionally changed.

## Implemented changes

### Heartbeat scheduling and recovery callback ownership

- `HeartbeatPort191.post` now requires the originating Tick identity.
- Every recovery action created by a Tick is submitted through `HeartbeatTaskOwner191.postOwned`; direct `screen.handler.post { action() }` was removed from the application adapter.
- `postOwned` accepts work only while its originating Tick is the active delegate. It captures the owner's generation at admission, owns the queued callback for cancellation, and checks the captured context at execution.
- The Android adapter captures the current channel object and its ID/name, source ID, and a source activation lease when scheduling. A channel/source switch or Activity destruction invalidates the old action. A later session cannot adopt it.
- The owner executes its final generation/context gate and action under its monitor, making stop/close linearizable with callbacks that have not begun.
- A pending heartbeat Tick is coalesced: repeated scheduling requests do not enqueue duplicates. The next Tick can be queued after the current Tick begins executing.
- `startHeartbeat()` now relies on the owner's atomic start/retire operation rather than a separate stop/start gap. `stopHeartbeat()` still resets buffering state; lifecycle destruction closes the owner.

### DLNA SOAP control cancellation

- `DlnaControlTransport191` now tracks the active HTTP connection for a command ticket.
- `beginCommand()` and `cancelCommand()` retire the previous ticket and disconnect its active connection. A request checks the ticket before admission, after connection creation, after output, and after the response; stale requests return `-1` and cannot publish a late UPnP error code.
- The SOAP service type is captured for the admitted command so a later selection cannot change an already-running command's header.
- `DlnaSend191` receives the command ticket created by the Activity path and uses it for each SOAP control operation. Existing method, headers, 5-second connect/read timeouts, retry count (none), fallback ordering, and SOAP bodies are retained.
- `DlnaCastService` now shuts down the legacy `MovieRelay172` and `MovieRelay174` listeners/entries as well as the live proxy on STOP and `onDestroy`. This closes the listeners and clears relay admission state; it does **not** prove all in-flight movie relay reads are immediately interrupted (see residuals).
- `CastProxyService143.onDestroy` now increments the Cast service generation and clears the pending static readiness callback before unregistering the SDK listener, closing its `CastRelay143`, shutting down its worker executor, and releasing locks. This prevents a destroyed service from retaining/delivering a callback captured by an Activity.
- `CastRelay143` now compares normalized origins (including effective default ports), strips Authorization/Cookie/Cookie2/Proxy-Authorization/Referer/X-User-Agent on cross-origin redirects, never forwards hop-by-hop/Host headers, and rejects HTTPS→HTTP redirects. Same-origin redirects retain the provider headers needed by the existing playback contract.
- `DlnaMediaHttp191` and the live service's `openFollow` now reject HTTPS→HTTP redirects. `openFollow` also resolves relative redirects with `URL(current, location)`, releases the old connection before continuing, and fails closed on missing/too-many redirect locations.

### Source activation and stale-result protection

The existing `SourceRuntime191` remains the actual active-source identity owner. Its setter still invokes `beforeSourceChange` before scope invalidation and identity assignment. `cancelSourceRequests()` invalidates the activation lease, invalidates search, cancels the DLNA command ticket, increments playback-selection generations, and cancels the existing Volley tags. The M3U downloader checks both its load generation and captured source lease before parsing/publishing; Xtream's client and Stalker scoped transport check captured leases on success and failure. Stalker page loads additionally check their page lease.

Added source-domain regression cases cover late A success/failure after B activation (including preserving B's loading ownership) and A→B→A lease non-revival. Existing `ScopedTextTransport191Test` already exercises stale success and error delivery through the actual scoped transport adapter.

## Ownership distinctions and resource ledger

| Resource/state | Creator / owner | Lifetime | Close / invalidation path | Residual boundary |
|---|---|---|---|---|
| Heartbeat recurring task and delayed recovery callbacks | `MainActivity.heartbeatTaskOwner191` (`HeartbeatTaskOwner191`) | Activity playback session / Tick generation | `stopHeartbeat()` on playback/session stop; `close()` on destroy; source/channel context gate for posted recovery | Verified by platform-neutral harness; Android Handler integration not instrumented in this environment |
| Heartbeat state/counters | `SmartPlaybackState191` and existing recovery state holders | Activity instance | reset by existing playback/recovery transitions | State ownership was not consolidated into a new controller |
| ExoPlayer / pending player | `MainActivity` lifecycle adapter | Activity/player lifecycle | existing stop/release order in `ScreenLifecycle191` | Player ownership was not moved; it remains distinct from scheduling and recovery state |
| Active source identity and source activation lease | `SourceRuntime191` in `MainActivity` | Activity source activation | before-change cancellation, lease invalidation, then active ID assignment | Some adapter callbacks have leases; no claim that every asynchronous feature path was exhaustively covered |
| Volley source requests | Existing request queues and `REQUEST_TAG` | Request / active source | `cancelSourceRequests()` calls `cancelAll` on initialized source queues; callback leases gate delivery | Volley queue stop is a separate Activity destroy path |
| M3U download worker and temporary file | `fetchM3U` + `PlaylistLoadIdentity191` | One load generation + source activation | worker checks lease during download; UI callback checks before parse; temp file deleted on accepted/stale/error paths | Worker is cooperatively cancelled at read/check boundaries, not forcibly interrupted |
| Xtream request/cache session | `XtreamSessionState191`, `XtreamApiClient`, `VolleyCatalogueTransport` | Active source activation | captured lease gates admission, cache writes and delivery; request tag cancellation | Provider URL/auth behavior intentionally unchanged |
| Stalker request/session/page state | Existing Stalker session + `SourceActivationScope` + page states | Active source and page request | scoped transport + page lease + queue cancellation | Existing request headers and retry policies unchanged |
| Google Cast SDK listener/session snapshot | Activity-owned `CastSessionOwner191` + `SessionLifecycle191` | Activity listener registration; remote session belongs to Cast SDK | stale listener lease rejected; listener removed on Activity destroy | No real Chromecast device was available; no device claim made |
| DLNA discovery multicast socket | `DlnaDiscovery191.Ticket` | One discovery operation | ticket cancellation/close; Activity destroy closes discovery; multicast lock released in `finally` | Manual-IP probing is bounded by its existing per-request timeouts and checks `closed` between probes |
| DLNA SOAP control connection | `DlnaControlTransport191` + command ticket | One command | next command/source change/destroy increments ticket and disconnects active connection | Movie-specific relay SOAP operations use separate static relay methods and are not fully covered by this transport owner |
| Cast proxy listener, clients, upstream connections, session listener, remote-media callback, executor, wake/Wi-Fi locks | `CastProxyService143` + `CastRelay143` | Foreground Cast proxy service | `onDestroy` retires generation/readiness callback, unregisters SDK callbacks, closes relay clients/upstreams, shuts down executor, releases locks | Cast Relay's active socket/upstream registries are present; no real receiver tested |
| Live DLNA proxy listener, clients, upstream connections | Service-scoped `DlnaProxyServer191` | Foreground `DlnaCastService` | `replaceHandler` closes prior clients; STOP/`onDestroy` calls `stop`; each client closes socket/upstreams | No receiver device was available for end-to-end validation |
| DLNA Wi-Fi and wake locks | `DlnaCastService` | Foreground service session | released on STOP and `onDestroy`, guarded by `isHeld` | Runtime Android service behavior not exercised |
| Legacy `MovieRelay172` listener/entry | Static relay class, service STOP/destroy now invokes `shutdown()` | Movie relay session | listener closed and entry cleared | Active client/upstream socket registry is not implemented; a blocked upstream may remain until timeout/connection failure |
| `MovieRelay174` listener/entry map | Static relay class, service STOP/destroy now invokes `shutdown()` | Movie relay session | listener closed and entries cleared | Active client/upstream socket registry is not implemented; a blocked read may remain until timeout or next entry check |

## Credential and redirect review boundaries

- `MovieRelay174.open` manually follows a bounded redirect chain, rejects HTTPS→HTTP downgrade, and forwards credential headers only while the current target origin equals the original credential origin. It filters header names/values containing CR/LF. Its direct fallback is withheld by `MovieCastCoordinator191` when Cookie, Authorization, or Referer credentials are present.
- `DlnaMediaHttp191` recomputes `MediaRequestPolicy.headers(original, next, supplied)` for each redirect. `MediaRequestPolicy` restricts URLs to HTTP(S), rejects URL user-info, and strips Cookie/Authorization/Proxy-Authorization/Referer/X-User-Agent on cross-origin redirects.
- `CastRelay143` now applies the equivalent cross-origin credential-header stripping, normalizes effective ports for origin comparison, and blocks HTTPS→HTTP downgrade. A standalone local two-server harness verified that the receiver-side redirect target did not receive Authorization, Cookie, Referer, or X-User-Agent while a safe User-Agent remained. Same-origin retention is covered by a new JUnit test source, not executed here.
- The live DLNA proxy uses source URLs supplied to the relay and does not itself forward Stalker Authorization/Cookie headers in `openFollow`; the movie-specific header-aware path has the stricter origin policy above.
- These findings do not certify every provider adapter, playlist child, third-party relay, or redirect chain. In particular, the legacy `MovieRelay172` path accepts the supplied source URL and does not implement the same explicit credential-origin policy as `MovieRelay174`. A real receiver was unavailable, so no claim is made about what a particular receiver can inspect on the LAN.
- Diagnostic paths touched here do not log Authorization/Cookie values. No credentials were added to source or reports.

## Tests added in this continuation

Thirteen JUnit test methods were added/rewritten in source (twelve net new methods; the previous simple source-A success test was replaced by a stronger success/failure/loading-ownership case):

- `HeartbeatTaskOwner191Test`: five tests for queued-action cancellation after stop, old-generation rejection after restart, captured channel/source lease rejection, destroy/close idempotence, and duplicate periodic scheduling.
- `Heartbeat191Test`: one integration-path test routes a real `Heartbeat191` Tick's `post` callback through `HeartbeatTaskOwner191` and verifies stop rejects the pending recovery action.
- `SourceRuntime191Test`: two tests for stale success/failure and A→B→A lease invalidation.
- `DlnaControlTransport191Test`: two tests for disconnecting an in-flight command on cancel and on replacement by a newer command.
- `CastRelay143Test`: two tests for cross-origin credential stripping and same-origin credential retention.
- `DlnaMediaHttp191Test`: one test for HTTPS→HTTP downgrade rejection.

Current source counts in the touched test files: HeartbeatTaskOwner191 10, Heartbeat191 16, SourceRuntime191 5, DlnaControlTransport191 11, CastRelay143 15, DlnaMediaHttp191 7.

The JUnit methods were **not executed** because Gradle 8.5 could not be provisioned (DNS failure). They are test source, not claimed passing tests.

## Executed verification

| Command / check | Exit | Log / artifact | What it proves / does not prove |
|---|---:|---|---|
| `sha256sum RabieTV2-191-r3-repair-continuation-source.zip` | 0 | input digest recorded in delivery SHA file | Exact input archive identity |
| `kotlinc HeartbeatTaskOwner191.kt Heartbeat191.kt -d heartbeat-domain.jar` | 0 | `heartbeat-kotlinc.log`; `heartbeat-domain.jar` | Standalone JVM compilation of the two domain files only; not app compilation |
| `HeartbeatOwnerHarness` (Java harness against compiled domain jar) | 0 | `heartbeat-harness.log` | Runtime checks for start/start, stop/start, stale callback, context invalidation, duplicate scheduling, close idempotence and restart rejection; not JUnit |
| `HeartbeatApplicationPathHarness` (Kotlin harness against actual `Heartbeat191` + owner) | 0 | `heartbeat-app-path-harness.log` | Executes a real Tick that creates recovery work, routes it through the owner contract, stops, and verifies the dequeued callback is rejected; not Android Handler/JUnit |
| `kotlinc ServerRecord.kt SourceActivationScope.kt FailoverState.kt SourceRuntime191.kt` | 0 | `source-runtime-kotlinc.log`; `source-runtime.jar` | Standalone JVM compilation of source activation owner only |
| `SourceRuntimeHarness` (Kotlin harness against compiled source runtime) | 0 | `source-runtime-harness.jar` | Runtime A→B stale success/failure, B loading ownership, and A→B→A non-revival; not JUnit |
| `javac DlnaControlTransport191.java` | 0 | `dlna-control-javac.log`; class output | Standalone Java compilation of control transport only |
| `kotlinc Diag.kt DlnaSend191.kt` against the compiled control transport | 0 | `dlna-send-kotlinc.log`; `dlna-send.jar` | Standalone sender compile using a local diagnostics stub; not app compile |
| `DlnaControlHarness` (Java harness against compiled transport) | 0 | `dlna-control-harness.log` | Runtime cancellation disconnects a blocked in-flight SOAP control connection; not JUnit or Android integration |
| `javac DlnaProxyServer191.java` + `kotlinc MediaRequestPolicy.kt DlnaMediaHttp191.kt` | 0 | `dlna-media-javac.log`, `dlna-media-kotlinc.log`; compiled classes/jar | Standalone compile of proxy transport and media redirect policy only |
| `DlnaMediaRedirectHarness` | 0 | `dlna-media-harness.log`; `dlna-media-harness.jar` | Runtime checks for original-origin credential retention, cross-origin stripping, and HTTPS downgrade rejection; not JUnit |
| `javac CastRelay143.java TsWindow143.java` + `CastRedirectHarness` | 0 | `cast-relay-javac.log`, `cast-relay-harness.log` | Standalone compile and two-local-server runtime check for cross-origin credential stripping; not Android/JUnit |
| `javac DlnaProxyServer191.java` + `kotlinc MediaRequestPolicy.kt DlnaMediaHttp191.kt` | 0 | `dlna-media-javac.log`, `dlna-media-kotlinc.log`; compiled classes/jar | Standalone compile of proxy transport and media redirect policy only |
| `DlnaMediaRedirectHarness` | 0 | `dlna-media-harness.log` | Runtime checks for original-origin credential retention, cross-origin stripping, and HTTPS downgrade rejection; not JUnit |
| `python3 tools/audit_project.py` | 0 | `audit-project.log` | Existing file ownership audit: 386 production files/resources assigned; not behavioral review |
| `python3 tools/measure_main_activity.py` | 0 | `measure-main.log` | Reports 354 depth-1 properties; not proof of modularity |
| `python3 tools/feature_coupling.py` | 0 | `feature-coupling.log` | Reports 10 mutual feature pairs; main↔playback, main↔sources, playback↔sources counts unchanged from the prior R3 continuation baseline |
| `python3 tools/media3_order.py` | 0 | `media3-order.log` | Static call-order report only; not playback/device testing |
| `./gradlew --offline --version` | 1 | `gradle-version.log` | Wrapper requires Gradle 8.5; distribution unavailable locally and DNS resolution for `services.gradle.org` failed |
| `./gradlew --offline :domain:test` | 1 | `gradle-domain-test.log` | Wrapper failed before Gradle startup for the same DNS error; no domain JUnit ran |
| `./gradlew --offline :app:testDebugUnitTest` | 1 | `gradle-app-tests.log` | Wrapper failed before project configuration; no app JUnit ran |
| `./gradlew --offline :app:compileDebugKotlin` | 1 | `gradle-android-compile.log` | Wrapper failed before Android compilation |
| `./gradlew --offline :app:lint` | 1 | `gradle-lint.log` | Wrapper failed before Lint configuration/execution |
| `./gradlew --offline :app:assembleRelease` | 1 | `gradle-release.log` | Wrapper failed before R8/release packaging/signing |
| `./gradlew --offline :domain:test` | 1 | `gradle-domain-test.log` | Wrapper failed before Gradle startup for the same DNS error; no domain JUnit ran |
| `./gradlew --offline :app:testDebugUnitTest` | 1 | `gradle-app-tests.log` | Wrapper failed before project configuration; no app JUnit ran |
| `./gradlew --offline :app:compileDebugKotlin` | 1 | `gradle-android-compile.log` | Wrapper failed before Android compilation |
| `./gradlew --offline :app:lint` | 1 | `gradle-lint.log` | Wrapper failed before Lint configuration/execution |
| `./gradlew --offline :app:assembleRelease` | 1 | `gradle-release.log` | Wrapper failed before R8/release packaging/signing |

Environment inspection: OpenJDK 21.0.12 and standalone kotlinc 1.9.0 are present. Project wrapper requires Gradle 8.5; project plugins specify AGP 8.2.2 and Kotlin 1.9.22. No Android SDK/platform `android.jar`, `sdkmanager`, `adb`, installed Gradle distribution, signing environment variables, or keystore file was found. No network access was available to provision them.

Consequently domain/app JUnit, Android compile, Android Lint, R8/release packaging, APK inspection/signature verification, update-over-install, and real Cast/DLNA device acceptance were not run.

## Closure matrix

| Item | Files / symbols | Owner before → after | Real application binding | Test evidence | Status | Remaining |
|---|---|---|---|---|---|---|
| Heartbeat callback generation | `Heartbeat191`, `HeartbeatTaskOwner191`, `MainHeartbeat191`, `MainLiveRecovery` | Raw main Handler post → Activity-scoped task owner with Tick identity + source/channel lease | `HeartbeatPort191.post` from real Tick routes to `postOwned`; stop/close removes and rejects pending work | JVM compile + runtime harness PASS; JUnit source added but not run | **Implemented and verified — standalone JVM level** | Android main-thread/Handler integration and full JUnit suite unavailable |
| Heartbeat periodic coalescing | `HeartbeatTaskOwner191.postHeartbeat` | Multiple possible queue entries → one pending guarded Tick | Existing Heartbeat191 scheduler adapter | Runtime harness PASS; JUnit source added but not run | **Implemented and verified — standalone JVM level** | Full application scheduling test unavailable |
| Source A→B stale results | `SourceRuntime191`, `SourceActivationScope`, existing M3U/Xtream/Stalker adapters | Existing source runtime retained; callback admission/delivery remains distributed across adapters | Source setter invokes cancellation; leases gate M3U/Xtream/scoped Stalker callbacks; Volley queues cancelled | Existing scoped transport tests + new source tests in source; not run | **Partial** | Audit every non-Volley callback and UI/loading mutation in all source adapters; add end-to-end adapter tests |
| DLNA SOAP cancellation | `DlnaControlTransport191`, `DlnaSend191`, `MainDlna` | Ticket-only UI gate → ticket-owned active connection + disconnect | Actual `DlnaSend191` uses Activity command ticket | Java compile + blocking-I/O harness PASS; JUnit source added but not run | **Implemented and verified — standalone JVM level** | Movie-specific SOAP paths still use separate static transports |
| Cast proxy ownership and redirect credentials | `CastProxyService143`, `CastRelay143`, `MainCast` | Service generation/readiness and relay already service-scoped; destruction now invalidates callback and closes relay resources; redirect credential gate strengthened | `CastRelay143` receives headers from the app and owns client/upstream sets; STOP/destroy closes it | Java compile + local redirect harness PASS; JUnit source added but not run | **Implemented and verified — standalone JVM level** | Android service/session test and real Chromecast acceptance |
| DLNA media redirect policy | `DlnaMediaHttp191`, `DlnaCastService.openFollow`, `MediaRequestPolicy` | Existing origin policy → same-origin credential retention, cross-origin stripping and TLS downgrade rejection | Live service and media adapter use the guarded redirect paths | Existing redirect tests plus new downgrade test source; not run | **Partial** | Exercise actual HTTPS downgrade and redirect chains on Android/receiver |
| DLNA relay stop ownership | `DlnaCastService`, `MovieRelay172`, `MovieRelay174` | Service stopped live proxy/locks; movie listeners could outlive service → service now calls relay shutdown too | STOP and `onDestroy` call both movie relay shutdowns | Source inspection only | **Partial** | Track/cancel active sockets and upstream connections for both movie relays; exercise service restart on Android |
| Cast SDK listener ownership | `CastSessionOwner191`, `SessionLifecycle191`, `MainCast` | Existing Activity owner retained | `onDestroy` closes owner; stale listener lease rejected by domain lifecycle | Existing domain lifecycle tests in source; not run; no real receiver | **Partial** | Android SDK lifecycle and real Chromecast session test |
| Player ownership | `MainActivity`, `ScreenLifecycle191`, playback adapters | Activity-owned Player → unchanged | Existing lifecycle stop/release sequence retained | Static Media3 order report only | **Not migrated / intentionally unchanged** | Requires separate measured lifecycle work and Android playback tests |
| Recovery-state ownership | `SmartPlaybackState191`, `MainLiveRecovery` | Existing Activity-scoped state holders → unchanged | Heartbeat adapter reads/writes those state holders | Domain heartbeat compile/harness | **Partial** | Consolidate only after full consumer and lifecycle review |
| Feature boundaries | main/playback/sources and catalogue adapters | Existing dependencies → unchanged except direct heartbeat scheduling seam | Coupling report still shows 10 mutual pairs and same priority counts | `feature_coupling.py` EXIT 0 is measurement only | **Not completed** | Move actual orchestration/state ownership with all consumers and tests; no rename/accessor-only refactor |
| Home/Login/Library/Offline/Guide/Updates | Existing feature files | Unchanged | No behavioral ownership migration in this continuation | No full feature review/test | **Not executed** | Review only proven ownership defects in a separate verified build environment |
| Release / signing / device acceptance | build config unchanged | No APK owner available | Build not possible | Gradle wrapper fails before project configuration | **Not executed** | Restore Gradle 8.5, SDK 34/build tools, Maven access, approved signing key, device/receiver |

## Overall statement

This is a bounded continuation, not completion of the requested architecture. The unguarded Heartbeat recovery post path is now bound to the actual Tick owner and captured source/channel context. DLNA SOAP cancellation now disconnects the active command connection, and service shutdown now invokes both movie relay shutdown hooks. Source activation already had real lease-based protections and is retained with additional regression cases. Cast listener ownership is already Activity-scoped.

The three priority feature couplings remain unchanged; Player ownership was not moved; the two legacy movie relay implementations still lack a complete active-client/upstream registry; and comprehensive source-adapter, Cast/DLNA receiver, Android build, Lint, R8, and signed Release verification remain open. Do not describe this archive as a completed architecture migration or a release-ready APK.

## Superseding continuation addendum — 2026-12-08

This file records the preceding continuation and its then-current limitations. The next increment has since added `MovieRelaySession191` active-resource tracking and command-scoped SOAP cancellation for MovieRelay172/174, plus active M3U connection cancellation. The earlier statements above that the movie relays did not track active sockets/upstreams and that M3U cancellation was check-only are historical and are superseded by `docs/history/REFACTOR-EXECUTION-R3-FINAL-CONTINUATION.md`. That final report records the exact current source/evidence hashes, harness results, command exit codes, remaining probe/device/build limits, and closure matrix.
