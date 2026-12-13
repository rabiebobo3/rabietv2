# RabieTV2 191 — execution record for remaining fixes

## Scope and immutable input

- Input: `RabieTV2-191-r3-continuation-final-source.zip`
- Input SHA-256: `9e5495bff8f1e1a6a7a57aa08b31806d2457b5a32d95cdc54271a7549f3d9dba`
- Work was performed in a separate extracted tree. The input archive copy at `../input-immutable.zip` was not modified.
- No APK or signing keystore was present in the archive or the supplied workspace.
- `app/google-services.json` was excluded from the output source archive because it contains Firebase API-key configuration; the immutable input copy remains unchanged. Restore the project-specific file privately before a Google Services build. `.gitignore` now excludes it.
- `RabieTV2-191-r3-improvements-trial-source.zip` was not present in the supplied workspace; no claims are made about its contents.

## Implemented changes

### M3U request ownership

The previous `MainM3u.fetchM3U` sequence checked `PlaylistLoadIdentity191.isCurrent()` and then, in a separate `synchronized(this)` block, cancelled/replaced `activePlaylistDownloader191`. The check and owner assignment were not atomic. A delayed old worker could therefore pass the earlier check, then cancel the downloader installed by a newer worker.

Changes:

- Added `domain/.../PlaylistRequestOwner191.kt` as the single synchronized owner of the active request.
- `begin`, cancellation-handle registration, source/generation validation, explicit cancellation, and completion all serialize on the same short lock.
- Previous cancellation callbacks execute only after ownership has been replaced and outside the lock; blocked I/O is not performed while holding the owner lock.
- A stale worker registering late cancels only its own newly created downloader.
- A request can release the owner slot only if it is still the active request.
- Request identity is bound to the M3U generation and captured source-activation lease. A→B→A cannot revive the original A lease.
- `MainM3u.fetchM3U` uses the owner for request admission, cancellation registration, UI-result gating, and completion. `cancelSourceRequests` revokes the same owner. The old `activePlaylistDownloader191` field and split synchronization were removed.
- `HttpPlaylistDownloader` retains the 128 MiB production cap; its limit is injectable for a small deterministic oversize test.

New tests authored (not run by Gradle because Gradle could not be downloaded):

- delayed A registration after B starts;
- A completion after B starts;
- cancellation before late registration;
- cancellation while the downloader is blocked reading;
- A→B→A with distinct activation leases;
- old completion cannot release B;
- stale result cannot reach the UI gate;
- application wiring uses the shared owner for admission, cancellation, result validation, and completion;
- oversize response removes partial temporary files.

Existing downloader tests already cover HTTP failure, read failure, cancellation while blocked, and empty response behaviour. Empty response remains the pre-existing empty-file behaviour; no new semantic change was made.

### Relay 174 probe cancellation

The existing `MovieRelay174.probe` used `open(null, ...)`, so its connection was outside `MovieRelaySession191` and outside the command cancellation registry. The production `MovieDlnaRuntime191` invoked it with a command ticket but the probe did not receive that ticket. A blocked probe read could therefore survive a source/command replacement until timeout.

Changes:

- Added a command-ticket-aware probe overload.
- Probe connections are registered before connect/response work and removed on every exit path.
- `beginCommand`, `cancelCommands`, and `shutdown` revoke the ticket and disconnect registered probe connections.
- The production runtime passes its command ticket into the probe.
- Added a blocked-read cancellation regression test.

Cancellation is local: it interrupts a probe or local SOAP/relay I/O, but it cannot roll back a SOAP command that the receiver has already accepted.

## Verification actually completed

| Check | Result | Evidence / limitation |
|---|---|---|
| Input SHA-256 | PASS | Matches recorded hash exactly |
| Package/version config | PASS | `com.rabie.tv2`, code 191, version `10.9-mac148-complete-191` unchanged |
| R8/resource-shrink config | PASS (configuration only) | Release still has `minifyEnabled true`, `shrinkResources true`; no Release build performed |
| Manifest permissions/components | PASS | Parsed manifest permission and component tuples equal the immutable input |
| Domain/Data import boundary scan | PASS | Static source scan matching configured import restrictions |
| Relay 174 Java compile | PASS | `javac` compiled `MovieRelay174` and `MovieRelaySession191` with a minimal diagnostics stub; Java 17 |
| Relay ownership Java tests | 4 methods PASS | Direct Java runner invoked the four methods in `MovieRelayOwnership191Test`, including the new blocked-probe cancellation test. This is not the Gradle/JUnit suite. |
| Gradle domain tests | NOT RUN | `./gradlew :domain:test --no-daemon --stacktrace` exited 1 because wrapper could not resolve `services.gradle.org` (`UnknownHostException`) while fetching Gradle 8.5 |
| Full app/data tests | NOT RUN | Same unavailable Gradle distribution; no test discovery/count can be reported |
| Robolectric | NOT RUN | Gradle unavailable; no Robolectric execution claimed |
| Lint Release app + Data | NOT RUN | Gradle unavailable; no Lint model/report claimed |
| Android Release APK / R8 / resource shrinking | NOT RUN | Android SDK variables unset and SDK not found; Gradle distribution unavailable |
| Signature verification | BLOCKED | No original APK and no original keystore/signing environment variables supplied; no replacement certificate was created |
| TMDB | UNVERIFIED / unavailable | `RABIE_TMDB_KEY` absent and no `local.properties`; no valid key was supplied, so no TMDB functionality test is claimed |
| Device / TV / provider acceptance | NOT RUN | No Android device, TV/Cast receiver, DLNA receiver, or provider account was supplied |

## Remaining work and limits

- The full responsibility split of `MainActivity` and the wider main↔playback↔sources dependency graph was not completed. The M3U request owner is now a real Domain component used by the production M3U path, but this is not proof that the entire architecture is complete.
- The full deterministic M3U suite and application wiring tests were authored but could not be compiled or executed because the Gradle wrapper could not download Gradle 8.5. Their pass/fail count is therefore **not available**.
- Relay 172/174 resource ownership tests were manually invoked as described, but this does not replace the full project test suite or device testing.
- DLNA direct and relay SOAP command paths still have an unavoidable boundary: local cancellation can disconnect a local connection and prevent work not yet sent, but cannot undo a command already delivered to the receiver. No claim of remote rollback is made. A full direct/relay A→B→A stress suite remains outstanding.
- Heartbeat production code was not changed in this batch and its complete channel/source/lifecycle callback matrix was not rerun. The earlier source-specific JAR is not used as evidence here.
- Xtream, Stalker, pagination, search, reconnect, playback, Cast, and real-device behaviour were not fully revalidated in this batch.
- No APK is delivered because building and signing it under the requested identity is not possible without the Android SDK, Gradle distribution, original signing material, and original APK for certificate comparison.

## Compatibility

- No application ID, version code, version name, manifest permission, or manifest component was changed.
- No DLNA/Cast feature was removed or disabled.
- No user data format, settings key, provider URL, provider header, retry policy, or timeout was changed in this batch.
- No OTA or APK replacement was performed.

## تحديث r4.1 — حالة MainActivity والمالكين

هذا الملف يحتفظ بسجل تنفيذ r3 التاريخي؛ لا تستخدم ملاحظة «full responsibility split of MainActivity was not completed» كحالة r4.1 الحالية. في r4.1 أصبح `MainActivity.kt` مدخلًا خفيفًا لدورة الحياة يمرر إلى `MainScreenComposition191`، مع 54 binding contracts و354 Actions. قياس `tools/measure_main_activity.py` على شجرة r4.1 الحالية يثبت خاصية مفوضة واحدة فقط، دون حقول خلفية أو `lateinit` في Activity. كما أن فحص الامتدادات القديمة يعطي صفرًا وفق مطابقة الأسماء البسيطة في `tools/feature_coupling.py`؛ لا يعني ذلك أن كل اعتماد runtime قد اختفى.

أضيف في متابعة r4.1 مالكا خدمة مستقلان: `DlnaServiceSessionOwner191` لموارد خدمة DLNA، و`CastProxySessionOwner191` لجيل طلب البروكسي وcallback الجاهزية. تفاصيلهما والتحقق المتاح في `docs/architecture/R4.1-ARCHITECTURE-STATUS-191-AR.md`. تبقى اختبارات Gradle/Robolectric وAndroid compile/Lint/R8/APK وقبول الأجهزة غير منفذة في البيئة الحالية بسبب تعذر تنزيل Gradle 8.5 وعدم توفر Android SDK ومفاتيح التوقيع.
