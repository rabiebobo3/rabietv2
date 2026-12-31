# RabieTV2-191 — Stalker bootstrap one-shot delivery (Continuation 69)

## Scope
Continued strictly from continuation 68. This increment hardens the already-extracted `StalkerBootstrapCoordinator191` against duplicate terminal callbacks from a transport adapter.

## Production change
- Added a per-request atomic terminal-delivery gate in `StalkerBootstrapCoordinator191`.
- Applied it to handshake, profile, and settings requests.
- The first success/error outcome wins; a later competing callback cannot advance another stage, schedule a retry, or complete the session again.
- Kept legacy endpoint order, handshake/profile/settings timeout values, retry delay, token decoding, and reconnect completion behavior unchanged.
- Kept Android transport and source-attempt ownership in the existing production adapter.

## Regression coverage
- Added `duplicateTransportTerminalCallbacksAdvanceEachBootstrapStageOnlyOnce` covering success/error races at handshake, profile, and settings stages.
- Extended `verify_stalker_bootstrap_coordinator191.py` and added it to the cumulative checkpoint.

## Verification
- Stalker bootstrap coordinator guard: 8 checks PASS.
- Stalker reconnect coordinator: 10/10 PASS.
- Stalker session attempt owner: 12/12 PASS.
- Full cumulative `tools/verify_batch_checkpoint191.sh`: PASS.
- All 102 Domain Kotlin production sources compiled with Kotlin 1.9.0 / JVM 17.
- Standalone runtime harness: `STALKER_BOOTSTRAP_ONE_SHOT_PASS: 3 stages`.
- ZIP integrity checked after packaging.

## Not run
Gradle/JUnit, Android app compilation, Robolectric, Lint, R8/release packaging, APK signing, DLNA/Cast device integration, and physical-device tests were not run. No APK was produced.

## Remaining architecture work
This is an incremental reliability fix, not completion of the full architecture refactor. Xtream/M3U request and parsing ownership, remaining Playback/Failover extraction, Catalogue/Library/Downloads/Settings integration, DLNA/Cast lifecycle work, MainActivity reduction, and Android-level verification remain open.
