# RabieTV2 — هيكلة المشروع

> **آخر متابعة للهيكلة:** أصبحت جلسات `:feature:history` و`:feature:playback` وحدات فعلية متصلة بالتركيب؛ بوابة Settings المشتركة في `:core`، وجذر App يركّب توجيه Catalogue بين ميزاته بدل اعتماد Feature على Feature. ما زالت موائمات وشاشات كثيرة في App، والتحقق الثابت لا يغني عن Android build. راجع [التدقيق المعماري](docs/architecture/FINAL-ARCHITECTURE-AUDIT-191-AR.md) للحالة والقيود.

> المرجع التنفيذي الشامل للحدود والملكية وخطوات التحقق: [REORGANIZATION-MASTER-191-AR.md](docs/architecture/REORGANIZATION-MASTER-191-AR.md).

> المرجع الحالي بعد إنهاء فصل الشاشة الرئيسية: [COMPLETE-SCREEN-ARCHITECTURE-191-AR.md](docs/architecture/COMPLETE-SCREEN-ARCHITECTURE-191-AR.md). وثائق الدفعات السابقة تسجل حالتها التاريخية، ولا تمثل تلقائيًا الحالة الحالية أو أرقام تحقق هذه النسخة.

> فهرس التوثيق كاملًا (حالي/تاريخي/مُولَّد): [docs/README.md](docs/README.md) — ومراجعة تنظيم الهيكلة: [docs/architecture/STRUCTURE-REVIEW-R6-AR.md](docs/architecture/STRUCTURE-REVIEW-R6-AR.md).

تطبيق Android (هاتف + Android TV) لعرض القنوات والأفلام والمسلسلات مع Cast وDLNA وتحميل للمشاهدة دون اتصال.

## الموديولات
| الموديول | المسؤولية | يعتمد على |
|---|---|---|
| `domain` | قواعد وسياسات ونماذج بلا Android (منها `domain/playback`: التشغيل الذكي وheartbeat وتنسيق السطح) | — |
| `core:screen-state` | حالة العرض المؤقتة المشتركة للشاشة (القائمة/التنقل)، Kotlin/JVM بلا Android أو اعتماد على ميزة | مستقل؛ تستخدمه `app` و`feature:catalogue` |
| `data` | الشبكة، فك الاستجابات، التخزين، تحويل بيانات المزوّد | `domain` |
| `app` | الشاشات وجسور Android ودورة الحياة | `domain`, `data` |

يمنع `gradle/architecture-boundaries.gradle` أن يستورد `data` أي شيء من `app`، ويمنع `domain` من الاعتماد على Android، ويمنع بروتوكولات M3U/Xtream/Stalker من تجاوز منافذها إلى Data. أزيلت مراجع Data المباشرة من Core وFeature وPlayback؛ الاستثناءات محصورة في ملفات تركيب App المعلنة في [خطة الهيكلة](docs/architecture/REORGANIZATION-MASTER-191-AR.md).

## تنظيم `app` (حسب الميزة)
- `application/` — Composition Root لتجميع ميزات التطبيق (`composition/main/`)، CrashGuard، شاشة الأعطال، خدمة Firebase
- `core/` — أدوات مشتركة: concurrency، diagnostics (`Diag`)، memory، navigation، network، storage، ui، updates
- `presentation/` — `adapters/` (محوّلات القوائم) و`dialogs/` و`catalogue/` (حالة الفهرس)
- `features/main` — MainActivity: `binding/` (11 screen contracts), `runtime/` (إقلاع، إدخال، دورة حياة، ريموت، ربط العروض) و`ui/` و`navigation/` و`util/`
- `features/home`، `features/login`، `features/updates`، `features/guide`
- `features/sources` — `binding/` (15 contracts), `stalker/` `xtream/` `m3u/` `servers/`
- `features/catalogue` — `binding/` (7 contracts), `store/` `screen/`
- `features/playback` — `binding/` (14 contracts), `player/` `recovery/` `smart/` (جسور سياسات `domain/playback`)
- `features/cast` — `binding/` (1 contract), `live/` `service/` `ui/`
- `features/dlna` — `binding/` (3 contracts), `control/` `live/` `movie/` `media/`
- `features/offline` — `binding/` (1 contract), `ui/` `core/`

ملاحظة: نُقلت عقود Binding الـ54 إلى حزم ميزاتها الفعلية (`com.rabie.tv2.features.<feature>.binding`) مع بقاء أسماء الأصناف. ما زالت ملفات توافق/تنفيذ قديمة كثيرة ضمن `com.rabie.tv2`؛ ترحيلها يتطلب دفعات لاحقة مع مراجعة Manifest وserialization وreflection وR8.

## مراجعة تنظيم المشروع الحالية
- خريطة كل ملفات الإنتاج والموارد: `docs/generated/PROJECT-FILES.tsv`؛ توليدها: `python tools/audit_project.py`.
- تفاصيل الفصل والتنظيم الشامل الحالي: `docs/architecture/PROJECT-ORGANIZATION.md`.
- `features/library` لربط المكتبة الشخصية، و`presentation/home` لرسم صفوف الرئيسية.
- `domain/account` لقبول الدخول والاشتراك، و`domain/home` لاختيار الصفوف، و`domain/guide` لحساب الصلاة، و`domain/catalogue/OrderPolicy` لترتيب المجموعات والعناصر؛ مستهلكو ترتيب الكتالوج يستدعون السياسة مباشرة دون واجهة `OrderPolicy156` في App.
- `data/home` للخلفيات، و`data/sources/CrossSourceSearch191` للبحث الاحتياطي.
- البناء يتحقق من ملكية الملفات ولا يسمح بإضافة ملف إنتاج خارج الفهرس الموثّق.

## المراجع
- البناء والتوقيع ومفتاح TMDB وCI: `docs/guides/BUILDING.md`
- الحدود المعمارية: `docs/architecture/BOUNDARIES.md`
- هيكلة التشغيل (الأساس والنتائج): `docs/architecture/playback/PLAYBACK-ARCHITECTURE.md`
- قائمة قبول الجهاز الفعلي: `docs/guides/DEVICE-ACCEPTANCE-191.md`
- تتبّع الأخطاء وخريطة الميزات: `docs/guides/TROUBLESHOOTING.md`
- تحليل البنية المتبقية (قياسات مصحَّحة): `docs/architecture/STRUCTURE-ANALYSIS.md`، وخطة الإغلاق: `docs/history/CLOSURE-PLAN.md`، وترتيب Media3: `docs/architecture/playback/MEDIA3-ORDER.md`، وسكربتات القياس: `tools/`
- سجل نقل الملفات: `docs/history/FILE-MOVES-2026-12-06.md`
- تعديل اختياري منفصل (`app:tint`): `optional-patches/app-tint/README.md`
- القبول: `docs/architecture/ARCHITECTURE-ACCEPTANCE.md`، والسجل القديم: `docs/history/REFACTOR-LOG-191.md`

## الحالة الحالية بعد متابعة إعادة تنظيم جلسات الميزات

- `MainActivity` بقي مدخل Android خفيفًا؛ قياس `tools/measure_main_activity.py` على r4.1 الحالي: خاصية مفوضة واحدة فقط، 12 دالة عضو، صفر `lateinit` وحقول خلفية على مستوى Activity.
- شاشة Main تستخدم 54 binding contracts موزعة الآن داخل حزم الميزات المالكة، و354 Actions. هذه خطوة ملكية package فعلية، لكنها لا تعني اكتمال استقلال الميزات أو نقل كل تنفيذها.
- أضيفت ملاك جلسات مستقلة لكل من Sources وCatalogue وPlayback وCast وDLNA. حالة جلسة Stalker البروتوكولية ضمن Sources، بينما حالة صفحات Stalker ضمن Catalogue.
- `PlaybackPlayerOwner191<P>` في Domain يملك مرجع اللاعب النشط والاحتياطي؛ وربط/فصل `PlayerView` لمسارات Nova وPlaybackStart وFailover يمر عبر `SurfaceCoordinator191`.
- `tools/feature_coupling.py` الحالي لا يجد امتدادات `MainActivity` قديمة ولا أزواج اقتران متبادل وفق المطابقة الاسمية البسيطة. هذا لا يثبت غياب كل اعتماد runtime أو كل تفاعل بين الميزات.
- حدود Gradle ما زالت `app` و`data` و`domain`؛ لم تُحوّل كل feature إلى Gradle module مستقل. `data` يعتمد على `domain` فقط، و`domain` يبقى مستقلًا عن Android.
- التحقق التفصيلي وعدد الاختبارات التي شُغلت محليًا والقيود موجود في `docs/architecture/R4.1-ARCHITECTURE-STATUS-191-AR.md`. تنزيل Gradle 8.5 تعذّر بسبب DNS، لذلك لا توجد نتائج Android build أو Gradle/JUnit/Robolectric أو Lint/R8/APK أو تجربة جهاز لهذه النسخة.

الأقسام التالية تسجل r3 تاريخيًا ولا تصف تلقائيًا حالة r4.1 الحالية.

## r3 repair execution notes

- The search snapshot (`searchActive` and the pre-search item snapshot) is owned by `presentation/catalogue/CatalogueScreenState`; `MainSearch`, `MainNavigation`, and `MainOrder` use that owner directly. Empty snapshots restore as empty lists, and source activation discards a prior-source search snapshot.
- Heartbeat scheduling is now owned by `domain/playback/HeartbeatTaskOwner191`; `MainLiveRecovery` delegates start/stop, `MainHeartbeat191` supplies the Android Handler adapter, and `MainLifecycle191` closes the owner. See `docs/architecture/playback/HEARTBEAT-OWNERSHIP-191.md`.
- The exact changes and their verification limits are in `docs/history/REFACTOR-EXECUTION-R3-NEXT.md`. Gradle 8.5 and Android SDK are unavailable in the environment, so Android compile, project JUnit, Lint, R8, signed Release, and device tests were not run. This is not completion of the broader MainActivity, source, Cast, DLNA, or feature-boundary refactor.

## r3 continuation — Heartbeat and DLNA ownership follow-up

- `HeartbeatPort191.post` now carries the originating Tick identity. `MainHeartbeat191` captures channel identity plus the active-source lease at scheduling time and routes recovery actions through `HeartbeatTaskOwner191.postOwned`; stop/restart/close and source/channel changes reject old work. Pending periodic Tick scheduling is coalesced. This is scheduling ownership only; recovery counters/state and ExoPlayer ownership remain separate.
- `DlnaControlTransport191` now associates an active SOAP connection with a command ticket; command replacement/source cancellation disconnects the active connection. The actual `DlnaSend191` application call passes its ticket. Movie relay service stop now invokes both legacy relay shutdown methods, but active movie-relay sockets/upstreams are not yet comprehensively registered/cancelled.
- Source activation remains owned by `SourceRuntime191`; existing M3U/Xtream/Scoped Stalker paths retain captured-lease checks. The priority feature coupling counts remain unchanged (10 mutual pairs). No broad feature-boundary migration is claimed.
- See `docs/history/REFACTOR-EXECUTION-R3-CONTINUATION.md` for the resource ledger, closure matrix, added test inventory, and exact verification limits. Gradle/SDK/signing prerequisites remain unavailable; no APK or device acceptance is claimed.
- Cast follow-up: `CastProxyService143.onDestroy` retires only its owned generation and clears the pending readiness callback, avoiding retention/delivery after service teardown. `CastRelay143` strips credential-bearing headers on cross-origin redirects and blocks HTTPS→HTTP downgrade.
- DLNA follow-up: `DlnaControlTransport191` owns/disconnects the active SOAP connection by command ticket. `DlnaMediaHttp191` and live `openFollow` reject TLS downgrade; `DlnaCastService` invokes movie relay shutdown hooks, though those legacy movie relays still need active-client/upstream registries.

## R3 final continuation (2026-12-08)

The final continuation adds a per-generation `MovieRelaySession191` owner for the MovieRelay172/174 listener, worker executor, accepted client sockets, upstream connections/streams, and SOAP command resources. `prepare` replaces and closes the old generation; `shutdown` is idempotent; command tickets cancel in-flight SOAP resources. `MainDlna` and `MovieDlnaRuntime191` bind the ticket to their actual call paths. See `docs/history/REFACTOR-EXECUTION-R3-FINAL-CONTINUATION.md` for the resource ledger and local JVM harness evidence.

M3U downloads now retain an active `HttpPlaylistDownloader` reference in the Activity adapter and disconnect the active connection on source cancellation. Stalker and Xtream keep their captured source-lease callback gates. Heartbeat harness evidence was corrected to expect invalid `postOwned` contexts to be rejected before enqueue; fresh JARs were compiled from the final source tree and the Tick→post→postOwned path was exercised with a JVM scheduler adapter.

The package-level feature owners share the app host and catalogue state intentionally; their remaining main/source/playback collaboration is exposed through the audited binding contracts, not separate Gradle modules. This does not prove standalone Gradle-module independence. Device-only Cast/DLNA receiver and network tests remain external validation requirements.


## تحقق الهوية والحدود في نسخة المصدر الحالية

- عدّاد دفعات التنظيم الظاهر في الإعدادات منفصل عن إصدار Android؛ آلية رفعه في [STRUCTURE-VERSIONING.md](docs/architecture/STRUCTURE-VERSIONING.md). النسخة الحالية تعرض `الهيكلة 3`.
- دفعة الهيكلة 3 فصلت ملفات المصدر إلى جذور `app/`, `core/`, `domain/`, `data/`, `playback/`, `feature/`, و`tests/` مع إبقاء وحدات Gradle الحالية `:app`, `:data`, و`:domain`. انظر [خريطة الهيكلة 3](docs/architecture/STRUCTURE-MAP-3.md) و[خريطة الاستكمال الحالية](docs/architecture/STRUCTURE-MAP-4-AR.md).
- فُصل سجل المشاهدة إلى `domain/history`، وأصبح تخزينه SQLite في `data/database` مع ترحيل لمرة واحدة من مفتاح SharedPreferences القديم وكتابة مرآتية للتوافق مع الرجوع. بقية التخزين ما زالت ملفات وتفضيلات؛ لا توجد قاعدة عامة ولا موديول Gradle مستقل باسم `core`.
- أضيفت جذور ملكية موثقة لـ`live`, `movies`, `series`، لكن واجهة الكتالوج/التصفح وتدفق المصدر ما زالت مشتركة؛ هذه ليست ادعاءً باستقلال الميزات كـGradle modules. نُقل منطقها المتداخل فقط بعد توفير عقود مستقلة واختبارات تمنع تكرار الحالة.
- لم يتغير `applicationId` أو إعداد Firebase. لم يتوفر JDK في هذه البيئة؛ لذلك لم يُشغّل بناء Android أو اختبارات Gradle بعد هذه التعديلات.
- `applicationId` مثبت على `com.rabie.tv2`، مع `versionCode=191` و`versionName=10.9-mac148-complete-191`.
- `tools/verify_architecture_contracts191.py` يتحقق من اتجاه الموديولات وعزل Domain/Data ومسارات بروتوكولات المصادر والهوية ووجود ملاك الجلسات الأساسية.
- مهمة Gradle `verifyProductionIdentity191` تمنع البناء عند اختلاف هوية الإصدار، ومهمة `verifySourceProtocolDataBoundary191` تمنع بروتوكولات M3U/Xtream/Stalker من تجاوز Ports إلى Data مباشرة.
- الحراس المصدرية لا تستبدل بناء Android أو اختبارات الجهاز، ولا تعني اكتمال إزالة كل روابط الميزات.
