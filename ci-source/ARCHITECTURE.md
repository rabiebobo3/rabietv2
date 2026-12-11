# RabieTV2 — هيكلة المشروع

> المرجع الحالي بعد إنهاء فصل الشاشة الرئيسية: [COMPLETE-SCREEN-ARCHITECTURE-191-AR.md](docs/COMPLETE-SCREEN-ARCHITECTURE-191-AR.md). وثائق الدفعات السابقة تسجل حالتها التاريخية، ولا تمثل تلقائيًا الحالة الحالية أو أرقام تحقق هذه النسخة.

تطبيق Android (هاتف + Android TV) لعرض القنوات والأفلام والمسلسلات مع Cast وDLNA وتحميل للمشاهدة دون اتصال.

## الموديولات
| الموديول | المسؤولية | يعتمد على |
|---|---|---|
| `domain` | قواعد وسياسات ونماذج بلا Android (منها `domain/playback`: التشغيل الذكي وheartbeat وتنسيق السطح) | — |
| `data` | الشبكة، فك الاستجابات، التخزين، تحويل بيانات المزوّد | `domain` |
| `app` | الشاشات وجسور Android ودورة الحياة | `domain`, `data` |

يمنع `gradle/architecture-boundaries.gradle` أن يستورد `data` أي شيء من `app`، ويمنع `domain` من الاعتماد على Android.

## تنظيم `app` (حسب الميزة)
- `application/` — CrashGuard، شاشة الأعطال، خدمة Firebase
- `core/` — أدوات مشتركة: concurrency، diagnostics (`Diag`)، memory، navigation، network، storage، ui، updates
- `compat/catalogue/` — واجهات توافق قصيرة للمستدعين القدامى
- `presentation/` — `adapters/` (محوّلات القوائم) و`dialogs/` و`catalogue/` (حالة الفهرس)
- `features/main` — MainActivity: `runtime/` (إقلاع، إدخال، دورة حياة، ريموت، ربط العروض) و`ui/` و`navigation/` و`util/`
- `features/home`، `features/login`، `features/updates`، `features/guide`
- `features/sources` — `stalker/` `xtream/` `m3u/` `servers/`
- `features/catalogue` — `store/` `screen/`
- `features/playback` — `player/` `recovery/` `smart/` (جسور سياسات `domain/playback`)
- `features/cast` — `live/` `service/` `ui/`
- `features/dlna` — `control/` `live/` `movie/` `media/`
- `features/offline` — `ui/` `core/`

ملاحظة: مجلدات المصدر لا تطابق دائمًا أسماء الحزم (الحزمة الفعلية `com.rabie.tv2`)؛ هذا إرث تاريخي مقصود لأن `AndroidManifest` يشير إلى الأصناف بالحزمة القديمة. نقل ملف بين المجلدات لا يغيّر اسمه ولا حزمته ولا سلوكه.

## مراجعة تنظيم المشروع الحالية
- خريطة كل ملفات الإنتاج والموارد: `docs/PROJECT-FILES.tsv`؛ توليدها: `python tools/audit_project.py`.
- تفاصيل الفصل والتنظيم الشامل الحالي: `docs/PROJECT-ORGANIZATION.md`.
- `features/library` لربط المكتبة الشخصية، و`presentation/home` لرسم صفوف الرئيسية.
- `domain/account` لقبول الدخول والاشتراك، و`domain/home` لاختيار الصفوف، و`domain/guide` لحساب الصلاة.
- `data/home` للخلفيات، و`data/sources/CrossSourceSearch191` للبحث الاحتياطي.
- البناء يتحقق من ملكية الملفات ولا يسمح بإضافة ملف إنتاج خارج الفهرس الموثّق.

## المراجع
- البناء والتوقيع ومفتاح TMDB وCI: `docs/BUILDING.md`
- الحدود المعمارية: `docs/BOUNDARIES.md`
- هيكلة التشغيل (الأساس والنتائج): `docs/playback/PLAYBACK-ARCHITECTURE.md`
- قائمة قبول الجهاز الفعلي: `docs/DEVICE-ACCEPTANCE-191.md`
- تتبّع الأخطاء وخريطة الميزات: `docs/TROUBLESHOOTING.md`
- تحليل البنية المتبقية (قياسات مصحَّحة): `docs/STRUCTURE-ANALYSIS.md`، وخطة الإغلاق: `docs/CLOSURE-PLAN.md`، وترتيب Media3: `docs/playback/MEDIA3-ORDER.md`، وسكربتات القياس: `tools/`
- سجل نقل الملفات: `docs/history/FILE-MOVES-2026-12-06.md`
- تعديل اختياري منفصل (`app:tint`): `optional-patches/app-tint/README.md`
- القبول: `docs/ARCHITECTURE-ACCEPTANCE.md`، والسجل القديم: `docs/history/REFACTOR-LOG-191.md`

## الحالة الفعلية عند تدقيق 2026-12-08
- قياس `tools/measure_main_activity.py` بعد متابعة r3: 354 خاصية depth-1 (76 backing و9 `lateinit` و11 delegated و258 accessor) و332 اسم امتداد فريد؛ القياس السابق على الأرشيف نفسه كان 356 (77/10/10/259).
- بقي اقتران متبادل تقديري بين 10 أزواج ميزات داخل `app`؛ أكبرها main↔playback (40/27) وmain↔sources (33/37) وplayback↔sources (25/14). هذا القياس لم ينخفض في متابعة r3؛ لا يُعرض خفض الحقول بوصفه فصلًا للميزات.
- حدود `domain` و`data` وملكية عدد من جلسات المصدر والفهرس وCast وDLNA وMedia3 موجودة بالفعل؛ التقرير يميز المنفذ من المتبقي.
- `Volley` ما زال مستعملًا و`android:largeHeap` يحتاج قرارًا منفصلًا مبنيًا على قياس الذاكرة؛ لم يتغير أي منهما.
- لم يبدأ Gradle في هذه البيئة لأن تنزيل Gradle 8.5 فشل بسبب DNS؛ لذلك لا توجد نتائج بناء/اختبار/Lint/R8/APK أو تجربة جهاز لهذا المصدر. انظر `docs/REFACTOR-AUDIT-R3.md` و`docs/DEVICE-ACCEPTANCE-191.md`.

## r3 repair execution notes

- The search snapshot (`searchActive` and the pre-search item snapshot) is owned by `presentation/catalogue/CatalogueScreenState`; `MainSearch`, `MainNavigation`, and `MainOrder` use that owner directly. Empty snapshots restore as empty lists, and source activation discards a prior-source search snapshot.
- Heartbeat scheduling is now owned by `domain/playback/HeartbeatTaskOwner191`; `MainLiveRecovery` delegates start/stop, `MainHeartbeat191` supplies the Android Handler adapter, and `MainLifecycle191` closes the owner. See `docs/playback/HEARTBEAT-OWNERSHIP-191.md`.
- The exact changes and their verification limits are in `docs/REFACTOR-EXECUTION-R3-NEXT.md`. Gradle 8.5 and Android SDK are unavailable in the environment, so Android compile, project JUnit, Lint, R8, signed Release, and device tests were not run. This is not completion of the broader MainActivity, source, Cast, DLNA, or feature-boundary refactor.

## r3 continuation — Heartbeat and DLNA ownership follow-up

- `HeartbeatPort191.post` now carries the originating Tick identity. `MainHeartbeat191` captures channel identity plus the active-source lease at scheduling time and routes recovery actions through `HeartbeatTaskOwner191.postOwned`; stop/restart/close and source/channel changes reject old work. Pending periodic Tick scheduling is coalesced. This is scheduling ownership only; recovery counters/state and ExoPlayer ownership remain separate.
- `DlnaControlTransport191` now associates an active SOAP connection with a command ticket; command replacement/source cancellation disconnects the active connection. The actual `DlnaSend191` application call passes its ticket. Movie relay service stop now invokes both legacy relay shutdown methods, but active movie-relay sockets/upstreams are not yet comprehensively registered/cancelled.
- Source activation remains owned by `SourceRuntime191`; existing M3U/Xtream/Scoped Stalker paths retain captured-lease checks. The priority feature coupling counts remain unchanged (10 mutual pairs). No broad feature-boundary migration is claimed.
- See `docs/REFACTOR-EXECUTION-R3-CONTINUATION.md` for the resource ledger, closure matrix, added test inventory, and exact verification limits. Gradle/SDK/signing prerequisites remain unavailable; no APK or device acceptance is claimed.
- Cast follow-up: `CastProxyService143.onDestroy` retires only its owned generation and clears the pending readiness callback, avoiding retention/delivery after service teardown. `CastRelay143` strips credential-bearing headers on cross-origin redirects and blocks HTTPS→HTTP downgrade.
- DLNA follow-up: `DlnaControlTransport191` owns/disconnects the active SOAP connection by command ticket. `DlnaMediaHttp191` and live `openFollow` reject TLS downgrade; `DlnaCastService` invokes movie relay shutdown hooks, though those legacy movie relays still need active-client/upstream registries.

## R3 final continuation (2026-12-08)

The final continuation adds a per-generation `MovieRelaySession191` owner for the MovieRelay172/174 listener, worker executor, accepted client sockets, upstream connections/streams, and SOAP command resources. `prepare` replaces and closes the old generation; `shutdown` is idempotent; command tickets cancel in-flight SOAP resources. `MainDlna` and `MovieDlnaRuntime191` bind the ticket to their actual call paths. See `docs/REFACTOR-EXECUTION-R3-FINAL-CONTINUATION.md` for the resource ledger and local JVM harness evidence.

M3U downloads now retain an active `HttpPlaylistDownloader` reference in the Activity adapter and disconnect the active connection on source cancellation. Stalker and Xtream keep their captured source-lease callback gates. Heartbeat harness evidence was corrected to expect invalid `postOwned` contexts to be rejected before enqueue; fresh JARs were compiled from the final source tree and the Tick→post→postOwned path was exercised with a JVM scheduler adapter.

This increment does not complete feature decoupling: the measured main↔playback, main↔sources, and playback↔sources mutual references remain. Scheduling ownership is not recovery-state ownership or Player ownership. Android Handler integration, Gradle/JUnit, Android compile, Lint, R8, Release signing, APK verification, and real Cast/DLNA receiver tests remain unavailable/unverified in the current environment.
