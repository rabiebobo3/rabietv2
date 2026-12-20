# Playback watchdog generation ownership — Continuation 55

## Problem

The Nova watchdog previously used only `novaGuardOn9` to control its recurring Runnable. A Runnable already dispatched before stop could observe the Boolean set to `true` again after a later re-arm and continue alongside the newer watchdog.

## Change

- `MainNovaSession191` now owns a dedicated `RecoveryAttemptOwner191` for watchdog lifecycle generations.
- `novaArmGuard9()` captures a token and checks it at the beginning of each callback.
- `novaStopGuard9()` clears the compatibility Boolean and advances the owner token, invalidating all callbacks issued by the previous arm.
- The watchdog owner is separate from the reconnect/recovery attempt owner, so independent lifecycle operations do not invalidate each other.

## Compatibility

No player instance, playback command, retry interval, watchdog threshold, UI, storage key, package name, application ID, version code, or version name was changed.

## Verification

- Nova recovery ownership source guard: PASS, 12/12.
- Cumulative batch checkpoint script: executed; its individual guards report their own results.
- Package and identity guard: PASS.
- Project organization audit: PASS, 586 production files/resources assigned.
- Full Domain Kotlin production compilation: PASS, with existing compiler warnings.
- Gradle `:app:testDebugUnitTest`: BLOCKED before Gradle configuration; Gradle 8.5 download failed with `UnknownHostException: services.gradle.org`.
- Android compilation, JUnit execution, Robolectric, Lint, R8, Release/signing and device tests: not verified.
