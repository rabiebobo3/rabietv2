# 189 — existing-path corrections, not a completed provider/device validation

Base: exact delivered188 source archive SHA25639267f3dbbabc6ef2420fbcf5f3807f74281c2e858f33a967b6dca25ebb1b7dc.
User reports188 still slow on opening/fetching, mixed country groups, and a fetch/cache warning. User explicitly rejects patch stacking and asks to preserve architecture.

## Evidence found in188
- MainActivity cold opening called startLiveVerify(false) before the real loader. That function synchronously chained provider probes on a worker, with30s connection/read timeouts, a second attempt and1.5s sleep, then alternate-source probes. MAC probe guessed portal.php under the supplied root, unlike the actual source session endpoint resolver. A failed probe could reject a source before catalogue retrieval; cacheShown failure cleared displayed content. This is a confirmed code path, NOT proof that it is the user's only failure.
- Login checked optional application updates before goHome even though Home independently checks updates asynchronously.
- Grouping classified Arabic countries only; foreign groups were deliberately left mixed in provider order. MainNavigation then applied saved global order AFTER grouping, which could scatter even recognized groups again.
- PortalCatalogueClient parsed the entire js response into a Gson DOM, then serialized each record into a separate list, retaining both representations during parsing.
- The user's exact quoted warning was not located verbatim in188 source. The account-check/refresh error paths were inspected; no claim that the exact user's error was reproduced.

## Changes inside existing components
No production source files were added. Existing app/data/domain boundaries, persisted ChannelRecord schema, UI layouts, signer and package remain.
1. startLiveVerify compatibility entrypoint now invokes actual source loading without the separate guessed probe. Valid displayed cache is not erased by a preliminary connectivity guess. Removed the now-unreferenced probeServer/panelAltIds/serverByIdLive helpers from MainFailover. Playback selection no longer launches that independent catalogue preflight. Actual session/HTTP/catalogue/playback errors remain in their existing handlers.
2. Provider verified status follows parsed nonempty live records, not HTTP reachability. Failure of an optional category index alone is not labeled a failed channel download.
3. Login retains account/password/block/expiry/session checks. Only its duplicate OPTIONAL update gate is removed; Home's background update check remains. No account validation bypass or OTA publication.
4. RegionalGroupOrder now recognizes Arabic and foreign country aliases, codes, flags and localized ISO country names. Explicit provider aliases take precedence. Classification is computed once per label, compiled separators reused, direct flag lookup replaces per-comparison parsing. Country grouping applies AFTER saved order, preserving saved relative order WITHIN a country, not a mixed global order. Labels/IDs untouched. Ambiguous/nonstandard provider names can remain unknown; this is not an assertion of perfect classification of arbitrary labels.
5. PortalJson.catalogue streams one record at a time using JsonReader in the existing PortalNetworkRuntime.kt; it validates records before assembly and persistent commit. Same catalogue routes, response/record bounds, lease checks and cache transaction remain. It handles existing js array/data/categories envelopes, metadata after data, unknown metadata and late error/invalid-record rejection. It is not a larger-bound guess or alternate request cascade.

## Verification scope
Runtime tests compile the ACTUAL data/portal production sources; no independently copied runtime implementation is tested instead. Tests added inside existing test files cover country continuity despite old mixed order, French accents/flags, ISO country coverage, large-index idempotence, early streaming validation before the body is fully consumed, directory arrays and late schema/error failures.

A single comparable generated10094-row JVM fixture (128mheap,2CPU, no network or Android) measured:
188: parser/callback485ms, process peakRSS117608KiB.
189: parser/callback296ms, process peakRSS105140KiB.
This is ONE synthetic run per version, not a statistical benchmark, not app-opening time, not user provider performance and not evidence that network latency disappeared.

Final compile/test/packaging/signature results are recorded separately when completed. Do not infer device acceptance from the build. No actual user-provider/device/admin-panel/Cast/DLNA/offline/rescue execution was performed this turn. Existing Ultimate parity limitations remain. No OTA.

## Final build status
601app +227domain +114actual-runtime tests PASS. R8 initially exhausted550m Java heap;650m same2CPU cap completed release packaging. assembleRelease/lintVital/R8 PASS. Signature and package verification saved alongside APK. This does not change the device/provider limitations above.
