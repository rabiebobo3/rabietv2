# RabieTV2 (191) — Architecture Organization Status (Continuation 105)

## Verified Repository Counts
- `app/src/main/java`: **288** Kotlin/Java production source files
- `data/src/main`: **52** Kotlin/Java data adapter source files
- `domain/src/main`: **132** pure-JVM domain source files
- `tests/unit/domain`: **122** domain unit/concurrency test files
- `tests/unit/app`: **119** app/adapter test files
- `tools/verify_*.py`: **93** static architecture guard scripts (all passing)
- `tools/audit_project.py`: **611** production files/resources assigned, 0 unknown owners

## Domain Module Breakdown (`domain/src/main`)
| Package | Files |
|---|---|
| `domain.sources` | 53 |
| `domain.catalogue` | 19 |
| `domain.playback` | 17 |
| `domain.dlna` | 9 |
| `domain.screen` | 7 |
| `domain.offline` | 5 |
| `domain.search` | 4 |
| `domain.cast` | 3 |
| `domain.model` | 3 |
| `domain.account` | 2 |
| `domain.guide` | 2 |
| `domain.library` | 2 |
| `domain.collections` | 1 |
| `domain.compat` | 1 |
| `domain.home` | 1 |
| `domain.settings` | 1 |
| `domain.storage` | 1 |
| `domain.updates` | 1 |

## Remaining Cross-Feature Coupling (`features/*` → `features.main`)
Measured by exact `import com.rabie.tv2.features.main.` lines outside `features/main`:
| Feature | Imports into `features.main` |
|---|---|
| `sources` | 81 |
| `playback` | 60 |
| `catalogue` | 30 |
| `home` | 11 |
| `cast` | 9 |
| `dlna` | 7 |
| `offline` | 5 |
| `login` | 2 |
| `guide` | 1 |
| `updates` | 1 |

## Highlights Completed Through Continuation 105
- Pure-JVM domain policies extracted and tested across `sources` (Stalker/Xtream/M3U/Failover), `dlna` (endpoint, SOAP, control, movie XML/MIME, media redirects, SSDP discovery, relay headers, HLS playlist, send candidates), `cast` (source, switch, handoff, URL planner), `offline` (preflight, playback format, library status formatter), `library` (home picks), `updates` (metadata/Base64/version gate), and `guide` (match row formatting).
- `MainStalkerCatalogue.kt` missing `import android.net.Uri` fixed (c84).
- `MainUtils.kt` cleaned of dead Android/Media3/Volley/Cast/MainActivity imports (c105).
- App identity preserved (`com.rabie.tv2`, `versionCode 191`, `versionName 10.9-mac148-complete-191`).

## Honest Limits & Remaining Work
- **Not executed in this VM**: Gradle compilation, `kotlinc`/`javac`, JUnit execution, Robolectric, Android Lint, R8/Release shrinking, APK signing/installation, and real-device Cast/DLNA/TV-remote validation (no Android SDK, Kotlin compiler, Gradle distribution, or outbound network available here).
- **Still open architecturally**: Eliminating the remaining 207 cross-feature imports into `features.main` (especially `sources`: 81, `playback`: 60, `catalogue`: 30), moving remaining mutable screen state out of `MainActivity` / binding scopes, and end-to-end runtime verification on a real Android build environment.


## Continuation 106 Update
- Removed **654** definitely unused explicit (non-wildcard) imports across **57** files in `app/src/main/java/com/rabie/tv2` (zero verifier failures; all `93/93` guards PASS).
- Remaining 207 `features/* -> features.main` imports are wildcard/extension imports and require a real Kotlin compiler to dismantle safely.


## Continuation 107 — 2026-12-20 local toolchain / verification update

- Installed and verified local Gradle 8.5, JDK 17.0.20.1, Android SDK Platform 34, and Build Tools 34 under `$HOME/.cache/rabie-toolchain`; the Gradle 8.5 distribution checksum and ZIP integrity pass.
- The first online `:app:assembleDebug` attempt stops at plugin resolution: `com.android.application:8.2.2` is unavailable from the configured Google Maven, Maven Central, and Gradle Plugin Portal repositories in this execution environment. No APK exists from the current source tree. Gradle/JUnit/Robolectric/Lint/R8 and device validations remain outstanding.
- Source-only checks rerun successfully: 675 production/resource files with no unknown owners; 204 architecture contracts; 1,971 project-local type imports across 529 files; 24 Gradle modules, 51 declared project edges, no cycles/forbidden production edges; player/source isolation checks pass. The integrated static suite reports 140 guard scripts passing.
- The latest ownership inventory reports 166 feature App adapters (with 42 Main host/composition files) after Login contracts moved into `:feature:login`, `PrayerManager` moved into `:feature:guide`, DLNA resource/HTTP relay ownership and tests moved into `:feature:dlna`, and Home's Firebase account-read gateway moved into `:feature:home`; this does not meet the requested App-as-composition-only endpoint. Architecture refactoring is explicitly not complete.

## Continuation 108 — Sources request-resource ownership

- Moved `SourceRequests191.kt` into `:feature:sources` while keeping Android/Volley resource behavior and the screen-scoped owner intact; App composition now exposes the existing narrow sibling-feature capability through `SourceRequestAccessAdapter191`.
- Updated all static guards and both source-ownership test readers to resolve the new feature module path. The Sources README now records the ownership and adapter boundary.
- Static validation: integrated R5 suite **140/140** tools passed; project ownership audit **681** production files/resources assigned with no unknown owners; R5 graph **531** files, **600** symbols, **145** edges, no ambiguous symbols; Gradle module graph **23** modules, **51** edges, no cycles/forbidden production edges; architecture contracts **206** checks; Sources session **8/8**, Main source runtime access **5/5**, Stalker attempt owner **12/12**, request coordinator **8/8**, source cancellation boundary **10/10**, protocol completion **16/16**, protocol lease/cancellation checks passed.
- Android validation remains unavailable in this execution: `./gradlew :app:compileDebugKotlin :feature:sources:testDebugUnitTest` exited before Gradle startup because neither `JAVA_HOME` nor a `java` executable is available. No Android compile or JUnit test result is claimed.
- The repository-wide ownership refactor remains incomplete; this increment only closes the outstanding Sources request-owner path and its dependent checks.

## Continuation 109 — Sources session owner moved to feature module

- نقلت `SourceFeatureSession191` واختبارها من App إلى `:feature:sources`. أصبحت الميزة تملك إنشاء جلسة الشاشة التي تجمع Requests وServerScreenResources وحالات Stalker/Xtream/verification/runtime؛ App composition ما زال يحقن مجس Data وcallback تبديل المصدر ويغلق الجلسة ضمن دورة Main.
- عُدلت مسارات حواجز Gradle/Python واختبارات App التي تقرأ المصدر، ونُقل اختبار الملكية إلى مصادر الاختبارات التابعة للميزة.
- نتائج آخر التحقق الساكن بعد النقل: **140/140** أداة متكاملة، **206** عقد معمارية، **681** ملف إنتاج/مورد بلا مالك مجهول، رسم **531 ملفاً / 600 رمز / 145 حافة / 0 التباس**، ورسم وحدات **23 / 51 / 0 دورة / 0 حافة محظورة**. الحراس المركزة: session **8/8**، failover probe **9/9**، Main sessions **6/6**.
- لا يوجد JDK أو `java` في بيئة التنفيذ؛ لم يُشغّل تجميع Android أو JUnit. كذلك لا تزال مراجعة App الأوسع واختبارات Release/R8 والجهاز مطلوبة؛ لا يُعلن اكتمال إعادة الهيكلة الكاملة.

## Continuation 110 — Feature-owned request capabilities and strict graph exit

- نُقل `CatalogueSourceRuntimeAccess191` إلى Sources لأنه يصف الموارد التي يملكها Sources؛ يستهلكه Catalogue عبر App composition دون اعتماد Gradle بين وحدتي الميزتين. ونُقل `PlaybackSourceRuntimeAccess191` إلى `:feature:playback` مع اعتماد Volley API اللازم لواجهة RequestQueue.
- قُيّدت حواف graph المسموحة إلى capability الاسمي الدقيق لكل من Catalogue وPlayer، وصُحح exit code لأداة R5 حتى يفشل runner عند ظهور edge ممنوع بدلاً من نجاح صامت.
- جُددت خريطة الهيكلة: App **203** ملف/ **145** host adapters؛ Sources **22** تنفيذًا و**6** اختبارات؛ Playback feature **2** تنفيذ. التحقق: integrated **140/140**، contracts **206**، import audit **1,983/535**، source graph **531/600/147/0 ambiguous**، Gradle **23/51/0 cycles/0 forbidden**.
- لم يحدث Android compile أو JUnit run لغياب Java/JDK. بقي التحقق النهائي على Gradle/Android وRelease/R8 والأجهزة، ولا يزال App يحتفظ بواجهات المضيف والتركيب اللازمة.

## Continuation 111 — Debug APK build attempt

- أُحضرت Java 17 runtime من PyPI إلى cache وتحقق `java -version`؛ لكنها ليست JDK كاملاً إذ لا يوجد `javac`. لم يُعثر على Android SDK أو `android.jar`.
- شُغّل `JAVA_HOME=<runtime> ./gradlew :app:assembleDebug`؛ فشل Wrapper عند تنزيل `gradle-8.5-bin.zip` من `services.gradle.org` بـ`SSLHandshakeException` قبل بدء Gradle أو أي compilation. لم يُنتج APK. تشغيل Actions الذي كان queued لم يكن نتيجة بناء لهذه التعديلات المحلية.
- لا تزال نتائج 140 guard ساكنة فقط؛ لا JUnit أو Debug/Release build مثبت.

## Continuation 129 — Home capability cleanup and current inventory refresh

- نقلت إلى `:feature:home` مزيدًا من سياسة Chrome/تدفق الشاشة: إدارة نتيجة اختيار الخلفية ورمزها، وسياسة immersive UI، استعادة الصفوف عند resume، back-key suppression، تحليل launch intent وتأخير منتقي الصفوف، ورمز نتيجة إذن التثبيت وفحص/استئناف APK المعلق ورسالة حالته.
- نُقل محول Android `Uri` لعناوين Stalker من App إلى `:feature:sources`؛ تبقى سياسات endpoint/normalization في Domain، وتستخدمه الآن مسارات reconnect وportal في App عبر دالة feature عامة.
- نقلت فحص إذن تثبيت APK المعلق ورسالة عدم توفر الإذن/الملف إلى Home update workflow. App screen صار يمرر حدث النتيجة عبر `HomeUpdateAccess191`؛ App composition يربط العملية مع `HomeUpdateBinding191`.
- جُددت تقارير الملكية والرموز والوحدات من الشجرة الفعلية: App **192** مصدر Kotlin/Java، و**137** مصدرًا تحت App features (**127** composition contracts و**10** host adapters)، inventory **697** ملف إنتاج/مورد بلا مالك مجهول، module graph **23/54/0 دورات/0 حواف ممنوعة**، ورسم رموز **547/621/141/0 التباس**.
- جولة كل **137** ملف `verify_*.py`: **136/137** نجحت؛ الفشل الوحيد شرط أن يكون Firebase config غير متتبع في Git index. لا أغيّر حالة `app/google-services.json` حسب التوجيه. حراس Home updates/navigation/Chrome، Login، Downloads، Settings، Update policy، Stalker URI adapter، المحولات، الجرد والرسم، و`git diff --check` نجحوا.
- هذه فحوص ساكنة؛ ما زال لا يوجد `java`, `javac`, أو `kotlinc` في بيئة التنفيذ، ولا Android/JVM test run.
- عناصر إعادة الهيكلة العامة غير المنجزة: فصل السياسات المختلطة في App host/binding إلى ملاكها دون نقل Activity/Resource/Manifest، مواصلة تقليل اقتران Main/player/Sources/Catalogue، نقل/تشغيل اختبارات Android-bound، ثم Gradle/JUnit/Robolectric/Lint/R8/Release/APK/signature/أجهزة. لا يُعلن اكتمال شامل.

## Continuation 130 — Main adapter policy delegation and source recovery

- أُعيد إنشاء `MainAdapterEvents191.kt` انطلاقًا من السلوك legacy في `HEAD:app/src/main/java/com/rabie/tv2/MainActivity.kt` بعد اكتشاف أن نسخة العمل السابقة كانت placeholder. بقيت واجهات Android والأحداث والتفضيلات والتشغيل في Host؛ وفُوّض قرار توسيع صف اللوحة إلى `CatalogueSideEpisodePolicy191` وقرار مسار نقر اللوحة إلى `PlaybackRoutePolicy191`.
- أُضيفت حواجز Python وGradle لتأكيد التفويض إلى Domain والاختبارات، مع الحفاظ على شروط المسلسل الدقيقة وترتيب النقر الفردي/المزدوج ومسارات STALKER movie/episode وSMART/CHANNEL. قراءات/إزالة resume تستخدم الآن حد Settings typed بدل الوصول المباشر إلى SharedPreferences.
- التحقق الساكن: جميع **150/150** حارس `verify_*.py` باستثناء حارس عقد العمارة المنفصل نجحت؛ تدقيق الملكية **718** ملف إنتاج/مورد بلا مالك مجهول؛ رسم المصدر **568 ملفًا / 646 رمزًا / 140 حافة / 0 التباس**؛ رسم Gradle **23 وحدة / 54 حافة / 0 دورة / 0 حافة إنتاج ممنوعة**؛ `py_compile` و`git diff --check` نجحا.
- حارس `verify_architecture_contracts191.py` ما زال يفشل فقط عند شرط إعداد Firebase المتعمد: يجب أن يكون الإعداد الحقيقي مستبعدًا من الأرشيف والمتابعة؛ لم تتغير Firebase. لم يُشغّل Gradle أو Android build أو اختبارات Kotlin.

## Continuation 131 — Catalogue row interaction policy consolidation

- نُقل تحديد قائمة الضغط المطوّل على الصف (إظهار/ترتيب إجراءات المفضلة، تثبيت المجموعة، الإخفاء، النقل، ومسح resume) وترتيبها وشروط ظهورها إلى `CatalogueItemActionPolicy191`؛ بقيت التسميات العربية وعرض الحوار وتنفيذ التأثيرات في Host. أضيفت اختبارات تحفظ ترتيب الخيارات وحدود ظهور التصنيف وresume عند `10,000ms`.
- فوّض Host قرار تصنيف نقرة ثانية وحدّ تنفيذ النقرة المفردة إلى `CatalogueClickGesturePolicy191` مع الحفاظ على شرط `350ms` الصارم/الشامل وsentinel الصفر. بقاء `Handler` وتأخير UI في Host مقصود. كما فُوّضت إضافة العنصر/المجموعة المخفية إلى عمليات `PersonalLibrary191` الموجودة بدل تكرار mutation في الواجهة.
- أضيفت حواجز Python وGradle لهذه الحدود. التحقق: **152/152** حارس Python (باستثناء عقد العمارة ذي شرط Firebase المستقل)؛ الجرد **720** ملف إنتاج/مورد؛ رسم المصدر **570 ملفًا / 648 رمزًا / 140 حافة / 0 التباس**؛ رسم Gradle **23 وحدة / 54 حافة / 0 دورة / 0 حافة محظورة**؛ `py_compile` و`git diff --check` ناجحان.
- لا يزال تشغيل Android/Gradle أو JUnit غير منفذ وفق القيد. لا يُعلن اكتمال إعادة الهيكلة العامة؛ ما بقي من نقل هو حسم ملكية كل سياسة host feature المتبقية مع إبقاء دورة الحياة والواجهات والتخزين والمنصة في Host عند كونها مسؤوليات فعلية.

## Continuation 132 — Catalogue group-selection policy

- استخرجت قرار النقر على المجموعة إلى `CatalogueGroupSelectionPolicy191`: أولوية بيانات Stalker المحملة، ثم جلب movie/series عندما يتوفر category ID، وإلا no-op، مع إبقاء render/cache lookup/requests في Host. أضيفت اختبارات وحارس Python وحاجز Gradle لهذا الحد.
- تحققت الفحوص المركزة لكل سياسات أحداث المحول، ثم **153/153** حارس Python باستثناء حارس عقد العمارة المعروف؛ تدقيق الملكية **721** ملف إنتاج/مورد؛ رسم المصدر **571 ملفًا / 649 رمزًا / 140 حافة / 0 التباس**؛ رسم Gradle **23/54/0 دورات/0 حواف ممنوعة**؛ `py_compile` و`git diff --check` نجاح.
- يظل حارس عقد العمارة يفشل عند بوابة Firebase المعروفة فقط، ولم تُغيّر Firebase. لا Gradle/Android/JUnit build أو run وفق التوجيه. ما تبقى هو مراجعة حدود الملكية الأخرى وعدم اعتبار هذا الإكمال الجزئي إنهاءً كاملاً للمشروع.

## Continuation 133 — Final remaining group-row decision extraction in this increment

- استخرجت قرار إجراء نقر مجموعة الكتالوج إلى `CatalogueGroupSelectionPolicy191`: cached Stalker movie/series تُعرض أولاً، ثم الجلب عند توافر category ID، وعدم الفعل عند غيابه، مع إبقاء جلب المعرّف وطلبات الشبكة والـrender في Host. أضيفت اختبارات الحالة والحارس الثابت وحاجز Gradle.
- نتائج الجولة النهائية: **153/153** حارس Python نجحت (مع استثناء حارس عقد العمارة بسبب بوابة Firebase المعروفة)، **721** ملف إنتاج/مورد مصنّف، رسم المصدر **571/649/140/0 التباس**، رسم Gradle **23/54/0 دورات/0 حواف إنتاج ممنوعة**؛ `py_compile`، فحص whitespace للملفات الجديدة، و`git diff --check` نجحت.
- تبقى صلاحيات Android، dialogs، focus، Handler والطلبات والتخزين في Host. لا Gradle/Android build أو تشغيل اختبارات وفق التعليمات؛ لا يُعلن تحقق Kotlin compilation ولا اكتمال الهيكلة الشاملة للمشروع.

## Continuation 134 — Shared group selection across click and mode restoration

- وحّدت قرار اختيار المجموعة الذي كان مكررًا بين نقر صف المجموعة وإعادة اختيار المجموعة المحفوظة عند تبديل الوضع. الـDomain policy الآن يمثل أيضًا `OPEN_STALKER_LIVE` ويميز السطح الذي يسمح بهذا الإجراء، مع الإبقاء على فرق legacy عند غياب category ID: نقر المستخدم no-op، واستعادة الوضع تعرض الجذر. Host يحتفظ بقراءة الكاش ومعرّف التصنيف والتحميل والعرض.
- جُدد حارس السياسة ليتحقق من كلا المستهلكين؛ فحوص السياسات المركزة و**153/153** حارس Python (عدا عقد العمارة ذو شرط Firebase المعروف) نجحت. المخزون **721** ملف إنتاج/مورد، رسم المصدر **571/649/140/0 التباس**، رسم Gradle **23/54/0 دورات/0 حواف ممنوعة**، و`py_compile` و`git diff --check` ناجحان.
- لا تشغيل Gradle/Android/JUnit؛ لا تُعد نتائج الحراس إثباتًا لترجمة Kotlin أو التشغيل. لم تُعدّل Firebase ولم يُمس `google_drive/`.

## Continuation 135 — Deleted-group membership ownership

- أصبح قرار انتماء المجموعة إلى قائمة المخفية يمر عبر `PersonalLibrary191.isGroupDeleted` بدل قراءة `deletedGroups.contains` مباشرة في Main navigation وCatalogue smart-cache؛ واستخدمه أيضًا `CatalogueBrowseProjection191` داخليًا. أضيف اختبار Domain وحارس Python وشرط Gradle، دون نقل تعديل الواجهة أو قوائم إدارة المحتوى من Host.

## Continuation 136 — Catalogue folder entry values

- نقلت سياسة تحديد وضع الوجهة للمفضلة/السجل وقيمة المجموعة/الأب إلى `CatalogueFolderNavigationPolicy191`. بقي استدعاء تغيير الوضع ثم push/render ثم فحص وجود الأب وجلب المحتوى بنفس ترتيب Host السابق؛ تمرير `contentType` كمصدر كسول يحافظ على استدعائه فقط عندما يكون الوضع `fav` أو `history`.
- التحقق بعد هذه الدفعة: **155/155** حارس Python نجحت (باستثناء عقد العمارة ذي بوابة Firebase المعروفة)، تدقيق **722** ملف إنتاج/مورد، رسم المصدر **572/650/140/0 التباس**، رسم Gradle **23/54/0 دورات/0 حواف إنتاج ممنوعة**، والفحوص المركزة و`py_compile` و`git diff --check` ناجحة.
- لا Gradle/Android build أو JUnit run. Firebase و`google_drive/` لم يتغيرا؛ لا يُدّعى نجاح Kotlin compilation أو اكتمال الهيكلة الشاملة.

## Continuation 137 — Shared reorder boundary

- أضفت `CatalogueReorderPolicy191` كمالك Domain لحساب الهدف المجاور والتحقق من حدود القائمة. يستخدمه الآن كل من تحريك DPAD للصفوف/المجموعات داخل `ScreenRemote191` وخيارات أعلى/أسفل في حوار الصف والمجموعة؛ أما `Collections.swap` وإشعارات RecyclerView والحفظ والتمرير فتبقى آثار Host/Presentation.
- أضيفت اختبارات الحواف وحارس Python وشرط Gradle. الجولة: **156/156** حارس Python نجحت (عدا عقد العمارة المنفصل المعروف)، **723** ملف إنتاج/مورد مصنف، رسم المصدر **573 ملفًا / 651 رمزًا / 140 حافة / 0 التباس**، رسم Gradle **23/54/0 دورات/0 حواف ممنوعة**، `py_compile` و`git diff --check` وwhitespace فحص الملفات الجديدة ناجحة.
- لم أشغّل Gradle أو Android/JUnit. يظل شرط Firebase المعروف دون تعديل، كما لم أضم `google_drive/`.

## Continuation 138 — Remaining item-route and folder-node decisions

- أُضيف تصنيف فتح صف الكتالوج إلى `CatalogueLookupPolicy191.isFolderNode` مع lazy child lookup يحافظ على short-circuit العلم `isF == "1"` قبل قراءة الأطفال؛ وفُوّض اختيار Stalker movie/episode مقابل المسار العادي إلى `PlaybackRoutePolicy191.catalogueItemRoute`. كما يحدد `CatalogueClickGesturePolicy191` الآن gate النوع الدقيق `live` الذي يقرر إن كانت نقرة الصف تستخدم single/double scheduling. ظلت آثار التشغيل في Host.
- جرى توسيع اختبارات وحواجز Catalogue lookup وPlayback routing، مع الحفاظ على مطابقة النوع الحساسة لحالة الأحرف. التحقق: **156/156** حارس Python، **723** ملف إنتاج/مورد، رسم المصدر **573/651/140/0 التباس**، رسم Gradle **23/54/0 دورات/0 حواف ممنوعة**، و`py_compile` و`git diff --check` ناجحان.
- لا Gradle/Android/JUnit run؛ شرط Firebase المعروف لا يزال الاستثناء الوحيد في حارس عقد العمارة. لا تغييرات Firebase أو `google_drive/`.

## Continuation 139 — Content restore map policy and build attempt

- نُقل اختيار خريطة Catalogue التي تستقبل عنصرًا مستعادًا إلى `CatalogueContentMapPolicy191`: `movie` و`series` فقط قيمتان خاصتان، وكل قيمة أخرى تعود إلى live كما في legacy. Host يحتفظ بملكية الخرائط والتعديل الفعلي. أضيف اختبار Domain وحارس Python وحاجز Gradle.
- رُفعت وثائق الهيكلة إلى الجرد الحالي: **724** ملف إنتاج/مورد بلا مالك مجهول؛ App **193** مصدرًا و**137** adapter feature (127 composition contracts و10 host adapters)، Domain **174** مصدر اختبار وفق الجرد؛ dependency graph **574/652/140/0 ambiguous**، Gradle graph **23/54/0 cycles/0 forbidden**.
- بناء التطبيق طُلب الآن وجُرّب عبر `./gradlew :app:assembleDebug`؛ توقف قبل تشغيل Gradle برسالة `JAVA_HOME is not set and no 'java' command could be found`. لا Java/JDK أو Android SDK في البيئة، ولذلك لا يمكن إنتاج APK هنا دون تهيئة toolchain. حارس العقود الثابتة لا يزال يتوقف فقط عند شرط Firebase المعروف، ولم يتغير Firebase أو `google_drive/`.
- جُددت الجولة بعد الإضافة: **157/157** حارس Python نجحت، تدقيق الملكية **724** ملفًا، رسم المصدر **574/652/140/0 ambiguous**، رسم الوحدات **23/54/0 cycles/0 forbidden**، و`py_compile` و`git diff --check` نجحا. لا تُعلن الترجمة أو اكتمال validation: اختبارات Kotlin لم تُشغّل، والبناء الفعلي يحتاج إلى JDK وAndroid SDK واعتماديات Gradle متاحة.
