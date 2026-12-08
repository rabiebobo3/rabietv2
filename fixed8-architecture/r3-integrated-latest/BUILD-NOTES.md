# Integrated architecture implementation from the preserved r3 UI recovery checkpoint

## Non-negotiable baseline

The preserved APK and complete source are byte-verified copies of commit8213fc9bf5c5fea630157219be7208df647148d1. They remain separately in r3-preserved, unchanged. Original191/signing material is not replaced. This work is a separate continuation, not a public release/OTA.

## What actually changed

1. Existing r3 UI transaction ownership and the weather UI-thread repair are retained. Real RecyclerView/API28 Robolectric regressions are rerun, including reproduction of the unregistered-observer mechanism and the serialized counterpart.
2. ServerVerification191 owns the existing synchronous startLiveVerify admission, timestamp and verified state. Cache-loaded skipping, loader effects and exception propagation remain as before. This is NOT a new network preflight and does not alter the148 MAC/Portal retrieval sequence. Existing StalkerSessionState191 already owns credentials, endpoint selection and transitions; it is retained rather than rewritten. No claim is made that every asynchronous source callback has been newly audited here.
3. CastSessionOwner191 owns SDK context/session/connection state and registration. SessionLifecycle191 owns registration leases and cleanup. Reinitialization unregisters the old listener; old/closed leases cannot update session state or run connected/ended effects. The Android adapter contains no MainActivity reference. UI confirmation/player/service effects remain explicit callbacks.
4. The previously tested DLNA control transport, listener owner, bounded HTTP redirect transport and discovery owner were selected from the checksum-verified prior source archive and re-integrated into this baseline. New DlnaLiveStream191 additionally moves raw/HLS request parsing, playlist iteration, segment piping, retry and timing logic out of Activity extensions. Its injected open/diagnostic/clock/sleep dependencies permit behavioral tests without a screen. The service retains its distinct stream strategy; it is deliberately not unified with the different legacy live strategy.
5. SearchSession191 owns Arabic/Latin matching, bounded caches and voice-autoplay state. Delayed voice play/clear actions carry a query identity and are rejected after another query, mode change or screen closure. Existing match bodies and delays are transported without algorithm replacement. Search filtering/UI selection still resides in the UI bridge; this is not total search orchestration extraction.
6. MainActivity backing-property count reduced89→79 and lateinit12→10 relative to the preserved UI checkpoint. The source guard ceilings are tightened to actual values and the shadowed-extension exception is empty. These are supporting measures, NOT a whole-app architecture completion metric.

## Compatibility choices

- ChannelRecord/ServerRecord already hold model fields independently of Activity. MainActivity.Ch/Server subclasses, other nested compatibility types and R8 keep rules are retained deliberately; no serialized schema migration or speculative global rename is attempted.
- Existing playback resource/recovery/smart policy owners are retained. Media3 preparation/surface/heartbeat ordering is not rewritten merely to reduce file size.
- No feature is removed. No new source-loader cache eviction, polling delay or retrieval concurrency policy is introduced. A real phone speed benchmark is still required.
- DLNA stop preserves the established behavior of closing the listener, not forcibly interrupting every established stream. Further stream cancellation/lifecycle hardening is open.

## Executed validation

- Entire current app Kotlin compiled with Kotlin1.9.22/JVM17 against Release inputs, followed by complete Java compilation.
- 801 conventional app tests passed, including DLNA control/proxy/discovery/media redirect/live HLS tests, existing provider/playback tests and strengthened architecture guards.
- Four additional real AndroidX RecyclerView Robolectric/API28 tests passed separately.
- 365 domain tests passed, including8search-session,6verification-gate and8session-lifecycle tests added in this continuation.
- Total1170 tests executed successfully. Counts are from this source, not historical test claims. The SDK Cast receiver itself is not simulated: pure lifecycle leases are tested; actual TV integration requires device acceptance.
- AGP packaging restores only fully compiled Kotlin-source class outputs after verifying every production input/output hash. Java compiles normally. This memory-constrained technique is disclosed; no claim is made that an untouched Gradle compile task compiled all Kotlin in-process.

## Signed trial APK build

The latest integrated source has now produced a signed Release APK. R8 8.2.47 ran successfully in full optimization/minification/desugaring mode, with min API23 and the exact program/library/rules/profile exported by AGP. R8 was run separately from Gradle to fit the worker memory limit; all captured input hashes were verified before restoring its DEX/resource/mapping/profile outputs. AGP then compiled the baseline profile, shrank/optimized resources, packaged and signed the APK successfully. Release lint had passed separately before packaging. APK v1/v2 signature verification passed with the original signer certificate SHA256 51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622 (Android Debug certificate, unchanged). Package com.rabie.tv2/versionCode191 remain unchanged.

## Explicit acceptance limits / unfinished work

This is an integrated implementation checkpoint, NOT a truthful basis for marking all six broad plan stages complete. Remaining: physical-device UI/speed/provider/Cast/DLNA acceptance; remaining UI-bound DLNA command orchestration and discovery presentation; full audit of asynchronous source identity; voice activity-result identity before query delivery; additional playback/pending gates and cross-feature compatibility cleanup where safe.

The private TMDB key is unavailable in environment and private local configuration. The resulting build has an empty key and TMDB-dependent functionality may fail. A fully configured acceptance build requires that key; do not call this a complete feature-acceptance build.

The signature/package/version remain the existing ones. Installation updates the installed app, not side by side. Back up settings, do not uninstall existing app. No device/provider/network acceptance or complete architecture claim is authorized by these automated checks.
