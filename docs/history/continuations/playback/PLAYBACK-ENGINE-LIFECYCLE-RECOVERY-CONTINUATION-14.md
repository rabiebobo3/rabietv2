# RabieTV2 191 — Playback ownership continuation 14

## Reference and integrity

- Input: `RabieTV2-191-playback-request-failover-settings-continuation-13.zip`
- Expected SHA-256: `288d178d8b0c2df4713bc55b3b0dee2cd4bc8a258c07335751af9466474a2aa1`
- Input ZIP integrity: `unzip -t` passed.
- Identity values retained in `app/build.gradle`: namespace/applicationId `com.rabie.tv2`, versionCode `191`, versionName `10.9-mac148-complete-191`.

## Implemented in this continuation

- Added domain-only `PlaybackSession191`, composing the existing command-generation owner and the single active/pending player owner. `PlaybackFeatureSession191` now owns this session and exposes compatibility accessors so existing feature wiring continues to share the exact same player owner.
- Added `PlaybackEngine191` with command-ticket selection, stale-ticket execution gating, and a Media3-facing port. The real playback-start adapter now obtains a switch ticket and gates its actual ExoPlayer `play()` call through the engine. Existing preparation, surface binding, resume position and cast sequencing remain in the existing coordinator.
- Added `PlaybackLifecycle191` and wired pause, stop, foreground and destroy command transitions through it from the Android lifecycle adapter. Android lifecycle ordering and player pause/stop/release remain in the existing lifecycle coordinator.
- Added `PlaybackRecovery191`, a platform-neutral, generation-scoped bounded recovery-attempt policy, to the per-screen Playback feature session. Existing recovery behaviour is not replaced; production recovery orchestration still uses the established recovery coordinators and is not yet fully migrated to this policy.
- Added domain unit-test source for stale command rejection, lifecycle invalidation/terminal close, recovery attempt bounds and 64 concurrent switch requests.
- Updated source guard scripts to assert the new production wiring rather than the previous direct calls.

## Verification performed

- Input SHA-256 matched the supplied expected value exactly.
- Input ZIP integrity passed.
- Focused Kotlin compilation of the changed Playback domain classes and the executable harness passed. A full Domain compilation had passed earlier in the work, but the final-tree full compilation attempt exceeded the execution timeout; it is therefore not claimed as a final-tree pass.
- Focused executable Kotlin harness passed four scenarios, including 64 concurrent switch generations.
- Playback command owner, player owner, feature session, surface owner, main feature session, feature boundary and source/playback isolation guard scripts passed.
- `tools/audit_project.py` passed and regenerated `docs/generated/PROJECT-FILES.tsv`.

## Not verified / remaining

- Gradle could not start because Gradle 8.5 was not cached and this environment could not resolve `services.gradle.org` (`UnknownHostException`). Therefore Gradle/JUnit execution, Android compilation, Robolectric, Lint, Release/R8 and APK signing verification were not run.
- The added JUnit test source is present but only its equivalent focused executable harness was run.
- `PlaybackRecovery191` is currently session-owned but not yet the authority for the existing MainLiveRecovery/Nova recovery workflows. Full recovery extraction and Failover adapter migration remain outstanding.
- Mini/Full Player continuity remains backed by the pre-existing shared ExoPlayer and `SurfaceCoordinator191`; no device-level continuity test was possible here.
- No real-device Cast or DLNA integration tests were run.
- No signing keystore or signing secrets were supplied to this environment; the original signing certificate could not be verified. No APK, OTA or public release was produced.
