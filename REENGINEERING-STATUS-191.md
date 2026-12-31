# RabieTV2 191 — Reengineering progress

## أحدث دفعة تنظيم — 2026-12-18

- جرى تثبيت `applicationId=com.rabie.tv2` بدلاً من معرف فرع الاستعادة التجريبي `.compare23`، مع حارس Gradle/Python لهوية `versionCode=191` و`versionName=10.9-mac148-complete-191`.
- أضيف `verify_architecture_contracts191.py` (39 تحققاً) وفحص Gradle يمنع بروتوكولات M3U/Xtream/Stalker من استيراد Data مباشرة.
- أضيف مرجع موحّد للملكية واتجاه الموديولات ومتطلبات التحقق: `docs/architecture/REORGANIZATION-MASTER-191-AR.md`.
- الجرد: 611 ملف إنتاج/مورد، وخريطة الاعتماد: 472 ملفاً و532 رمزاً و92 حافة ملكية و0 رموز ملتبسة.
- كشف تدقيق Data تسعة ملفات legacy خارج جذر التركيب ما زالت تعتمد مباشرة على أصناف Data؛ سُجلت جميعها بالاسم كدين تقني في الخطة، وأضيف حارس يمنع إضافة روابط جديدة خارج القائمة. لم تُعلن هذه الحدود مكتملة.
- تجميع Kotlin الخاص بـDomain إلى JVM 17 نجح بـ`kotlinc 1.9.0`، مع تحذيرات قديمة. شُغلت حزمة الحراس المركزة الحالية بنجاح. بناء Android/Gradle وRobolectric/Lint/R8 وAPK واختبارات الأجهزة لم تُشغّل في هذه البيئة؛ كما لم تتوفر شهادة التوقيع الأصلية أو Firebase config الإنتاجي.
- ما زالت روابط بعض عقود الشاشة بين الميزات قائمة؛ هذه الدفعة تنظّم وتحرس حدودها ولا تدّعي اكتمال فصل كل ميزة كوحدة Gradle مستقلة.


## Work included in this archive

This archive contains the complete source tree from the R6 comprehensive-reengineering baseline with the incremental source changes accumulated in this work session.

- Removed 20 unused direct `MainActivity` imports from Sources and Playback implementation files.
- Removed 7 additional unused imports from Playback player/recovery files.
- Removed unused cross-feature imports from screen-scoped session owners: Cast no longer imports `features.main.runtime`; Catalogue no longer imports Library persistence helpers; Playback no longer imports its own session classes explicitly.
- Added `tools/verify_feature_session_boundaries191.py`, which guards feature session owners against imports from other feature implementations.
- The existing Sources/Playback activity-isolation guard remains in place.
- Regenerated the static feature dependency graph during verification.

## Verification performed

`bash tools/verify_r5_integrated_source.sh` completed successfully:

- 21 Python audit/architecture guard tools passed.
- Project organization audit: 540 production files/resources assigned; no unknown source owners.
- Dependency graph audit: 401 files, 450 symbols, 91 edges, 0 ambiguous edges.
- Existing Cast, Catalogue, DLNA, Playback, Sources, Xtream, Stalker, cancellation, and ownership guards passed.
- New feature-session boundary guard passed.

## Explicitly not completed / not verified

This is **not a completed comprehensive reengineering**. The following remain:

- Reduce the remaining concrete coupling between Main, Sources, Playback, and Catalogue; the dependency inventory still reports substantial cross-feature imports.
- Split the large compatibility-oriented feature implementations into independently owned use cases/adapters without changing behavior.
- Complete integration tests for DLNA SOAP/SSDP and Cast device/session behavior.
- Complete Android/Robolectric tests, Gradle compilation, Lint, Release/R8, APK build, and physical Android/Android TV testing.

No Gradle build or APK build was run, as requested. Static source checks do not prove Android compilation or runtime correctness.

## Compatibility invariants

The project identity and version declarations were not intentionally changed: package/application ID `com.rabie.tv2`, version code `191`, version name `10.9-mac148-complete-191`. Existing app functionality and persistence formats were not intentionally removed or redesigned in this incremental pass.

## Latest continuation update

The server feature has now had an additional responsibility split: account/Firebase/cloud workflows and server management/editor UI live in dedicated files, while the existing scope extension entry points remain intact. `MainServers.kt` is 141 lines in the current source snapshot (334 lines in the incoming tree). A dedicated guard checks this separation. The cloud CSV parser also compiles independently and passes a Kotlin smoke harness.

The integrated static verification runner passes 28 Python audit/architecture guards. Current inventory: 554 production files/resources assigned; dependency graph 414 files, 463 symbols, 91 edges, 0 ambiguous edges. This remains source-only verification. The comprehensive reengineering and Android release validation are still incomplete; see `REENGINEERING-DELIVERY-REPORT-191.md` for the full completed/remaining breakdown.

## Current continuation status — Downloads

The current continuation adds a real Domain-owned download lifecycle and production adapter wiring. It is not a completion of the full application reengineering. Downloads now has a clean lifecycle/Android boundary for enqueue, state projection, and cancellation/removal. Explicit pause/resume remains system-managed by Android DownloadManager. Android integration verification is pending because Gradle could not be bootstrapped in this offline environment.

## Settings feature extraction — continuation 06

- Added a framework-free Domain settings snapshot, repository port, and feature session. The session owns refresh/update semantics; it does not know Android storage or preference keys.
- Added `SharedPreferencesSettingsRepository191` in Data as the Android persistence adapter. It reads/writes only the existing `kids_mode` key and never clears or rewrites unrelated settings.
- Added `SettingsFeatureAccess191` as the app composition boundary over the existing `app_settings` preference file.
- Wired Main bootstrap, the settings dialog mutation, Offline Library admission, and Offline Player admission through the Settings session. Removed their direct production reads/writes of `kids_mode`.
- Preserved the `app_settings` file name, `kids_mode` key, default `false`, and all other preference values. No screen behavior or PIN flow was intentionally changed.
- Added Domain session tests, a Robolectric adapter regression test that checks unrelated legacy values survive writes, and `verify_settings_feature_boundary191.py`.
- Regenerated `docs/generated/PROJECT-FILES.tsv` with the project inventory audit.

Verification for this increment: Settings static boundary guard PASS (12 checks); Downloads static boundary guard PASS (16 checks); project organization audit PASS (570 production files/resources assigned). Domain behavior is covered by JUnit source tests, but those tests were not run. Android adapter Robolectric test, Gradle compilation, app compilation, Lint, Release/R8, signing, and device tests remain unexecuted and are not claimed.

Remaining Settings scope: the extracted session currently owns the Kids Mode setting only. Other legacy preferences (home layout, cache, server/session/account, background, player, diagnostics, and guide settings) remain in their existing feature/storage owners and require separate key-by-key migration with compatibility tests. Settings is therefore partially extracted, not complete.

## Current continuation — Settings typed repository 07

The continuation 07 expands the Settings vertical slice beyond Kids Mode: Domain now owns typed preference values, key-level update/removal, snapshot refresh, and an observation contract; Data adapts the existing SharedPreferences namespace without renaming keys or clearing unrelated values. Production wiring now routes player data-saver/quality, aspect mode, selected background name, smart-cache migration marker, and home background pack selection through the Settings boundary. The detailed key/namespace inventory and compatibility scope are in `docs/REENGINEERING-SETTINGS-CONTINUATION-07.md`.

Fresh checks in this increment: 15 Settings boundary assertions passed; project organization audit passed (570 production files/resources assigned); the integrated R5 static runner passed 36 Python audit/architecture guards; direct Kotlin compilation and executable Domain/adapter smoke harnesses passed. Four Domain test methods were also compiled and directly invoked against a minimal assertion stub (not JUnit discovery). Gradle was attempted and blocked before startup by DNS failure resolving `services.gradle.org` while fetching Gradle 8.5. Robolectric, Android compilation, Lint, Release/R8, APK, signing, and device tests remain unexecuted.

Settings remains partial. Operational progress/cache/server/library/guide/diagnostic/session preferences have not been bulk-migrated; the remaining scope is enumerated in the continuation 07 document.

## Current continuation status — Settings consumer migration 10

- DLNA remembered target persistence now routes through the typed Settings boundary while retaining `app_settings`, `dlna_last_name`, `dlna_last_abs`, and `dlna_last_svc` as Strings.
- Main playback resume-position reads/writes and Main catalogue resume projections now route through Settings while preserving `pos_` keys and Long values.
- Added Robolectric test source for DLNA remembered target and playback-resume key/type compatibility.
- Settings guard now passes 24 checks. Integrated static source runner passes 36 Python audit/architecture guards; project organization inventory assigns 570 production files/resources; dependency graph inventory is 431 files / 480 symbols / 91 edges / 0 ambiguous edges.
- Gradle/Kotlin compile, Robolectric, Lint, Release/R8, signing, APK, and device tests remain unexecuted. Settings remains partial; additional legacy consumers and settings domains remain.
- A direct `kotlinc` compile of the framework-free Settings Domain source plus an 8-thread/800-write executable smoke harness passed. This does not establish Android adapter or app compilation.

## Latest continuation — Xtream series-detail lifecycle 28

The Xtream single-series detail path now delegates request/import sequencing and stale callback admission to the Domain `XtreamSeriesInfoCoordinator191`. Existing episode mapping, season-folder IDs, kids-mode filter, database insertion, loading UI, and gallery refresh remain wired through their prior adapters. Focused Kotlin compilation and JVM harness passed; production-wiring guard passed 6/6; inventory audit passed with 580 production files/resources assigned. This is another vertical-slice extraction, not completion of the full reengineering. Full Gradle/Android and device validation has not been run. Remaining work includes Stalker workflow extraction, local M3U workflow, broader Catalogue/Search/Favorites/History and Settings/Downloads ownership, Playback/Failover independence, and Cast/DLNA integration testing.

## Latest source continuation — local M3U import 29

`readLocalM3U` now delegates reader acquisition/closure and import result handling to `M3uLocalImportCoordinator191` in Domain; Android ContentResolver and UI effects remain at the app boundary. Domain Kotlin production compilation and a JVM harness passed; local-import architecture guard passed 7/7; project inventory: 581 production files/resources. Overall reengineering remains incomplete. Stalker workflow, Catalogue/Search/Favorites/History, remaining Settings/Downloads, Playback/Failover and Cast/DLNA integration remain open. Gradle/JUnit/Android/Robolectric/Lint/R8/signing/device tests were not run.


## Latest continuation — Stalker bootstrap 30

`performHandshake` now composes `StalkerBootstrapCoordinator191` rather than calling the legacy `StalkerSessionState191.handshake191` orchestration. The Domain coordinator owns the handshake/profile/settings transition sequence and checks the source-validity lease across asynchronous callbacks. Focused Kotlin compilation and an executable JVM harness passed; the dedicated architecture guard passed 7/7. The source tree is still not comprehensively reengineered. Stalker catalogue paging/content parsing, full protocol session ownership, remaining Catalogue/Search/Favorites/History, Settings/Downloads, Playback/Failover and Cast/DLNA integration remain. Gradle/JUnit/Android/Robolectric/Lint/R8/signing/device tests were not run.

## Latest continuation — Stalker catalogue request policy 32

Starting from the verified continuation 31 archive, this increment moved live genre, VOD/series category, and VOD/series ordered-page URL construction into the Android-free `StalkerRequestCandidates` Domain policy and wired all five production call paths in `MainStalkerCatalogue.kt`. Response decoding, mapping, kids filtering, data mutation, request transport, page leases and UI effects remain in their existing adapters. Focused guard: 6/6; existing Stalker series candidate guard: 6/6; bootstrap guard: 7/7; workflow-port guard: 21/21; live-group boundary PASS; package/identity guard PASS; organization audit PASS (582 production files/resources); full Domain Kotlin compile PASS; executable URL-policy harness PASS. The integrated static runner did not complete within the execution window. Gradle 8.5 bootstrap was attempted but blocked by DNS failure resolving `services.gradle.org`; Android compilation, JUnit discovery, Robolectric, Lint, R8, APK/signing and device integration remain unverified. This increment is not completion of the comprehensive reengineering.

## Latest continuation — Stalker paging policy 33

Continued from verified continuation 32. The Data-side `StalkerPageRepository.loadPage191` now delegates the legacy stop decision (`added == 0 || itemCount < 14`) to the Android-free Domain `StalkerPageBoundary.done` policy, while JSON parsing, item acceptance, progress, transport and callbacks remain in Data. Focused paging guard: 5/5; executable Kotlin boundary harness PASS; full Domain Kotlin compile PASS with legacy warnings; organization audit PASS (582 production files/resources); catalogue request policy guard 6/6; package/identity guard PASS. Gradle remains unable to bootstrap due DNS failure for `services.gradle.org`, so Data/Android compilation and JUnit/Robolectric/Lint/R8/APK/device validation remain unverified. Comprehensive reengineering remains in progress.

## Latest continuation — Settings consumer migration 34

Migrated additional legacy `app_settings` consumers through the typed Settings boundary: `last_group_*`, `namemap`, `shadow_mem9`, `tmdb_*` presence/Boolean, `stalker_page_epoch_*`, and catalogue refresh timestamp reads/single-key epoch writes. The exact legacy preference file, key names, and String/Boolean/Long types are retained. `SettingsFeatureAccess191.contains` preserves `SharedPreferences.contains` semantics for an explicitly stored false Boolean. The existing two-key timestamp update stays one editor/apply operation to preserve atomic batching. Added a Robolectric regression test source for the migrated keys/types and expanded Settings guard to 28 checks. Gradle/Robolectric remain unexecutable because `services.gradle.org` DNS resolution fails; no Android compilation or runtime validation is claimed. Settings remains partially extracted.

## Latest continuation — atomic Settings batch writes 35

Extended the typed Settings contract with `writeAll`/`setAll`; the SharedPreferences adapter performs all values in one Editor/apply, preserving legacy multi-key atomicity. Catalogue refresh's paired Long page/index timestamp write now uses the typed batch boundary instead of direct feature-layer SharedPreferences access. With continuation 34, remaining direct `settingsPref` reads/writes in feature implementation code have been removed. Added Domain session and Robolectric adapter regression test sources; Settings guard passes 29/29. Full Domain Kotlin production compile PASS; organization audit PASS (582 production files/resources); package/identity guard PASS. Gradle/Robolectric remain blocked by DNS for `services.gradle.org`, so Android compilation and test execution remain unverified.

## Latest continuation — Prayer and offline resume Settings 36

Prayer Manager's `prayer_ui` values (`city`, `lat`, `lon`) now read/write through typed Settings access while remaining Strings and preserving one-editor batch writes. Offline player resume now uses typed Settings access while retaining the separate `offline148` namespace and Long `pos_<downloadId>` values. Added Robolectric regression test source; Settings boundary guard 30/30, Offline feature guard 16/16, Domain Kotlin compile PASS, project organization audit PASS (582 files/resources), package/identity guard PASS. Gradle remains blocked by DNS for `services.gradle.org`, so Android and Robolectric execution remains unverified.

## المرحلة 37 — تدعيم ملكية أوامر Playback وFailover

- ثُبّتت مراجعة الربط الإنتاجي التي تؤكد أن `PlaybackFeatureSession191` هو مالك `PlaybackSession191`، وأن Recovery وFailover وStalker تتلقى نفس `PlaybackCommandOwner191` من composition root.
- أضيف `tools/verify_playback_failover_ownership191.py` للتحقق من اشتراك الجلسة والـgeneration lease وبوابة صلاحية readiness. النتيجة: 12/12.
- أضيفت ثلاثة اختبارات تزامن/ملكية: تنفيذ callbacks خارج monitor، عزل فشل callback واحد عن بقية عمليات الإلغاء، ورفض تسجيل إلغاء لطلب قديم.
- اختبارات `PlaybackCommandOwner191Test`: 12/12 نُفذت فعلياً عبر runner محلي متوافق مع مجموعة الاختبارات؛ وتجميع ملف الاختبارات نجح.
- تجميع كامل مصدر Domain نجح. فحص الهوية نجح 7/7، وفحص تنظيم المشروع نجح (582 ملف إنتاجي/مورد).
- لم يُشغّل بناء Android/Gradle أو Robolectric/Lint/R8 أو اختبارات Cast/DLNA على جهاز؛ لا تُعد هذه المرحلة إتماماً لهذه المتطلبات.

## دفعة التحقق التراكمية 38

انطلاقاً من أرشيف المرحلة 37، أضيف تقرير `docs/REENGINEERING-BATCH-CHECKPOINT-38.md` وسكربت إعادة تشغيل الحراس `tools/verify_batch_checkpoint191.sh`. ترجمة Domain الكاملة نجحت بواسطة Kotlin 1.9.0، والحراس المركزة للهوية وPlayback/Failover/Recovery وCatalogue session وSettings وDownloads وStalker catalogue/paging/series وCast/DLNA وعزل Sources/Playback نجحت. تدقيق المشروع يصنف 582 ملفاً إنتاجياً/مورداً. محاولة `bash gradlew test` توقفت قبل تشغيل Gradle بسبب DNS عند تنزيل Gradle 8.5 (`UnknownHostException: services.gradle.org`). تشغيل integrated runner تجاوز نافذة التنفيذ ولم يكتمل؛ لذلك لا ندعي نجاحه. لا تزال إعادة الهندسة الشاملة مفتوحة، كما يوضح تقرير المرحلة 38، ولم تُنفذ Android/Robolectric/Lint/R8/APK أو اختبارات الأجهزة.

## Continuation 39 — live recovery watchdog policy extraction

The live watchdog cooldown/rolling-window/three-event rescue decision is now owned by the Android-free Domain `LiveRecoveryWindow191`, instantiated once per Playback screen session and called by the production `recoverLive135()` path. Legacy timing and threshold values are preserved (7s cooldown, 120s rolling window, rescue on the third accepted event); Android scheduling and player/backup effects remain in the adapter. Focused Kotlin policy and playback-generation integration harnesses passed, as did 13 Playback recovery wiring checks, the organization audit (583 assigned files/resources), package identity, Playback command/player/session/surface, Main feature-session, and Sources/Playback isolation guards. JUnit/Gradle and full Domain compilation did not complete in this environment; Android/Robolectric/Lint/R8/APK/signing/device checks remain unrun. This is one production extraction, not completion of the comprehensive reengineering.

## Current continuation status — Playback recovery attempt ownership 56

`PlaybackRecovery191` now owns a monotonic attempt token as well as the shared Playback command generation. A newer recovery attempt supersedes earlier delayed callbacks even when the channel/playback generation has not changed; reset also invalidates outstanding attempts. Existing live-error and watchdog production paths already consume this policy. Full Domain Kotlin compilation and the standalone executable ownership harness passed; playback recovery wiring guard passed 13/13 and Playback/Failover ownership guard passed 12/12. This does not complete Recovery/Reconnect extraction, source unification, full Failover separation, or MainActivity responsibility reduction. Gradle/JUnit/Android/Robolectric/Lint/R8/Release/device validation remain unverified.


## Continuation 57 — Failover readiness cancellation

The Failover readiness wait now owns its queued Handler callback and can remove it when the Playback command generation is superseded. The production failover adapter registers the poller's cancellation against the exact failover playback ticket; completion unregisters the cancellation handle. Existing readiness timing and threshold behavior are preserved. Focused JVM tests (16/16 via local assertion-compatible JUnit stubs), full Domain Kotlin production compilation, and focused static ownership guards passed. Gradle 8.5 bootstrap remains blocked by DNS; Android/Robolectric/Lint/R8/Release/device checks were not run. Comprehensive architecture work is still incomplete; see remaining items above.

## Continuation 58 — Failover readiness atomic delivery

The readiness poller no longer relies on a separate validity check followed by unguarded failover side effects. Success and timeout effects now pass through an injected atomic delivery gate tied in production to the exact Playback failover lease; the source activation lease is checked inside that gate. Explicit cancellation is serialized against the final delivery. The existing polling cadence, readiness threshold, timeout boundary, and replay/failover behavior are preserved. Focused poller tests passed 17/17 using a local assertion-compatible JUnit stub runner; the executable Playback lease/Stop harness passed; full Domain Kotlin production compilation passed; focused cancellation guard passed 9/9, Playback/Failover ownership guard 12/12, package identity guard 7/7, and project audit assigned 586 production files/resources. Gradle app tests remain blocked before startup by DNS failure resolving `services.gradle.org`; Android compilation, Gradle/JUnit discovery, Robolectric, Lint, R8, Release/APK/signing, DLNA/Cast integration, and physical-device checks remain unverified. This is one further production hardening increment, not completion of comprehensive reengineering.

## Current continuation status — protocol response delivery 60

Xtream and Stalker response delivery now shares an atomic per-protocol gate with source-generation invalidation. A response consumer callback cannot pass a separate `isCurrent` check and then publish after the corresponding protocol invalidation has completed. Global source invalidation now advances the full existing generation set while holding one shared protocol delivery/capture gate (avoiding cross-protocol lock-order deadlocks), preserving invalidation of Playback/Cast/DLNA/catalogue/M3U identities as well as Xtream/Stalker. Physical request cancellation remains outside the gates. The new concurrency regressions and all 16 SourceRequestCoordinator test methods passed in a local assertion-compatible runner; full Domain Kotlin and Java production compilation passed; protocol guard passed 12/12; cumulative batch checkpoint passed. Gradle/JUnit discovery, Android/Robolectric/Lint/R8/Release, signing, receiver integration and device acceptance remain unverified. This does not complete the remaining Playback/Media3, Recovery/Failover, full protocol workflows, Catalogue/Favorites/History, Settings/Downloads, DLNA/Cast or MainActivity extraction scope.


## Latest continuation 61 — Recovery callback delivery hardening

- The delayed 1.1s live-error retry and 2s watchdog reprepare now use the atomic `PlaybackRecovery191.deliverIfCurrent` gate rather than a separate `isCurrent` check followed by the player effect.
- Watchdog history identity includes active server ID plus channel ID/name, so source failover resets the old source's cooldown/rescue history.
- New source-switch regression and dedicated guard added; existing recovery wiring guard now requires atomic delivery.
- Verification: recovery delivery 6/6; recovery wiring 14/14; batch checkpoint PASS; full Domain Kotlin (101 files) and Java (4 files) compilation PASS; inventory 586 and identity 7/7 PASS.
- Still open: full Recovery/Reconnect extraction, remaining Playback/Media3 lifecycle and commands, full Failover isolation, full protocol workflow extraction, Catalogue/Favorites/History, remaining Settings/Downloads, DLNA/Cast runtime acceptance, MainActivity reduction, and Gradle/Android/Robolectric/Lint/R8/Release/device tests. No APK was built.

## Latest continuation 64 — Nova recovery atomic retry dispatch

The delayed 3-second Nova reconnect now validates the recovery-attempt token, Playback command generation/state, Nova sequence and selected-channel identity and initiates the asynchronous link request while still inside the attempt owner's atomic delivery gate. This closes the race where an invalidation could occur after the old callback cleared its busy flag but before it dispatched the stale request. Nova ownership guard 16 checks, Playback Recovery Delivery 6/6, Recovery Wiring 14, Playback Command Owner 12, Playback/Failover 12/12 and the cumulative batch checkpoint passed. Full Domain Kotlin production compilation passed with existing warnings. Gradle/JUnit, Android/Robolectric/Lint/R8/Release/signing and physical device/receiver tests remain unrun. This is incremental hardening; the full architecture scope remains open.

## Latest continuation 65 — Stalker bootstrap/reconnect attempt ownership

A new domain-owned Stalker session-attempt ticket now scopes each production bootstrap/reconnect sequence independently of active-server identity. Replacing a handshake or globally cancelling source requests invalidates the old ticket, so delayed retry and response callbacks from an earlier same-server session cannot continue. Physical Volley request cancellation remains owned by the existing protocol request coordinator. The new guard passed 12/12, organization audit assigned 587 production files/resources, and full Domain Kotlin/Java production compilation passed. Four JUnit regression tests were added but not executed. Android/Gradle/Robolectric/Lint/R8/Release/signing/device/receiver validation remains outstanding. Full architecture scope is still incomplete.

## Latest continuation 66 — Stalker content-generation response ownership

The Stalker bootstrap content-generation lease is now passed into the live genres, live channels, movie categories, and series categories request paths. Category decoders receive the validity lease during iteration; live-channel delivery rechecks source/content validity per item and immediately before shared catalogue writes. Stale errors cannot complete the superseded content pipeline. Reconnect top-up paths keep their prior behavior. Added a focused wiring guard (9/9) and a regression test source for in-flight content-generation replacement. This remains an incremental fix; complete Stalker workflow extraction and the wider Playback/Recovery/Failover, catalogue, settings/downloads, DLNA/Cast, MainActivity, and Android acceptance work remain open.

## Latest continuation 67 — Stalker reconnect top-up generation ownership

Stalker reconnect top-up now uses a fresh content-generation ticket composed with the active-source lease. Cache clearing, movie/series request launch, category-loader delivery and UI publication are all gated by that lease; old same-server top-up callbacks cannot publish after replacement. The original parallel movie/series top-up policy is preserved. Stalker content delivery guard 11/11, session-attempt guard 12/12, workflow ports 21/21, content-generation and session replacement guards, cumulative batch checkpoint, full Domain Kotlin compilation, and a 6-assertion standalone ownership harness passed. JUnit/Gradle discovery and all Android/Robolectric/Lint/R8/Release/APK/signing/device/receiver validation remain outstanding. This is incremental work, not completion of the architecture scope.


## Latest continuation — 68

Stalker reconnect decision policy is now extracted into the Android-free `StalkerReconnectCoordinator191` and wired into the production session path. The legacy session API remains as a compatibility adapter and delegates to the extracted policy. Static ownership guards and full Domain Kotlin production compilation passed. JUnit/Gradle, Android app compilation, Robolectric, Lint, R8/Release, APK signing and physical-device integration remain outstanding. The overall architecture is still in progress.

## Latest continuation 70 — One-shot protocol request delivery

Xtream and Stalker now share a one-shot terminal response gate at `SourceRequestCoordinator191.RequestLease`. Duplicate or concurrent success/error callbacks for one HTTP request cannot be delivered twice. Focused verifier 16/16, Stalker bootstrap 8/8, reconnect 10/10, session-attempt 12/12, organization audit 588, full Domain Kotlin/Java production compilation, and a 32-thread runtime harness passed. Gradle/JUnit and all Android/Robolectric/Lint/R8/Release/signing/device/receiver checks remain outstanding. This is an incremental correctness fix; comprehensive reengineering is not complete.

## Continuation 72 — M3U remote request terminal ownership

The M3U remote runner now guards the worker entry and terminal callback with one-shot atomic gates. Executor submission failures and callback-dispatch failures retire the request; callback-dispatch failure also removes the downloaded temporary file. Duplicate callback invocation cannot re-enter catalogue delivery or delete the file while the accepted consumer is using it. Production remains wired through `SourceRequestCoordinator191.beginM3uPlaylist` and the existing parser/assembler.

Verification: Android-free Kotlin compilation PASS; standalone runner failure/duplicate harness PASS; eight focused M3U/source architecture guards PASS (see the continuation report). Full Gradle/JUnit remains blocked because Gradle 8.5 download fails with `UnknownHostException: services.gradle.org`. No Android build, Robolectric, Lint, R8/Release, APK/signature, or device result is claimed. This is not completion of the requested comprehensive refactor.

## Continuation 108 — Login feature ownership

Moved the Firebase account/notification provider, notification permission adapter, offline-entry feature port, and Login update-result factory contract from App into `:feature:login`. `LoginPresentation191` remains in App as the Android screen adapter; App composition still supplies Home/Downloads/Updates integrations. Firebase Messaging is declared by the owning feature module, and the notification permission check uses the platform `Context` API so Login does not gain an unnecessary AndroidX dependency. Updated Gradle/Python architecture guards, generated source inventory/dependency graph, and the Login ownership docs. The App inventory is now 227 production sources / 171 feature-specific App adapters (down from 231 / 175); Main composition remains 42 files. Static verification: integrated runner 140/140, architecture contracts 204/204, no duplicate App/module source owners. No Gradle/Android build or JUnit/Robolectric execution was run; this is one safe ownership increment, not completion of the remaining App host-adapter review.

## Continuation 109 — Guide Android runtime ownership

Moved the Android-backed `PrayerManager` from App into `:feature:guide`. Its existing public API and callers remain unchanged; the manager still delegates prayer-time calculations and city/weather policy to Domain/Guide, while the feature module now declares its Core and Domain dependencies. App composition continues to adapt Guide to Home. Updated the architecture contract and Guide ownership docs. No source is duplicated in App; the current inventory is 226 App sources / 170 feature-specific App adapters. This is source ownership only: Android compilation, tests, and device behavior were not run.

## Continuation 110 — DLNA service resource owner

Moved `DlnaServiceSessionOwner191` and its Robolectric regression test from App to `:feature:dlna`. The Android `DlnaCastService` remains in App; foreground notifications and command delivery stay host-owned, while the DLNA module owns proxy metadata and Wake/Wi-Fi resource lifecycle. Preserved START/STOP/onDestroy release-order guards, moved the test into the feature-owned test source set, and declared Robolectric for that module. Updated the service-owner guard, generated ownership/dependency reports, and DLNA docs. Inventory: 225 App sources / 169 feature-specific App adapters; DLNA owns 16 implementation files and 14 source tests. No Gradle or Android build/test execution was performed.

## Continuation 111 — DLNA relay implementation and regression suite

Moved the plain-Java `DlnaRelay163` HTTP/media relay and its local-server regression test into `:feature:dlna`. Removed stale App/feature imports from the test and updated the relay-header guard to follow the module owner. Together with continuation 110, DLNA now owns the service-resource owner, relay, protocol implementations, and their tests; the Android foreground Service remains in App. No behavior or public package name changed. The refreshed source inventory is 224 App production files / 168 feature-specific App adapters; DLNA has 17 module implementation files and 15 test sources. Static checks were rerun; no Gradle/JUnit execution was performed.

## Continuation 112 — Home account gateway ownership

Moved `HomeAccountGateway191` from App into `:feature:home`. The module now owns the Firebase account-read adapter and declares the Firebase Database dependency; it returns only the existing `AccountSnapshot191` fields and exposes no `DatabaseReference` to the screen. Its string conversion retains the prior null/trim/failure behavior. App's Home presentation and dialog remain host-owned. Updated Gradle/Python ownership guards and Home docs. Inventory: 223 App production sources / 167 feature-specific App adapters. This changes ownership only; account data paths, backend schema, and writes were not changed. No Gradle/Android build or tests were run.

## Continuation 113 — Favorites-owned Main persistence port

Moved the `MainPersonalLibraryAccess191` contract from the Main host package into `:feature:favorites` as `PersonalLibraryAccess191`. Updated Main's scope contract and App composition to depend on the feature-owned API; the App remains responsible for constructing the Data-backed implementation. This removes a Favorites-owned capability from the Main package without moving Android screen behavior or changing storage. Updated static architecture checks and ownership documentation. Inventory: 222 App sources / 166 feature-specific App adapters. No Gradle/Android build or JUnit execution was run.

## Continuation 114 — Sources protocol contract ownership

Moved the Stalker transport/session/catalogue/series workflow contracts, compatibility aggregate, and opaque payload type from App into `:feature:sources`; the six public boundary types now compile from the feature module while JSON/Volley implementations remain App composition adapters. Also moved the independent Xtream catalogue and episode ports into `:feature:sources`; `XtreamRequestPort191` and its aggregate remain App-owned because they still expose App's `SourceRequests191` Android resource owner. Added explicit architecture guards for source ownership and updated the Sources/Data separation note. Inventory now reports 214 App production sources / 158 feature-specific App adapters; Sources App adapters=40 and feature implementation files=14. Static verification: architecture contracts 205/205, integrated runner 140/140, project audit 675 assigned files, feature dependency graph 525 files/597 symbols/147 edges/0 ambiguous, Gradle module graph 24 modules/51 edges/0 cycles/0 forbidden edges, and `git diff --check` passed. No Gradle/Android build, test execution, or APK was run. App still contains extensive host and composition code; comprehensive ownership completion remains open.

## Continuation 115 — Cast manifest provider ownership

Moved `CastOptionsProvider` from App to `:feature:cast`, where the Cast SDK dependency is already declared. Removed its compile-time dependency on `MainActivityEntryPoint191`; the provider now keeps the same manifest-facing class and explicit `com.rabie.tv2.features.main.MainActivity` target name. AndroidManifest remains unchanged, while notification PendingIntent construction and `CastProxyService143` stay in App because they are host service bridges. Added an architecture ownership assertion and updated the Cast ownership note. Inventory: 213 App production sources / 157 feature-specific App adapters; Cast has 3 App adapters and 4 module implementation files. Verification: full integrated static runner 140/140, architecture contracts 206/206, project audit 675 assigned files, Cast screen boundary 7/7, Cast session 3/3, and module graph 24 modules/51 edges/0 cycles/0 forbidden production edges. No Gradle/Android build or tests were run. The full App ownership/composition reduction remains incomplete.

## Continuation 116 — Catalogue state capability ownership

Moved `SourceCatalogueAccess191` into `:feature:sources` and `PlaybackCatalogueAccess191` into `:feature:catalogue`. Both are now public, platform-neutral capability contracts; Main composition remains the adapter over the existing Catalogue presentation state, and App Sources/Player consume only the focused contracts. Updated the owning guards and feature notes. The lexical dependency graph now explicitly permits only the exact `app-host:player -> feature:catalogue` edge whose sole symbol is `PlaybackCatalogueAccess191` (in addition to the existing Main-to-Favorites port); all other host-to-sibling-feature edges remain forbidden. Inventory: 211 App production sources / 155 feature-specific App adapters; feature Catalogue implementation count=5 and Sources count=15. Verification: integrated static runner 140/140, architecture contracts 207/207, source/catalogue access guard 8/8, audit 675, dependency graph 525 files/597 symbols/148 edges/0 ambiguous, Gradle graph 24/51/0 cycles/0 forbidden. No Gradle/Android build or test execution. Broad App host/UI review and comprehensive extraction remain unfinished.

## Continuation 118 — Xtream request-resource inversion

Removed the last `SourceRequests191`/Volley-shaped dependency from the Xtream workflow contract. `XtreamRequestPort191` and the compatibility aggregate `XtreamDataPort191` now belong to `:feature:sources`; the request contract accepts the feature-owned `XtreamRequestResources191` capability (Domain transport plus request lease only). App composition implements that capability over its existing per-screen `SourceRequests191` and `VolleyCatalogueTransport`, preserving XTREAM generation capture, atomic callback delivery, cancellation attachment, and request completion behavior. `MainXtreamScope191` now receives only the neutral capability for this workflow. Updated static guards and docs. Inventory: 210 App production sources / 153 feature-specific App adapters; Sources feature implementation/contracts=18, App Sources adapters=37. Verification after the move: integrated static runner 140/140, architecture contracts 207/207, Xtream ports 11/11, source/Data boundary PASS, audit 677 assigned files, dependency graph 527 files/599 symbols/148 edges/0 ambiguous, module graph 24/51/0 cycles/0 forbidden, `git diff --check` PASS. No Gradle/Android build or test execution. Full remaining App host/UI and composition review remains open.

## Continuation 119 — Complete Xtream feature contracts and Cast lifecycle capability

Completed the Sources-side Xtream contract move: `XtreamDataPort191` (the aggregate), `XtreamRequestPort191`, and the new neutral `XtreamRequestResources191` now all live in `:feature:sources`. The neutral resources API exposes only Domain `TextRequestTransport` plus `SourceRequestCoordinator191.RequestLease`; `XtreamRequestResourcesAdapter191` in App adapts the existing `SourceRequests191` queue/tag and XTREAM lease. Main Xtream no longer receives the concrete SourceRequests object for that workflow. Request generation, atomic delivery, cancellation, and completion checks remain green.

Also moved Main's tiny Cast lifecycle capability into `:feature:cast` as `CastSessionAccess191`; App composition implements that exported contract over the existing screen-scoped Cast owner. The graph guard permits only the exact Main-to-Cast capability symbol, retaining prohibition on other sibling-feature edges. Updated architecture checks and Cast/Sources docs. Full integrated static runner 140/140; contracts 207/207; Xtream ports 11/11; protocol generation 13/13; request lease guard 13 checks; Cast session guard 4/4; project audit 678 assigned files; ownership inventory app=210/app_feature_adapters=153; dependency graph 528 files/599 symbols/149 edges/0 ambiguous; Gradle graph 24 modules/51 edges/0 cycles/0 forbidden edges; diff check PASS. No Gradle/Android build or tests were run. Broad App screen and host-composition reduction remains unfinished.

## Continuation 120 — Home-owned update binding and state

Moved `HomeUpdateBinding191` and `HomeUpdateState191` from the App Updates package into `:feature:home`. Kept the feature updates module as a pure JVM owner of Update policy/state that it actually uses; the Home module depends only on Core lifecycle for the Android host base and has no sibling-feature dependency. Split the state regression coverage so Home state isolation is tested under the Home owner and Login continuation remains tested under Updates. App-only install/download UI extensions stay in App. Updated the focused Home guard and the lexical graph's exact `app-host:updates -> feature:home` allowance for `HomeUpdateBinding191`; broader sibling-feature edges remain rejected. Verification: Home update guard 6/6; full integrated source checks 140/140; audit 680 assigned files; ownership inventory app=210/app adapters=153, Home implementation=10/tests=2; graph 530 files/599 symbols/148 edges/0 ambiguous; Gradle module graph 24 modules/52 edges/0 cycles/0 forbidden; diff check PASS. No Gradle/Android build or tests executed. The remaining App UI and host integration scope is still open.

## Continuation 121 — Downloads orchestration ownership

Moved the production `OfflineDownloads148` orchestration facade into `:feature:downloads` with its existing persistence, preflight, and DownloadManager adapter peers. Removed the feature module's direct reference to App-owned `OfflineLibraryActivity148`; `installEntry` now accepts a launch callback, and Home/Login composition supplies the Activity launch. Existing persistence keys, directory/file handling, enqueue operation generation ownership, DownloadManager lifecycle delegation, public facade operations, and user-facing flow were preserved. Updated offline ownership docs and guards. Verification: Downloads boundary 21/21, Home-to-Downloads boundary 3/3, full integrated static runner 140/140, architecture contracts 207/207, organization audit 680 assigned files, ownership inventory app=209/app_feature_adapters=152 and Downloads module=4 implementations/3 test sources, dependency graph 530 files/599 symbols/150 edges/0 ambiguous, Gradle graph 24 modules/52 edges/0 cycles/0 forbidden edges, and diff check PASS. No Gradle/Android build or test execution. Remaining App host/UI code is still under review; this is not completion of the entire reengineering.

## Continuation 122 — Login-owned update adapter; remove empty Updates module

Moved the Login update binding (`LoginUpdateBinding191`) and Login update screen workflow adapter (`LoginActivityUpdates.kt`) to the Login ownership boundary: the binding now lives in `:feature:login` and exports its required Core lifecycle/Firebase API; Login state and the typed continuation are also owned by Login. The app Login composition consumes this feature-owned binding. Home's update state/binding remain in Home, while shared UpdatePolicy stays in Domain and Home update install/download UI remains in the Android host.

After both screen states had their real owning modules, removed the now-empty `:feature:updates` Gradle module, its App dependency and its test task; moved the Login state regression under the Login module and updated Settings, architecture boundaries, tooling, and current architecture docs. Removed one stale updates wildcard from DLNA. There are now 23 Gradle modules. Verification: integrated static runner 140/140; architecture contracts 206; project audit 680 assigned files; inventory app=208/app adapters=151, Login module=9 implementations/3 tests; dependency graph 530/599/147/0 ambiguous; Gradle graph 23 modules/51 edges/0 cycles/0 forbidden edges; diff check PASS. Update-policy and Login coordinator guards passed. No Gradle/Android build, JUnit, or APK was run. App update installation UI remains host-owned by design; wider App UI extraction is still in progress.

## Continuation 123 — Finish Updates namespace cleanup

Moved `LoginActivityUpdates.kt` into the App Login package and `HomeActivityUpdates.kt` into the App Home package, so their host-specific update flows now sit alongside the screens they extend. The feature-owned Login binding/state/continuation and Home binding/state remain in their respective Android feature modules. Removed obsolete feature-updates imports from Home composition and an unused updates wildcard in DLNA; `UpdatePolicy191` and archive/verification utilities keep their existing Domain/Core owners. No `features.updates` production package or `:feature:updates` Gradle module remains. Refreshed current feature docs and generated reports. Verification: integrated runner 140/140; architecture contracts 206; audit 680 assigned files; App=208 production sources/151 App feature adapters; 17 App feature packages; graph 530 files/599 symbols/143 edges/0 ambiguous; Gradle graph 23 modules/51 edges/0 cycles/0 forbidden; diff check PASS. No Gradle/Android build or tests were run. Remaining App player/main/source UI and Activity/Service host integrations remain to be reviewed.

## Continuation 124 — Sources screen-resource owner

Moved `ServerScreenResources191` into `:feature:sources` and made its narrow resource owner public so Main's scoped binding/session can consume it from the owning module. It still owns only source-screen AlertDialogs and the file picker; App continues to own Activities, request queues, and composition. Declared the exact AndroidX Activity/AppCompat APIs required by its public surface. Updated the source-session and architecture ownership guards. Verification: integrated static runner 140/140, source feature session 7/7, Main source runtime access 5/5, architecture contracts 206, audit 680 assigned files, inventory app=207/app adapters=150 and Sources=19 module implementations/5 tests, dependency graph 530 files/599 symbols/144 edges/0 ambiguous, Gradle graph 23 modules/51 edges/0 cycles/0 forbidden, diff check PASS. No build or tests were run. Main/Player/Sources activity-bound code remains to be reviewed.

## Continuation 125 — Home update flow fully feature-owned

Moved the remaining Home update UI/download-install extensions from App into `:feature:home`; `HomeUpdateBinding191` and `HomeUpdateState191` were already there. Only `checkAppUpdate()` and `homeInstallFromFile()` are public module extensions because App composition invokes those two operations; internal flow helpers remain module-local. Home now declares AppCompat explicitly and consumes only existing Core/Domain dependencies, with no feature-to-feature dependency. The Login update workflow and binding likewise sit under the Login feature namespace/boundary. Home screen composition remains responsible for creating the host and requesting the feature operations; shared policy stays in Domain. Full integrated verification 140/140, architecture contracts 206, local type import audit 1,977 resolved imports/534 files, audit 680, inventory app=206/app adapters=149/Home=11 module implementations/2 tests, graph 530/599/145/0 ambiguous, Gradle 23/51/0 cycles/0 forbidden, diff check PASS. No Gradle/Android build or test execution. App still retains Login's host update flow and other Activity-specific integrations; full reengineering remains incomplete.

## Continuation 126 — Sources screen-session ownership

Moved `SourceFeatureSession191` and its screen-isolation regression from the App tree into `:feature:sources`. The module now owns construction and lifecycle of the Sources request/screen resources and protocol/session state; App composition still injects the Data reachability probe and source-change callback. Updated source/test readers, Gradle ownership checks, architecture guards, Sources documentation, and generated project/dependency inventories.

Current static results: integrated suite **140/140**, architecture contracts **206**, ownership audit **681** files/resources, source graph **531/600/145/0 ambiguous**, Gradle graph **23/51/0 cycles/0 forbidden edges**. No Gradle compile or JUnit execution is possible in this sandbox because Java/JDK is absent. The wider App host/composition review and final Android build/release validation remain incomplete; no APK is claimed.

## Continuation 127 — Complete request-capability ownership review

Transferred Catalogue's narrow request-queue/generation capability to the Sources module, and Player's queue/tag/generation/portal-preparation capability to `:feature:playback`; App composition continues implementing both over the same screen-scoped Sources owner. Updated exact cross-owner capability allowances, module API dependencies, static guards, feature documentation, and regenerated inventory. The R5 graph tool now propagates failure exit codes so its integrated verification cannot silently accept forbidden edges.

Current inventory: App **203** production sources / **145** host adapters; Sources **22** module implementations / **6** module tests; Playback **2** implementations. Verification: integrated source suite **140/140**, architecture contracts **206**, local type imports **1,983/535**, R5 lexical graph **531 files / 600 symbols / 147 edges / 0 ambiguous**, Gradle graph **23 modules / 51 edges / 0 cycles / 0 forbidden production edges**. Android/JUnit compilation is still blocked by the absent JDK; no APK or final-device validation is claimed.

## Continuation 128 — Attempt to build Debug APK

Installed a Java 17 runtime from the allowed PyPI host and tried `./gradlew :app:assembleDebug` with that runtime. The wrapper failed downloading Gradle 8.5 from `services.gradle.org` with an SSL handshake failure before Gradle started. The package provides no `javac`, and no Android SDK/android.jar is present. No APK was produced; the queued remote Actions run is not evidence for the uncommitted workspace. Static verification remains 140/140 only.
