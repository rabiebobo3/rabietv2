# RabieTV2 191 — protocol request cancellation continuation 23

## Immutable source

- Input archive: `RabieTV2-191-unified-protocol-request-leases-continuation-22.zip`
- Input SHA-256: `c62e3ada7fd7c1b67f2592e20524544dd538f6bc8a14d7d21aca883a37498a10`
- Input ZIP was verified with `sha256sum` and `unzip -t` before extraction.
- Work was performed in a separate extracted directory; the input archive was not modified.

## Implemented

- Added the Android-free `CancellableTextRequestTransport` capability and `RequestCancellation191` handle.
- `VolleyCatalogueTransport` and `VolleyStalkerTransport` now expose cancellation for the exact Volley `Request` they enqueue, using `Request.cancel()`; their existing queue, request tag, headers, retry policy, timeout and response delivery remain unchanged.
- Extended `SourceRequestCoordinator191.RequestLease` to own zero or more physical cancellation callbacks. Completing a request retires the lease without cancelling completed I/O. Source invalidation revokes leases and invokes each registered cancellation once, outside the lease lock. A handle registered after invalidation is cancelled immediately.
- Wired the Xtream HTTP adapter and all Stalker transport variants to attach the exact request cancellation handle to the matching protocol lease. Success and error delivery remain generation-gated.
- Wired the existing `SourceRequests191.cancelTagged()` boundary to retire protocol leases after generation advancement and before the existing queue-wide Volley cancellation fallback.
- Kept independent Xtream/Stalker generation counters and concurrent sibling requests. M3U retains its dedicated playlist request owner and downloader cancellation path.
- Added coordinator regression cases for exact-once cancellation, late cancellation registration, and completion without cancellation, plus a dedicated architecture guard.

## Verification performed

- Targeted Kotlin compilation of the new platform-neutral cancellation contract and playlist owner: PASS.
- Targeted Java 17 compilation of `RequestGenerations191` and `SourceRequestCoordinator191`: PASS.
- Both modified Volley transport Kotlin files compiled against minimal Volley API stubs: PASS (adapter syntax/type contract only; not a real Android/Volley dependency build).
- Executable JVM harness: PASS — sibling requests, exact-once cancellation, late registration, completed-request behavior, and 128 concurrent Xtream/Stalker leases.
- Protocol lease architecture guard: PASS (13 checks).
- Protocol generation delivery guard: PASS.
- Protocol request cancellation guard: PASS (9 checks).
- Five coordinator regression methods, including the three new cancellation cases, were compiled and invoked directly with a minimal JUnit assertion stub: PASS (not JUnit discovery).

## Not run / remaining limitations

- Gradle/JUnit discovery, Android compilation, Volley adapter compilation against the real Android dependency graph, Robolectric, Lint, Release/R8, APK/signing, and physical-device tests were not run. The integrated static runner exceeded its 300-second execution window; targeted guards and several other architecture guards were run individually and passed.
- This increment adds exact-request cancellation for Xtream and Stalker HTTP operations, but does not complete the full protocol workflow extraction from Main/Catalogue, nor Stalker Portal authentication/token renewal/session ownership.
- M3U parsing/repository execution and the remaining Catalogue/Search/Favorites/History extraction remain open.
- The complete reengineering is not finished and this archive is not a release-ready APK.
