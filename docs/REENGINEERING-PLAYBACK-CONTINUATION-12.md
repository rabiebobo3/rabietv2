# RabieTV2 191 — Playback ownership continuation 12

## Input baseline and preservation

- Input: `RabieTV2-191-settings-playback-continuation-11.zip`.
- Input SHA-256: `d4892e3f2ccd83ac629508f28564d232e8a6c8be8c374e7d27b660f21ede5de0` (verified against the supplied digest).
- Continuation 10 SHA-256: `3ef0ea4d47c3c672897483de3877843ee6b48dcb4ecabf271767a26a7706fc1c` (verified).
- Both archives passed `unzip -t`. Archive comparison found 922 common files, one file added in 11, six files changed in 11, and no removed files. The six changes and the new Settings continuation document were retained by using 11 as the worktree baseline.

## Production changes in this increment

- Added `PlaybackCommandOwner191` in the Android-free Domain module. It owns a monotonically increasing generation, selected target, playback command state, and multiple cancellation callbacks per generation.
- Added explicit Switch, Play, Pause, and Stop ticket creation; a late-result delivery gate; foreground/background lifecycle transitions; and permanent close semantics.
- Cancellation callbacks are detached while synchronized and invoked after releasing the monitor. Late callback actions are admitted under the same generation lock so a newer command cannot overtake the guarded mutation.
- Added the owner to the per-screen `PlaybackFeatureSession191`; exposed it through the existing Main composition compatibility edge.
- Wired the real playback-start adapter's selected-channel assignment to Switch, its local/cast start actions to Play, Main lifecycle pause/stop/resume to the corresponding owner transitions, and destroy to permanent close.
- Kept the existing Media3 player, Mini/Full Player surface binding, VOD resume policy, Live preparation, cast route, and stop/reprepare order intact. This increment does not replace those Media3 operations or claim that all player effects have moved out of Android adapters.
- Added five Domain JUnit test methods covering replacement cancellation, multiple requests per generation, stale result rejection, background/foreground lifecycle, destroy, and concurrent switches. Added an eight-check architecture guard and extended the playback session guard.

## Verification actually performed

- Input ZIP SHA-256 checks: PASS for both 10 and 11.
- Input `unzip -t`: PASS for both archives.
- `kotlinc` compilation of `PlaybackCommandOwner191.kt` and `ScreenLifecycle191.kt`: PASS.
- Standalone executable Kotlin harness: PASS, seven scenarios including 64 concurrent switch requests and multi-request cancellation.
- `verify_playback_command_owner191.py`: PASS, 8 checks.
- `verify_playback_feature_session191.py`: PASS, 4 checks.
- Existing Playback feature-port guard: PASS.
- Existing Playback player-owner guard: PASS, 9 checks.
- Existing Playback surface-owner guard: PASS, 6 checks.
- Settings feature boundary guard: PASS, 26 checks.
- Project organization audit: PASS, 571 production files/resources assigned with no unknown source owners.
- All Domain production Kotlin sources compiled successfully once before the final small lifecycle hook additions. A later repeat exceeded the execution window; only the changed Playback owner and ScreenLifecycle source files are claimed as compiled after those additions.

## Verification not performed / blocked

- `bash gradlew :domain:test --no-daemon`: attempted; blocked before Gradle startup because DNS could not resolve `services.gradle.org` while downloading Gradle 8.5.
- Aggregate `verify_r5_integrated_source.sh`: attempted; exceeded the execution window during the source isolation checks. It is not claimed as a complete pass.
- JUnit test execution, Android/app compilation, Robolectric, Lint, Release/R8, APK generation, signing-certificate comparison, and physical phone/Android TV playback tests were not run.

## Remaining Playback work

- Route actual playback network/request producers through this owner's cancellation registration and ticket validation. The new owner currently supports multiple request cancellations, but existing provider requests still use their existing source/request-generation owners.
- Move the remaining actual player command effects and full Media3 lifecycle policy behind playback ports rather than only coordinating their lifecycle authority.
- Consolidate recovery/reconnect state and effects behind Android-free Playback contracts; test actual stale preparation callbacks, player replacement, Mini/Full surface transitions, and Live/VOD behavior.
- Verify the Main adapter and composition changes with a complete Android compile and device tests.

## Failover status

Failover is not yet connected to the new Playback command/session contract. Do not mark Failover independent or this Playback feature complete based on this increment.
