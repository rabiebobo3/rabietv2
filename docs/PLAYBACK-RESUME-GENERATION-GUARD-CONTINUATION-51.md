# Playback delayed-resume generation guard — continuation 51

## Base and scope

- Base archive: `RabieTV2-191-playback-command-promotion-continuation-50.zip`
- Base SHA-256: `ed5d19c6ee9f50cf910c44aeb35f7b475ef2dc6eee23793c50ac78322a1df0b4`
- This continuation changes only playback generation validation and its lifecycle adapter/tests/evidence.

## Production issue

`ScreenLifecycle191.start()` schedules a delayed `reprepare()` after a stop/start transition. The Android adapter previously executed the delayed lambda unconditionally once `channelReady` was true. A channel switch, explicit pause/stop, or Activity destruction occurring during that delay could therefore allow an obsolete resume callback to reprepare a player after a newer user command.

## Implemented change

- Added `PlaybackCommandOwner191.isGenerationCurrent(expectedGeneration)`, a synchronized, side-effect-free lease check that also rejects a destroyed owner.
- Changed `MainLifecycle191`'s delayed callback adapter to capture the current playback generation when scheduling and invoke the callback only while that generation remains current.
- Normal stop/start foreground restoration preserves the generation, so the intended resume remains eligible. A later switch/pause/stop or destroy advances/retires the generation and makes the delayed callback inert.
- Added JUnit regression cases for invalidation on new command/destroy and survival across foreground restoration.
- Added a standalone Kotlin harness and captured its output.

## Verification

- Kotlin compilation of `PlaybackCommandOwner191.kt` plus standalone harness: PASS.
- Standalone behavior harness: `PASS: 5 playback resume-generation assertions`.
- `tools/verify_batch_checkpoint191.sh`: exit 0; all checkpoint assertions completed, including Playback, Failover, Player Owner, Recovery, Search and feature-boundary checks.
- ZIP integrity and SHA-256 are recorded in the delivery report.

## Not claimed

The Gradle wrapper test attempt (`./gradlew :domain:test --offline --no-daemon`) could not start because the wrapper attempted to fetch Gradle 8.5 and DNS/network access to `services.gradle.org` failed (`UnknownHostException`). No Gradle/JUnit suite, Android APK build, Robolectric, Lint, R8, signing-certificate comparison, or device test was completed.
