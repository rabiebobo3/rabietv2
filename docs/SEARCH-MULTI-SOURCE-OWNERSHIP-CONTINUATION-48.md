# Search multi-source ownership — continuation 48

## Baseline

- Input: `RabieTV2-191-search-voice-ownership-continuation-47.zip`
- Input SHA-256: `1598415bbfce00f3b86ba3f1bf7f0429da4d36c34db67804bd70679b257581e5`
- Worktree extracted into a separate directory; the reference archive was not modified.
- App identity remains `com.rabie.tv2`, `versionCode=191`, `versionName=10.9-mac148-complete-191`.

## Production path inspection

- `MainSearch.kt` does not invoke `CrossSourceSearch191`. It performs synchronous filtering over the active catalogue snapshot through `CatalogueSearch191`.
- The sole production `CrossSourceSearch191` call site is `NovaSourceAdapter191.novaBuildCross9`, used for Xtream backup-channel lookup during Nova playback recovery.
- M3U, Xtream catalogue, and Stalker catalogue results reach `MainSearch` through the already-loaded catalogue snapshots; this stage did not invent parallel network searches for those protocols.
- Search results are not shared between separate `SearchSession191` instances. The Nova backup lookup has its own selection-generation and cancellation owner.

## Implemented changes

### Cross-source transport ownership

`data/.../CrossSourceSearch191.kt` now has a request cancellation owner that:

- owns the active `HttpURLConnection` atomically;
- supports whole-search cancellation and per-server cancellation by server ID;
- disconnects the active connection immediately on cancellation and closes its registered input stream without blocking the cancellation caller;
- checks request validity before connecting, during body streaming, between individually decoded JSON objects, and immediately before result admission;
- parses the JSON array incrementally instead of constructing a complete `JSONArray` before it can observe cancellation;
- suppresses expected cancellation exceptions while continuing with later servers when only one server was cancelled;
- disconnects and detaches every connection in `finally`.

The existing server ordering, remembered-server-first behavior, URL shape, matching threshold, result cap, timeouts, and maximum response/entry limits are retained. The traversal now avoids an accidental second identical pass when no remembered server is configured; the remembered-first two-pass ordering remains intact.

### Production integration

`NovaSourceAdapter191.novaBuildCross9` now:

- snapshots server credentials/metadata, active server ID, Xtream type, and remaining result capacity before starting its worker;
- gives the worker a dedicated cancellation owner;
- rejects UI delivery unless the selection lease, sequence, channel identity, and cancellation-owner identity still match;
- cancels the old cross-source lookup when a new Nova selection/recovery/Cast transition advances the Nova sequence.

`MainNovaSession191` owns the active cross-source cancellation token. Source-switch and lifecycle cancellation now revoke it in the existing source-cancellation sequence, alongside `SearchSession191` invalidation. No existing cancellation ordering was reordered.

### MainSearch generation admission

`CatalogueSearch191.search` accepts an optional current-generation predicate and checks it throughout normal and voice-suggestion traversal. An invalidated query returns an empty, non-actionable decision rather than partial results. `MainSearch.kt` passes the active `SearchSession191` ticket and checks it again before publishing the decision to screen state.

## Regression coverage added

`CrossSourceSearch191Test` now includes cases for:

- global cancellation while waiting for response-body data;
- cancellation during per-entry scoring, preventing publication;
- an older generation completing after a newer generation and being rejected;
- cancellation of one server while a later server still returns results;
- a failed server not preventing later servers from being searched.

`CatalogueSearch191Test` now includes invalidation during normal catalogue traversal and during voice-suggestion scoring.

## Verification actually performed

- `tools/verify_search_multi_source_ownership191.py`: **PASS, 14/14 source/wiring assertions**.
- `tools/verify_batch_checkpoint191.sh`: **PASS, exit code 0** (existing batch checkpoint suite).
- Full `domain/src/main/kotlin` production source compilation with local `kotlinc`: **PASS**.
- `CrossSourceSearch191.kt` production compilation against the compiled Domain models with isolated Android `Uri` / JSON API stubs: **PASS**. This is a syntax/type-boundary check, not an Android Gradle build.
- Standalone JVM harness for normal and invalidated catalogue generations: **PASS, 3 assertions**.
- Live local-HTTP JVM harness against the production `CrossSourceSearch191` implementation: **PASS**; cancelled one stalled provider, disconnected its active response, and successfully continued to the next provider with exactly one result.
- New Search JUnit/MockWebServer test source syntax/type check against local API-compatible stubs: **PASS**. This checks source compatibility only; it does not execute JUnit or MockWebServer.
- ZIP integrity and SHA-256 are recorded in the delivery notes after packaging.

## Not verified in this environment

The Gradle wrapper attempted to download Gradle 8.5 but the environment could not resolve `services.gradle.org` (`UnknownHostException`). Consequently, the following were **not run**:

- Gradle `:data:testDebugUnitTest` / `:app:testDebugUnitTest`;
- the new MockWebServer/JUnit network regression tests;
- full Android compilation or APK assembly;
- Robolectric, Lint, R8, device tests, or signing-certificate comparison.

These are explicitly not reported as passing. The new tests are included for execution in a Gradle-enabled environment.
