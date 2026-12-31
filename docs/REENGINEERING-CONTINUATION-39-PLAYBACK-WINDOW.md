# RabieTV2 191 — Continuation 39: live recovery policy extraction

## Input integrity and identity

- Input: `RabieTV2-191-batch-verification-continuation-38.zip`
- Input SHA-256: `d89c66f7ee03e78dc358ff2b5d1d54f93a5a17056fbbb296540ba5f9ee1ee424` (verified before extraction)
- Input ZIP CRC/integrity: `unzip -t` passed.
- Worktree was created separately; input archive was not modified.
- Identity retained in `app/build.gradle`: `com.rabie.tv2`, versionCode `191`, versionName `10.9-mac148-complete-191`.

## Actual production change

The live-watchdog's rolling-window/cooldown/rescue decision was still implemented as mutable Activity-feature state in `MainLiveRecovery.kt` and `MainRecoverySession191.kt`. It is now owned by the Android-free Domain class `LiveRecoveryWindow191`.

- Domain policy owns channel-key reset, the 7,000 ms cooldown, the 120,000 ms rolling window, and the three accepted-event rescue threshold.
- `MainRecoverySession191` owns one instance per screen session.
- The production `recoverLive135()` path calls the Domain policy and maps its three decisions to the same existing behavior: suppress during cooldown, reprepare the current source, or try the existing rescue URL before falling back to reprepare.
- Android scheduling, loading UI, Media3 operations, and backup URL execution remain in the Android feature adapter.
- The existing playback-generation lease still gates delayed and immediate recovery effects. No package/version/persistence key/manifest/signing configuration was changed.

## Verification actually run

- `tools/verify_playback_recovery_wiring191.py`: PASS, 13 checks, including production delegation, screen ownership, legacy constants, and removal of the old mutable counters.
- `tools/audit_project.py`: PASS, 583 production files/resources assigned; no unknown source owners.
- `tools/verify_package_refactor191.py`: PASS, 7 checks.
- Playback command owner: PASS, 11 checks.
- Playback player owner: PASS, 9 checks.
- Playback feature session: PASS, 4 checks.
- Playback surface owner: PASS, 6 checks.
- Main feature sessions: PASS, 6 checks.
- Sources/Playback Activity isolation: PASS.
- Standalone Kotlin compilation and executable policy harness: PASS (8 assertions).
- Focused Kotlin compilation of `PlaybackCommandOwner191`, `PlaybackPlayerOwner191`, `PlaybackSession191`, and `LiveRecoveryWindow191`, followed by a generation-lease/policy integration harness: PASS (5 assertions).

## Not run / not claimed

- The new JUnit test source was added but JUnit/Gradle did not run; no cached JUnit jar was available for direct execution.
- A full Domain compilation attempt exceeded the execution window; it is not reported as passing for this continuation.
- Android app compilation, Robolectric, Lint, Release/R8, APK packaging, signing-certificate verification, and phone/Android TV tests were not run.
- The broader requested reengineering remains incomplete: full Stalker session renewal/workflow, remaining Catalogue/Search/Favorites/History persistence and use cases, Settings/Downloads orchestration, complete Playback/Failover recovery and reconnect ownership, and Cast/DLNA receiver integration still require work.

This archive is a real incremental production change, not the final comprehensive architecture or a release-ready build.
