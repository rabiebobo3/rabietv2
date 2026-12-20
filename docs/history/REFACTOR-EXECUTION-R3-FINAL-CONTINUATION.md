# R3 final continuation — implementation and evidence record

Date: 2026-12-08

## Authoritative inputs and immutable copies

The only source input was `RabieTV2-191-r3-continuation-architecture-followup-source.zip` (SHA-256 `bb23bac0231deb38c2ea3b5dc6d3a4ade98a5d4989b5878fcde6041d174b2f34`). The evidence input was `RabieTV2-191-r3-continuation-architecture-followup-evidence.zip` (SHA-256 `52948ce44f8a550e539834461c3e5e8aea884419047c082ff6c9b507a2921876`). Both digests were checked before extraction. Unmodified copies are retained outside the work tree as `RabieTV2-followup-source-baseline-immutable.zip` and `RabieTV2-followup-evidence-baseline-immutable.zip`.

No older r3 archive or r4 archive was used. The source archive is the only base for the changes below.

## Implemented changes

### 1. Heartbeat evidence mismatch and callback ownership

- Corrected the inherited `HeartbeatOwnerHarness.java` expectation: when `postOwned` receives a context whose `contextIsCurrent()` is already false, the callback is rejected **before it is inserted into the main queue**. The old harness incorrectly removed a callback that the current source deliberately never enqueued.
- Recompiled `HeartbeatTaskOwner191.kt` and `Heartbeat191.kt` directly from the authoritative work tree into a fresh `heartbeat-source.jar`. No prior JAR or `.class` file was reused.
- Re-ran the actual `Heartbeat191` Tick path through `HeartbeatPort191.post` into `HeartbeatTaskOwner191.postOwned`. The JVM harness exercises invalid context at admission, context change after admission, stop/restart with a stale dequeued recovery callback, close/destroy with pending work, idempotent close, and single-flight periodic scheduling.
- Existing `HeartbeatTaskOwner191` JUnit source tests continue to cover start/start, stop/start, generation rejection, captured channel/source lease, delayed callbacks, close idempotence and duplicate periodic scheduling. They were not run by Gradle in this environment.
- No Android `Handler`/Looper integration test was run. The JVM scheduler is a test adapter, not evidence of Android Handler integration.

### 2. MovieRelay172 / MovieRelay174 active-resource ownership

Added `MovieRelaySession191`, a per-start relay-generation owner. It owns:

- the listening `ServerSocket` and accept thread;
- the bounded per-session worker executor;
- every accepted client `Socket`;
- every active upstream `HttpURLConnection` used by relay serving;
- every active upstream input stream;
- command-scoped SOAP connections and input/output streams.

`MovieRelay172.prepare` and `MovieRelay174.prepare` now replace and close the prior session before publishing the new generation. Partial construction/start failures close the created session. Each request captures the session and generation that accepted it; stale workers cannot serve or continue copying data after replacement. `shutdown()` is idempotent and closes the listener, clients, streams, upstream connections, SOAP resources and worker executor without waiting for the read timeout.

SOAP control is now command-scoped as well as session-scoped. `beginCommand()` advances a command ticket and cancels the previous ticket's active connection/streams. Source cancellation calls both movie relays' `cancelCommands()`. The application call sites use the tickets: `MainDlna` passes its relay ticket to `MovieRelay172.post`, and `MovieDlnaRuntime191` captures a `MovieRelay174` ticket and includes it in the coordinator's current predicate. A late command cannot publish a result for a newer command.

The local JVM resource harness exercises both relays with blocking local upstream servers: active client/upstream read cancellation on shutdown or replacement, restart after stop, SOAP cancellation on command replacement, repeated shutdown, and invalid-scheme rejection without destroying the currently active 172 relay. The harness does not emulate a real television/UPnP receiver.

`MovieRelay174.probe` is still a pre-session probe. It closes its connection in `finally` and retains the existing connect/read timeouts; its in-flight probe is not registered in the relay session's cancellation set. The coordinator rechecks its operation predicate after probe completion. This is a remaining cancellation boundary, not a claim that every pre-relay network operation is forcibly cancellable.

### 3. Source late-result handling and M3U cancellation

The existing source identity owner remains `SourceRuntime191`; its order remains `beforeSourceChange` cancellation, activation lease invalidation, then active ID assignment. The existing Stalker and Xtream adapters already capture source leases:

- Stalker catalogue/session requests use `legacyStalkerText191()` / `ScopedTextTransport191`; success and failure callbacks are both gated by the captured activation lease. Stalker live and page adapters also check source and page leases before state mutation/render completion.
- Xtream requests use `XtreamSource191` → `XtreamApiClient`; validity is checked at admission, after transport, before cache writes, and before callback delivery. The catalogue loader checks the same captured source lease at each lane transition.
- M3U downloads already use `PlaylistLoadIdentity191` to gate parse/publication. This increment adds an explicit `cancel()` to `HttpPlaylistDownloader`, which disconnects its active `HttpURLConnection` so a blocked read is actively interrupted rather than merely waiting for a later cancellation check. `MainActivity.cancelSourceRequests()` cancels the active downloader, and `fetchM3U` owns/replaces its downloader reference and rechecks the captured load/source identity before starting and before parsing. Stale workers cannot hide the new source's loading state or publish their file.

The source lease harness exercises the actual `ScopedTextTransport191` wrapper for late A success and failure after B and A→B→A non-revival. The M3U harness blocks a read, calls `cancel()`, and verifies disconnect and temporary-file cleanup. Provider end-to-end JUnit tests were not run; no claim is made that every third-party adapter was device-tested.

### 4. Ownership and feature boundaries

The ownership distinctions remain explicit:

- **Heartbeat scheduling:** `HeartbeatTaskOwner191` owns Tick and delayed recovery callback scheduling/cancellation.
- **Recovery state/decision:** `Heartbeat191` plus `SmartPlaybackState191` and existing Activity recovery state own counters and policy. This was not consolidated into a new global controller.
- **Player:** ExoPlayer and pending-player creation/release remain Activity/lifecycle-owned through the existing `ScreenLifecycle191` adapter. Player ownership was not moved to a ViewModel or singleton.

Source activation identity remains in `SourceRuntime191`; transport cancellation and presentation remain in platform adapters. Relay resources now have a concrete per-session owner rather than static listener-only cleanup.

The broader mutual feature dependencies were not reduced in this increment. The measured `main ↔ playback`, `main ↔ sources`, and `playback ↔ sources` mutual references remain 40/27, 33/37, and 25/14 respectively (10 mutual feature pairs overall). This work does not claim full feature-boundary completion or complete MainActivity decomposition.

## Resource ownership ledger

| Resource | Creator / owner | Lifetime | Close or invalidation path | Verification boundary |
|---|---|---|---|---|
| Relay listener and accept thread | `MovieRelaySession191.start` | One relay generation | `close()` on replacement, shutdown or failed start | Local JVM fixture |
| Relay worker executor | `MovieRelaySession191` | One relay generation | `shutdownNow()` on close | Local JVM fixture; no Android service scheduler |
| Relay client sockets | Session accept loop | One accepted HTTP request | Tracked immediately; closed on worker completion or session close | Local JVM fixture |
| Relay upstream HTTP connections | `MovieRelay172.serve` / `MovieRelay174.open` | One relay request/redirect hop | Tracked; disconnected on completion, redirect, exception or session close | Local JVM fixture |
| Relay upstream streams | `serve` methods | One response body/playlist read | Tracked; closed on completion or session close | Local JVM fixture, including blocked read |
| Movie SOAP connection and streams | `MovieRelay172.post` / `MovieRelay174.post` under command ticket | One command | New command, source cancellation or session shutdown closes tracked streams and disconnects connection | Local JVM fixture, command replacement |
| Relay entries / playlist child entries | `MovieRelay172` / `MovieRelay174` generation maps | One relay generation | Cleared on replacement/shutdown; old worker checks captured generation | Local JVM fixture for replacement; playlist-child end-to-end not exercised |
| M3U downloader connection/temp file | `HttpPlaylistDownloader` held by current Activity load | One M3U load/source activation | Source change or replacement calls `cancel()`; finally disconnects; stale/error temp files deleted | Local JVM blocked-read harness |
| Stalker/Xtream request callbacks | Existing Volley transports plus captured source lease | One source activation/request | Source switch cancels tagged queues and revokes lease; callback gate rejects stale success/error | Scoped transport harness and source inspection; Gradle JUnit not run |

## Verification performed against the final work tree

| Command / check | Result | Scope and limit |
|---|---:|---|
| `sha256sum` on both authoritative input archives | PASS | Exact expected source and evidence digests |
| `kotlinc HeartbeatTaskOwner191.kt Heartbeat191.kt ...` | PASS | Fresh compilation from current source; not Android compile |
| `HeartbeatOwnerHarness` | PASS | Corrected invalid-context expectation; JVM owner behavior |
| `HeartbeatApplicationPathHarness` | PASS | Actual domain Tick → port.post → postOwned flow via JVM scheduler adapter; not Android Handler |
| `javac MovieRelaySession191.java MovieRelay172.java MovieRelay174.java MovieRelayOwnershipHarness.java` | PASS | Real relay source compiled with a minimal diagnostics stub; not full app build |
| `MovieRelayOwnershipHarness` | PASS | Local blocking HTTP fixtures for shutdown/replacement/SOAP command cancellation/restart |
| `javac MovieRelayOwnership191Test.java` with annotation-only JUnit stub | EXIT 0 (compile-only) | Verifies the added JUnit test source compiles; does not execute JUnit |
| `kotlinc PlaylistDownloader.kt HttpPlaylistDownloader.kt PlaylistCancelHarness.kt` + `java -jar` | PASS | Current data source; active read disconnected and temp file cleaned |
| `kotlinc` source activation/scoped transport harness + `java -jar` | PASS | Current `SourceRuntime191` and `ScopedTextTransport191` source; generic Stalker transport seam |
| `python3 tools/audit_project.py` | PASS | 387 production files/resources assigned; no unknown source owners |
| `python3 tools/measure_main_activity.py` | PASS | 355 depth-1 properties; measurement only, not architecture proof |
| `python3 tools/feature_coupling.py` | PASS | 10 mutual pairs remain; coupling not reduced |
| `python3 tools/media3_order.py` | PASS | Inventory only; no Media3/MAC148 call order was intentionally changed |
| `./gradlew --offline --version` | EXIT 1 | Wrapper attempted Gradle 8.5 download; `UnknownHostException: services.gradle.org` |
| `./gradlew --offline :domain:test` | EXIT 1 | Same wrapper distribution/network failure before Gradle starts |
| `./gradlew --offline :app:testDebugUnitTest` | EXIT 1 | Same wrapper distribution/network failure before JUnit starts |
| `./gradlew --offline :app:compileDebugKotlin` | EXIT 1 | Same wrapper distribution/network failure; Android compile not run |
| `./gradlew --offline :app:lintDebug` | EXIT 1 | Same wrapper distribution/network failure; Lint not run |
| `./gradlew --offline :app:assembleRelease` | EXIT 1 | Same wrapper distribution/network failure; R8/Release not run |

Environment: OpenJDK 21.0.12 and Kotlin compiler 1.9.0 are available. Gradle 8.5 is not cached; system Gradle, Android SDK, `adb`, and `sdkmanager` are absent; `ANDROID_HOME` and `ANDROID_SDK_ROOT` are unset. DNS resolution for `services.gradle.org` failed. The production signing environment variables (`RABIE_KEYSTORE`, `RABIE_STORE_PASSWORD`, `RABIE_KEY_ALIAS`, `RABIE_KEY_PASSWORD`) are absent. No alternate signing key was created or used.

The added JUnit source methods are three relay lifecycle tests and one M3U active-read cancellation test; existing Heartbeat owner/Tick JUnit source files contain 10 and 16 methods respectively. None of these JUnit methods was executed. The project JUnit suites, Android Handler integration, Android compile, Lint, R8 Release, APK inspection/signature verification, update-over-install, and real Cast/DLNA receiver tests therefore remain unverified. No APK was built or delivered.

## Closure matrix

| Item | Files / symbols | Before → after owner | Actual binding | Test / evidence | Status | Remaining |
|---|---|---|---|---|---|---|
| Heartbeat invalid-context evidence mismatch | `HeartbeatOwnerHarness.java`, `HeartbeatTaskOwner191.postOwned` | Old harness assumed enqueue → corrected harness matches pre-enqueue rejection | Harness compiles against fresh source JAR | Owner runtime harness PASS | Implemented and verified — JVM | Android Handler integration unavailable |
| Tick recovery callback ownership | `Heartbeat191`, `MainHeartbeat191`, `HeartbeatTaskOwner191` | Raw main Handler callback → originating Tick + generation/context-owned callback | `MainHeartbeat191.post` calls `postOwned` | Tick→post→postOwned harness PASS | Implemented and verified — JVM adapter | No Android instrumentation run |
| Movie relay active resources | `MovieRelay172`, `MovieRelay174`, `MovieRelaySession191` | Static listener/entry cleanup → per-generation owner for listener/workers/clients/upstreams/streams | Both `prepare` paths use `MovieRelaySession191`; STOP/replacement closes it | Local blocking socket harness PASS | Implemented and verified — local JVM | Startup-failure injection and real receiver not tested |
| Movie SOAP command ownership | `MovieRelay172.post`, `MovieRelay174.post`, `MovieDlnaRuntime191`, `MainDlna` | Unscoped static post → command-ticket-owned SOAP resources | Application call sites pass/capture command tickets; source cancel calls `cancelCommands` | Local SOAP cancellation harness PASS | Implemented and verified — local JVM | No device/receiver validation |
| M3U active read cancellation | `HttpPlaylistDownloader`, `fetchM3U`, `cancelSourceRequests` | Cooperative check-only worker → current downloader reference + disconnect cancellation | Activity owns one current downloader and cancels on source switch/replacement | Blocked-read harness PASS | Implemented and verified — JVM data adapter | Full Activity compilation unavailable |
| Stalker late callbacks | `ScopedTextTransport191`, Stalker session/catalogue/page adapters | Existing captured source/page leases retained | Scoped transport gates success/error; page lease gates page completion | Generic adapter harness PASS; JUnit source exists | Partial | Provider JUnit and Android queue integration not run |
| Xtream late callbacks | `XtreamSource191`, `XtreamApiClient`, `XtreamCatalogueLoader` | Existing captured source lease retained | Validity checks gate cache writes, callback delivery and lane transitions | Source inspected; JUnit source exists | Partial | Provider JUnit not run due Gradle failure |
| Search snapshot and folder order | `CatalogueScreenState`, `MainSearch`, `MainOrder`, source change callback | Existing presentation owner retained | Existing source-change clear and empty-snapshot restore retained | Earlier tests remain in source; not run in this increment | Partial | Full JUnit run unavailable |
| main/playback/sources feature coupling | Feature adapters and MainActivity | Mutual dependency graph unchanged | No superficial interface migration added | `feature_coupling.py` reports 10 mutual pairs | Not implemented in this increment | Requires separate behavior-preserving boundary work |
| Player and recovery-state ownership | `ScreenLifecycle191`, `MainLiveRecovery`, `SmartPlaybackState191` | Existing owners retained | Scheduling, recovery state and Player release remain distinct | Source inspection and existing harness only | Partial | Broader lifecycle and feature-boundary refactor remains |
| Android build / Lint / R8 / signing | Gradle project | No APK owner/output | Commands attempted but Gradle distribution unavailable | Exact exit codes and logs included | Not implemented / blocked | Requires Gradle 8.5, SDK, network and production signing credentials |

No full architecture completion is claimed.
