> **سجل تقدم تاريخي** لنقطة دمج سابقة؛ الأرقام الواردة فيه توثيق للتغير آنذاك وليست قياسًا حيًا. راجع `docs/architecture/REFACTOR-AUDIT-R3.md` للحالة الحالية.\n\n# Integrated architecture implementation from the preserved r3 UI recovery checkpoint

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
- The follow-up hardening now explicitly closes downstream clients, interrupts workers and disconnects registered upstreams on DLNA stop. Explicit new-media handler replacement retires old streams and captured credentials while retaining the public listener port. Normal raw/HLS algorithms and their separate service/live retry timings remain distinct.

## Executed validation

- Entire current app Kotlin compiled with Kotlin1.9.22/JVM17 against Release inputs, followed by complete Java compilation.
- 814 conventional app tests passed, including DLNA control/proxy/discovery/media redirect/live HLS tests, existing provider/playback tests and strengthened architecture guards.
- Four additional real AndroidX RecyclerView Robolectric/API28 tests passed separately.
- 385 domain tests passed, including8search-session,6verification-gate and8session-lifecycle tests added in this continuation.
- Total1203 tests executed successfully. Counts are from this source, not historical test claims. The SDK Cast receiver itself is not simulated: pure lifecycle leases are tested; actual TV integration requires device acceptance.
- AGP packaging restores only fully compiled Kotlin-source class outputs after verifying every production input/output hash. Java compiles normally. This memory-constrained technique is disclosed; no claim is made that an untouched Gradle compile task compiled all Kotlin in-process.

## Signed trial APK build

The latest integrated source has now produced a signed Release APK. R8 8.2.47 ran successfully in full optimization/minification/desugaring mode, with min API23 and the exact program/library/rules/profile exported by AGP. R8 was run separately from Gradle to fit the worker memory limit; all captured input hashes were verified before restoring its DEX/resource/mapping/profile outputs. AGP then compiled the baseline profile, shrank/optimized resources, packaged and signed the APK successfully. Release lint had passed separately before packaging. APK v1/v2 signature verification passed with the original signer certificate SHA256 51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622 (Android Debug certificate, unchanged). Package com.rabie.tv2/versionCode191 remain unchanged.

## Follow-up closing pass

The listed code-hardening work was continued in this source, not deferred to device testing:

- Voice recognition AND microphone permission use unique platform request codes tied to the search revision. Delivery is consumed once; an older recognizer cannot impersonate a newer request. Typed searches, source/mode changes and closure revoke earlier requests. Codes never wrap within a screen instance.
- M3U admission and downloaded-file/error delivery require both the load generation and captured source activation. Switching to MAC/Xtream now rejects the old playlist even without starting another M3U request.
- Source-request cancellation revokes the activation before cancelling all three existing Volley queues. Source changes invoke that cancellation and retire voice, verification and pending Cast/DLNA/playback identities. MAC request URLs, header/retry/timeout policies and148 catalogue lane order are retained.
- Existing MAC text/episode transports are wrapped in a framework-free scoped delivery guard. The direct all-channels request is guarded too. Handshake retries, offline retries, content coordination, reconnect publications, page continuations and queued episode/tree UI callbacks now check captured identity.
- CataloguePageState reset also revokes old page leases: old category pages cannot decrement a new category's in-flight counters or append to its catalogue through guarded transport. Existing pagination window/order/counter methods remain intact for current leases.
- Delayed cached-link recovery, episode create_link success/failure, resume-dialog actions and Nova server-information callbacks reject superseded source/selection results. Existing Media3 prepare/surface/heartbeat ordering is unchanged.
- DlnaSend191 now owns live send SOAP/fallback ordering through injected ports. Pending movie/live commands share the existing per-screen control owner's command revision; source changes, replacement and closure revoke delivery. Discovery dialogs remain in the presentation layer, with source/selection checks on delivery and selection.
- DLNA proxy stop closes active clients and registered upstreams; late upstream attachment after stop fails closed. Explicit handler replacement preserves the listener port but closes old streams and replaces captured header ownership. Raw/HLS connection cleanup uses finally on read/write failures; retry loops observe cancellation.
- Cast pending request counters are also revoked on source cancellation; session-ended cleanup revokes both live and proxy requests.

The automated total for this source is1203:385 domain,814 app and4 AndroidX/Robolectric tests. Added tests exercise source/playlist leases, page reset identity, voice/permission replay rejection, real socket stop/restart/upstream cleanup/handler replacement, SOAP ordering/fallback/cancellation and write/read failure cleanup. These are executed automated checks, not a physical receiver certification.

## Full Release lint/configuration follow-up

The previous integrated build had passed lintVitalRelease (fatal-release checks), not all lintRelease checks. This follow-up additionally ran the full app/data Release analysis and report using the exact AGP31.2.2 lint classpath, models and command arguments in standalone JVMs, because keeping Gradle resident exhausted this worker's memory. Both analyses and the report completed successfully with --exitcode. The final XML report has zero Error/Fatal/LintError issues and452 nonfatal warnings (mostly existing hardcoded text, localization/accessibility/style and unused-resource suggestions). No blanket lint disable, new baseline or changed severity was used.

Full analysis exposed pre-existing adapter opt-in and resource placement issues in addition to the new guard indentation. Media3 adapters now explicitly acknowledge the existing UnstableApi use via AndroidX OptIn annotations; no player sequencing was rewritten. Legacy back handling now uses the existing dispatcher callback through super.onBackPressed rather than bypassing the superclass. Image tint attributes use the compatible app namespace, with the same colors and layout geometry. Six unreferenced wrong-type drawable XML files were moved byte-for-byte into docs/history/legacy-unused-drawables, retaining their original content and hashes; the working layout/ and xml/ counterparts remain. They were not usable drawables or feature implementations. R resources were regenerated before compiling and retesting this source.

## Remaining acceptance and configuration boundaries

Physical-phone UI/provider/speed and actual Cast/DLNA receiver acceptance is still required. The code pass does not turn unit tests into a real server/TV test or claim that every imaginable race in the application is impossible. Screen presentation adapters and compatibility models are intentionally retained; a wholesale Activity rewrite is not part of this scoped repair.

The private TMDB key is unavailable in environment and private local configuration. The resulting build has an empty key and TMDB-dependent functionality may fail. A fully configured acceptance build requires that key; do not call this a complete feature-acceptance build.

The signature/package/version remain the existing ones. Installation updates the installed app, not side by side. Back up settings, do not uninstall existing app. No device/provider/network acceptance or complete architecture claim is authorized by these automated checks.
