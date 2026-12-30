# RabieTV2 191 — Reengineering continuation (2026-12-14)

## Input and preserved identity

- Input source archive: `RabieTV2-191-Reengineering-Continuation-2026-12-14.zip`
- Input SHA-256: `863dc31bca523a3263046fa5497c29b8645c38f643f1d29f2bc8fe221944c592`
- `namespace` / `applicationId`: `com.rabie.tv2`
- `versionCode`: `191`
- `versionName`: `10.9-mac148-complete-191`
- No Gradle build, APK build, signing, or release operation was run.

## Implemented in this continuation

### Playback recovery no longer owns HTTP transport

- Added the platform-neutral `domain.sources.ServerReachabilityProbe191` contract.
- Added `features.sources.servers.HttpServerReachabilityProbe191` as the HTTP implementation. It preserves the two existing probe methods and their timeouts: mirror race uses `HEAD` with 5s connect/read timeouts; primary-server recovery uses `GET` with 4s connect/read timeouts.
- Injected the probe through `MainLiveRecoveryScope191` from the application composition root.
- The screen composition owns the adapter and closes it during destruction.
- The adapter tracks active `HttpURLConnection` instances, disconnects them on close, rejects submissions after close, and suppresses callbacks after teardown.
- Both recovery callbacks revalidate the captured source activation lease before updating UI or switching servers. A result from an earlier source cannot trigger a late primary-server switch.
- Removed direct HTTP transport imports and source-server implementation imports from the playback recovery implementation/scope.

## Verification evidence

- Project organization audit: **PASS**, 542 production files/resources assigned; no unknown owners.
- Feature dependency graph: **PASS**, 403 files, 452 symbols, 91 edges, 0 ambiguous edges.
- Existing architecture guards: **PASS**, all 21 `verify_*191.py` checks, including the new failover-probe boundary guard (7 assertions).
- Domain Kotlin/JVM source compilation: **PASS**, all 82 Kotlin source files compiled with `kotlinc -jvm-target 17`; warnings remain in legacy sources.
- Probe contract + HTTP adapter compilation: **PASS**.
- Local HTTP behavioral harness: **PASS** for `HEAD` and `GET` status handling, in-flight cancellation/callback suppression after close, and rejection after close.
- New JUnit test source syntax compilation: **PASS** against compile-only JUnit stubs. The JUnit runner itself was not run.
- ZIP integrity is checked on the delivered archive.

## Remaining work not claimed as complete

This is a substantive architecture continuation, not a claim that every application boundary is fully re-engineered. The following still require further implementation and/or unavailable integration environments:

- Further reduction of the remaining Main/application orchestration dependencies and the remaining mutual feature coupling between Main, Sources, Playback, and Catalogue.
- Full Android compilation and app-level integration tests.
- Execution of the new JUnit tests through Gradle, Robolectric, Android Lint, and Release/R8 checks.
- Real Cast receiver and DLNA renderer/service lifecycle acceptance, including device-level playback and cancellation tests.
- Android TV remote/focus and full application regression testing on physical devices.

No successful build, APK, receiver test, device test, or production-signing result is implied by the source-level evidence above.


## Follow-up: source-session resource ownership

- Moved the per-screen `ServerScreenResources191` and `HttpServerReachabilityProbe191` construction into `SourceFeatureSession191`.
- The composition root now exposes compatibility getters that delegate to the source session, rather than constructing and separately closing source resources itself.
- `SourceFeatureSession191.close()` closes the reachability adapter and then dismisses source-screen dialogs even if one close operation fails. The screen composition calls the source-session close once during teardown.
- Extended `verify_failover_probe_boundary191.py` to enforce this ownership boundary and prevent direct resource construction/closing from drifting back into the composition root.
- This is a real ownership move, not a package rename or import-only cleanup. Runtime/Android lifecycle behavior still requires Android compilation and device validation, which remain outside this source-only pass.
