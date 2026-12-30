# RabieTV2 191 — M3U remote runner terminal ownership (continuation 72)

## Input and scope

- Input archive: `RabieTV2-191-xtream-request-retirement-continuation-71.zip`
- Input SHA-256: `7b32767b1398965ced7385c597764a3ccc40d3461a5dc251b44bc1fafa1afd2c` (verified before extraction)
- Work was performed in a separate extracted directory; the input ZIP was not modified.
- This increment continues the existing M3U implementation. It does not claim that all M3U architecture or the wider application refactor is complete.

## Production changes

`domain/.../M3uRemoteDownloadRunner191.kt` now:

- admits only one execution of the injected worker, even if the executor invokes its task more than once;
- admits only one terminal success/failure delivery, including duplicate callback invocation;
- releases the request when worker submission throws;
- releases the request and deletes an untransferred temporary file when callback dispatch throws;
- deletes stale downloaded files without publishing them;
- keeps the callback consumer as the owner of an accepted file, and does not let a duplicate callback delete a file while the first consumer may be parsing it;
- completes the request in accepted success/failure callback paths.

`MainM3u.fetchM3U` remains wired to the production `SourceRequestCoordinator191.beginM3uPlaylist` lease, the injected downloader, the remote runner, and the existing catalogue parser/assembler. No parser ordering, URL, request header, timeout, catalogue projection, retry reset, refresh result, or screen mode behavior was intentionally changed.

Two source-wiring tests contained a stale assertion for `sourceRequests191.playlist.begin(...)`. They now assert the actual production entry point `sourceRequests191.coordinator.beginM3uPlaylist(...)`.

## Tests added

- duplicate terminal callback is delivered once;
- duplicate worker invocation starts one download;
- executor rejection releases request and dispatches failure;
- callback-dispatch rejection releases request and deletes the temporary file.

## Verification actually run

- Kotlin compilation of the Android-free M3U runner and its direct downloader contracts using installed `kotlinc`: PASS.
- Standalone runtime harness for duplicate worker/callback, worker rejection, and callback dispatch failure: PASS.
- M3U catalogue assembler guard: 6/6 PASS.
- M3U catalogue import guard: 5/5 PASS.
- M3U Data boundary guard: PASS.
- M3U episode classifier guard: 5/5 PASS.
- M3U local import coordinator guard: 7/7 PASS.
- M3U remote runner guard: 7/7 PASS.
- Source request coordinator guard: 8/8 PASS.
- Source cancellation boundary guard: 10/10 PASS.
- `./gradlew :domain:test --no-daemon`: NOT RUN to completion; Gradle 8.5 download failed with `UnknownHostException: services.gradle.org` in this environment. Therefore JUnit, Android compilation, Robolectric, Lint, R8/Release, APK/signing, and device tests are not claimed.

## Compatibility

- `applicationId`: `com.rabie.tv2` unchanged.
- `versionCode`: `191` unchanged.
- `versionName`: `10.9-mac148-complete-191` unchanged.
- No signing material, database schema, settings key, manifest component, DLNA/Cast behavior, or player lifecycle was intentionally changed.
- No OTA or public release was performed.

## Remaining work

All other requested architecture domains remain in scope: Xtream/Stalker completion, Playback lifecycle and failover, Catalogue/Favorites/History/Search, Downloads/Settings, DLNA/Cast, MainActivity responsibility reduction, full integration/concurrency/cancellation testing, Android build validation, and release/signature verification. This ZIP is a cumulative continuation, not a final completed refactor.

## Cumulative checkpoint

- `tools/verify_batch_checkpoint191.sh`: completed with exit status 0. It rechecked project organization (588 production files/resources), package identity, Playback command/player/recovery ownership, failover ownership/readiness cancellation, Catalogue, Settings, Downloads/Offline, Stalker session/reconnect/content delivery, DLNA/Cast, Search, protocol terminal delivery, and Xtream request retirement. The detailed command output is part of the work-session verification record; this remains static/source verification, not runtime Android validation.
- `tools/verify_r5_integrated_source.sh`: started and reported the organization/dependency graph and numerous feature guards, but exceeded the 120-second execution window before completion. It is not claimed as a full pass.
