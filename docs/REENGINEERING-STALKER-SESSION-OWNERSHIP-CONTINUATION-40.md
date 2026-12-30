# RabieTV2 191 — Stalker session replacement ownership (continuation 40)

## Reference and compatibility

- Input archive: `RabieTV2-191-playback-window-continuation-39.zip`
- Input SHA-256: `84b2b1e683d0b930fc3a44692c3cc5aeadd1fe87092049d9228286f5f4fc10b4`
- The 39 archive was retained unchanged; work was performed in a separate extracted worktree.
- `applicationId`: `com.rabie.tv2`; `versionCode`: `191`; `versionName`: `10.9-mac148-complete-191`.
- No persistence keys, manifest configuration, signing configuration, player, Cast or DLNA behavior was intentionally changed.

## Production issue addressed

The common `SourceRequestCoordinator191` already owned cancellable Stalker and Xtream request leases, but its protocol generations advanced only during global source invalidation. Starting a replacement Stalker portal handshake therefore did not itself retire the prior Stalker session's outstanding HTTP requests. A late response from the replaced portal could still pass the same Stalker generation check while the active server identity had not changed.

## Actual changes

1. `RequestGenerations191` now exposes protocol-specific monotonic generation advancement for Stalker and Xtream.
2. `SourceRequestCoordinator191.RequestLease` records its protocol.
3. The coordinator now has a protocol-scoped session lock. Capturing a lease and replacing that protocol's session are serialized, closing the capture-versus-invalidation race.
4. `invalidateProtocolRequests(protocol)` advances only that protocol's generation, snapshots only its active leases, then invokes cancellation callbacks outside the lock.
5. `invalidateStalkerRequests()` is the explicit Stalker session-replacement entry point.
6. The production `performHandshake()` path calls this entry point before beginning a new portal handshake. This physically cancels old Stalker Volley requests through their existing attached cancellation handles while preserving concurrent Xtream requests.
7. Added JUnit regression cases for Stalker-only cancellation, Xtream preservation, replacement session admission and completed-request behavior.

## Verification actually run

- `verify_stalker_session_replacement191.py`: 7/7.
- Focused JVM compilation of `PlaylistRequestOwner191`, `RequestGenerations191`, and `SourceRequestCoordinator191`: PASS.
- Executable JVM lease/cancellation harness: PASS, 5 assertions.
- `verify_source_request_coordinator191.py`: 8/8.
- `verify_protocol_request_cancellation191.py`: 9/9.
- `verify_stalker_bootstrap_coordinator191.py`: 7/7.
- `verify_stalker_catalogue_request_policy191.py`: 6/6.
- `verify_stalker_page_boundary_wiring191.py`: PASS.
- `verify_package_refactor191.py`: PASS, 7 checks.
- `audit_project.py`: PASS, 583 production files/resources assigned; no unknown source owners.
- ZIP integrity and SHA-256 recorded in delivery metadata.

## Not run / not claimed

- The new JUnit test methods were added but the JUnit/Gradle test task was not run.
- A full Domain Kotlin/Java compile attempt exceeded the execution window. Only the focused JVM compilation above passed.
- Android app compilation, Robolectric, Lint, Release/R8, APK packaging, signing-certificate verification, and device tests were not run.
- This is an incremental Stalker request-session ownership improvement, not completion of Stalker end-to-end architecture or the full RabieTV2 reengineering plan.

## Remaining work

- Finish Stalker session state, renewal, catalogue and series paging ownership end-to-end.
- Complete Catalogue/Search/Favorites/History use cases and persistence wiring.
- Complete Settings and Downloads orchestration and cancellation ownership.
- Complete Playback/Failover recovery/reconnect ownership and integration.
- Verify Cast/DLNA receiver/service lifecycles and compatibility.
- Run full Gradle/JUnit/Robolectric/Lint/R8/release/signature/device verification in an Android-capable environment.
