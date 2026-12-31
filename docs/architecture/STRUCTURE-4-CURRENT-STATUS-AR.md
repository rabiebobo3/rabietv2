# حالة الهيكلة الحالية — RabieTV2 / 191

هذه الوثيقة تصف بنية المصدر الحالية كما هي مسجلة في `settings.gradle` وملفات `build.gradle`. وهي أحدث من خطوط الأساس التاريخية في `docs/r6/` ومراجعات r3/r4.1. عند اختلاف وثيقة قديمة مع إعداد Gradle أو المصدر الحالي، تُقدّم ملفات المصدر وأدوات التحقق ثم تُحدّث الوثيقة القديمة.

## الهوية والثوابت

- `namespace` و`applicationId` الأساسي: `com.rabie.tv2`.
- `versionCode`: `191`؛ `versionName`: `10.9-mac148-complete-191`.
- `minSdk 23` و`targetSdk 34`.
- خيار CI المنفصل `-PciStandalone=true` يضيف `.ci` إلى معرّف حزمة Debug ويغيّر اسمها المرئي إلى `RabieTV2 Test`. لا يغيّر هذا الخيار هوية إصدار الإنتاج.
- لم تُغيّر مفاتيح التخزين أو شهادة الإنتاج أو مخططات بيانات التطبيق ضمن وصف الهيكلة. لا توجد مفاتيح توقيع في حزمة المصدر.

## وحدات Gradle المسجلة

يسجل `settings.gradle` **23 وحدة Gradle**. الرسم المصدري الحالي (`docs/generated/GRADLE-MODULE-DEPENDENCIES.md`) يحصي 54 تصريح اعتماد مشروع مباشر، بلا دورات وبلا حواف إنتاج ممنوعة؛ هذا تحليل لتصريحات `project(...)` وليس بديلاً عن حل Gradle الفعلي أو compilation.

| المجموعة | الوحدات | الدور العام |
|---|---|---|
| التطبيق المضيف | `:app` | نقطة دخول Android، Composition Root، ربط الشاشات والمحولات، تجميع وحدات المنتج. |
| النواة | `:core`, `:core:lifecycle`, `:core:network`, `:core:screen-state` | عقود ومرافق مشتركة؛ تشمل وحدة شاشة مستقلة عن Android، وعقود الشبكة، ودعم lifecycle. |
| الأعمال | `:domain` | سياسات ونماذج ومنسقو جلسات مستقلة عن واجهة المستخدم؛ Kotlin/JVM. |
| البيانات | `:data` | محولات HTTP وفك الاستجابات والتخزين والمستودعات، مع اعتماد إنتاجي على Domain وCore Network. |
| التشغيل | `:playback` | ملكية مشتركة لجلسة التشغيل ومتكاملات Media3 التي تستعملها الميزات. |
| الميزات | `:feature:live`, `:feature:movies`, `:feature:series`, `:feature:home`, `:feature:login`, `:feature:guide`, `:feature:catalogue`, `:feature:sources`, `:feature:cast`, `:feature:playback`, `:feature:history`, `:feature:downloads`, `:feature:favorites`, `:feature:search`, `:feature:dlna` | عقود/سياسات أو تكاملات Android مملوكة لمجالات الميزات؛ نوع Gradle وواجهات كل وحدة يحدده `build.gradle` الخاص بها. |

## اتجاه الاعتماد وحدوده

- `:domain` لا يعتمد على Android أو App أو Data أو واجهة مستخدم.
- `:data` يعتمد على `:domain` و`:core:network` في مسار الإنتاج؛ لا يعتمد على `:app`.
- `:app` يركب الـfeatures وData وDomain وCore وPlayback بدل جعل Domain/Data يعتمدان عليه.
- وحدات الميزات تعلن تبعياتها مباشرة في ملفاتها؛ لا يُفترض استقلالها لمجرد وجود مجلد. الوصول إلى ميزات شقيقة أو إلى تفاصيل Activity يجب أن يبقى عبر العقود/المنافذ وComposition Root المملوكة بوضوح.
- آخر فحص للرسم المصدري سجل 23 وحدة و54 تصريح اعتماد مشروع مباشر، بلا دورات وبلا حواف إنتاجية ممنوعة وفق قواعد الأداة. هذه نتيجة تحليل التصريحات المصدرية، وليست نتيجة Android build.
- ملفات التحقق: `docs/generated/GRADLE-MODULE-DEPENDENCIES.md` و`.csv`؛ تُولّد بواسطة `python3 tools/architecture_module_graph191.py`.

## ملكية المصدر داخل التطبيق

يضم `app/` مضيف Android وواجهات/محولات مرتبطة بالمنصة وجذر تركيب التطبيق. توجد داخله مسارات `application/composition/`, `di/composition/`, `features/`, `presentation/` و`core/`؛ وهي تقسيمات ملكية مصدرية إضافية فوق حدود Gradle، وليست كل مجلداتها وحدات Gradle مستقلة.

- `application/` و`di/composition/`: بدء التطبيق وتركيب adapters ورسم اعتماد الشاشات.
- `features/main/`: دخول الشاشة الرئيسية ودورة الحياة والتنقل وربط واجهة Main.
- `features/sources/`: ربط M3U وXtream وStalker والخوادم والجلسات.
- `features/catalogue/`: حالة الفهرس وعرضه وترتيبه والبحث.
- `features/playback/` و`:playback`: عقود/محولات الميزة مع ملاك جلسة التشغيل المشتركة.
- `features/cast/` و`features/dlna/`: تكاملات الإرسال والبروتوكولات وخدماتها.
- `features/home/`, `login/`, `updates/`, `guide/`, `offline/`, `library/`: واجهات أو تكاملات النطاقات المتخصصة. تحقق من module graph وملكية الملفات بدل استنتاج حد Gradle من اسم الحزمة وحده.

## الملكية والسلوك الواجب الحفاظ عليه

- لا تنشئ لاعب Media3 ثانٍ لانتقال Mini/Full Player؛ ملاك اللاعب والأسطح والجلسات يبقون المرجع.
- تغييرات المصدر والطلبات المتأخرة تخضع لهويات generation/lease والإلغاء واختبارات الرجوع الموجودة.
- حافظ على معرّف التطبيق وManifest وFirebase الصحيح `com.rabie.tv2`، ومفاتيح SharedPreferences وقاعدة البيانات وتسلسل البيانات. لا تستخدم حزمة `com.rabie.tv2.compare23`.
- لا تنقل صنفًا أو تعِد تسمية حزمة إنتاجية دون تحديث الجرد والعقود والـManifest وR8/reflection والاختبارات ذات الصلة.
- `optional-patches/` رقع اختيارية غير مطبقة؛ لا تدمجها ضمنيًا.

## ما أُنجز وما تبقى من التنظيم الشامل

جُدد `docs/generated/STRUCTURE-4-OWNERSHIP-INVENTORY.md` من المصدر في 2026-12-20: يسجل **193** ملف Kotlin/Java تحت App، منها **137** ملفًا ضمن `app/features/`؛ وتدقيق المحولات يصنفها **127** عقد/تركيب App و**10** مضيفات Android، بلا عناصر غير محسومة. منها 41 ملف Main و30 مضيفًا للشاشة/المشغل. لا توجد ملفات إنتاج باقية في جذر `feature/src/main` القديم. هذه الأعداد لا تعني أن كل منطق الميزات خرج من App؛ المتبقي هو فصل السياسات المختلطة عن Host bindings مع الحفاظ على التركيب في App، لا نقل محولات Android نقلاً شكليًا.

اكتملت مراجعة المصدر لهذه الدفعة: نقل لقطة موضع التصفح أثناء تحديث Catalogue من حافظة Views العامة إلى مالك جلسة Catalogue؛ نقل lookup واختيار المجموعة المحفوظة وتصنيف استجابات refresh وتحليل IDs المعيّنة وتوجيه direct/assigned-panel وتحديد lanes، وتوسيع الحلقات المباشرة/المتداخلة واختيار/ترتيب محتوى اللوحة الجانبية بالكامل، ومطابقة أسماء المجموعات وتصنيف القنوات الحساسة في Kids mode، إلى سياسات Domain مع اختبارات؛ نقل قرارات Nova (مسار الخطأ، retries، cooldown/refill، مراحل stall، وعتبات watchdog، وترتيب مصادر fallback) واختيار بديل HLS/TS للبث الحي إلى سياسات Domain؛ ونقل قرار استعادة URL الهدف عند failover إلى Domain، ونقل تنظيف query وتطبيع MAC لإعادة اتصال Stalker إلى `StalkerReconnectEndpoint` الموجود في Domain، ومطابقة URL/هوية failover inline وتحديد تكرارها ودمجها في قائمة failover، وتحليل/تسلسل قائمة IDs الحساب وتطبيع بيانات الخادم البعيد مع قواعد defaults/portal/type القديمة، وترتيب الخوادم المحلولة واختيار الخادم النشط عند عدم توافقه مع القائمة، وتفضيل حقل رابط الإنقاذ وطلب حقول اللوحة بترتيبها legacy، إلى سياسات Domain (`InlinePanelServerPolicy191` و`AssignedFailoverServerPolicy191` و`AssignedFailoverSelectionPolicy191` و`StalkerEpisodePlaybackRoutePolicy191`)؛ مع ربطها من Host عبر محولات Android واختبارات مطابقة للـlegacy؛ لا يوجد policy موازٍ داخل `StalkerPortalEndpoint`. أزيلت نسخ HTTP/HLS غير المستعملة من Android Service، وحُذف wildcard import غير المستخدم من `MainXtreamScope191` بعد أن كشفه حارس العقود، بينما بقيت lifecycle وواجهات Android/Media3/Volley في App كـHost adapters. جرد الـ137 adapter بلا عناصر غير محسومة، وراجعت يدويًا الملفات المختلطة المذكورة أدناه؛ لا يوجد نقل شكلي إضافي مبرر دون compiler/runtime proof.

نجح التحقق السابق للدفعة الأوسع في CI على snapshots تاريخية (`53012321184`, `53014264991`, `53015628710`) بما فيها Debug وUnit tests وRelease/R8 وLint؛ لا تغطي هذه النتائج تغييرات المصدر الحالية. لم يُشغّل Gradle أو Android build في جولات التنظيم الحالية التزامًا بقيد المستخدم، لذلك لا ندّعي تحقق Kotlin compilation أو سلوك Android لهذه الدفعة. لا تُعد تسمية الأصناف المرقمة أو namespaces المخزنة ولا تغيّر مخطط Firebase كتنظيف شكلي.

### نتائج مراجعة ملفات Host المختلطة

- `NovaRecoveryAdapter191.kt`: Android/Media3 adapter ما زال كبيرًا، لكنه الآن يفوض قرارات retry/refill/stall/watchdog إلى Domain؛ session/transport callbacks تظل Host-owned وتحتفظ بملكية generation والاختيارات المتأخرة.
- `MainNavigation.kt`: بقي ربط التنقل وعرض الشاشات في App؛ نُقلت lookups واختيار المجموعة المحفوظة إلى Domain، وسياسات folder playback/browse projection قائمة في Domain. لم يُنقل UI/intent wiring.
- `MainStalkerSession.kt`: يحتفظ بربط Volley وUI callbacks؛ bootstrap/content/reconnect orchestration وsession policies وتطبيع رابط إعادة الاتصال مفوضة إلى Domain، وAndroid URI/data adapters ملك `:feature:sources`.
- `MainUiSidePanel191.kt`: يحتفظ بتهيئة views وfocus/animation وspinner binding؛ توسيع الحلقات وتجميع/ترشيح/ترتيب عناصر القائمة ومجموعات المزود مفوض إلى سياسات Catalogue في Domain، مع حفظ مرشح Kids-mode العربي legacy الخاص بهذا السطح.
- `MainFailoverExecution191.kt`: يحتفظ بربط callbacks بين Activity وSources وPlayback؛ target selection/activation/readiness/playback leases وسياسة استعادة URL موزعة على Domain/feature owner.
- `MainRefresh.kt`: يحتفظ بربط View/SharedPreferences/RequestQueue؛ viewport snapshot مملوك لـCatalogue، وتصنيف response وخطة refresh في Domain.
- `DlnaCastService.kt`: Android Service/Manifest bridge لإدارة notification/locks/lifecycle وHTTP STOP I/O؛ أزيلت handlers HTTP/HLS المكررة و`stopCast` غير المستخدم، وتكوين SOAP bodies و`SOAPAction` والاستطلاع وتحليل الحالة وتصنيف MIME مفوض إلى Domain مع إبقاء الاتصالات والإيقاع الدوري في Host؛ حافظ parser على إزاحة legacy `+22` حرفيًا، ويُترك تصحيحها السلوكي لمراجعة منفصلة، وتدفق البث واختباراته في `:feature:dlna`.

هذه الحدود مقصودة: النقل الإضافي يتطلب دليل compiler/runtime ولا يُجرى على callbacks أو state ملك Host لمجرد تقليل حجم الملف.

## التحقق والحالة — 2026-12-20

- الرسم المصدري الحالي: **23 وحدة، 54 اعتمادًا مباشرًا، 0 دورات، 0 حواف إنتاج ممنوعة**.
- الجرد الحالي: **724 ملف إنتاج/مورد** مصنفة بلا مالك مجهول؛ تحليل الرموز: **574 ملفًا، 652 رمزًا، 140 حافة، 0 التباس**. جرد App: 193 مصدرًا و137 adapter feature (127 عقد تركيب و10 مضيفات Android، بلا عناصر غير مصنفة). Domain لديه 174 اختبارًا وفق الجرد. محاولة `./gradlew :app:assembleDebug` فشلت قبل بدء Gradle لغياب `JAVA_HOME` وأمر `java`؛ لا APK أو compilation.
- فحوص المصدر Python: **151**؛ نجحت **150/151** مع استثناء بوابة Firebase المعروفة. هذا فحص مصدر فقط؛ لا يثبت Kotlin compilation أو سلوك Android.
- نجاح CI التاريخي (`53012321184`, `53014264991`, `53015628710`) يخص snapshot سابقًا فقط. تغييرات Stalker URL normalization الحالية لم تُبنَ ولم تُختبر بـGradle امتثالًا لطلب «بدون بناء».
- التحقق الساكن المنفذ على الدفعة الحالية: حدود failover، سياسة Sources، Home، جلسة Catalogue، lookup وrefresh actions وKids-mode safety، stream-format fallback، Nova recovery وعتبات watchdog، وملكية DLNA SOAP service/stream؛ `git diff --check` ناجح.
- فحص العقود الشامل ما زال يفشل فقط عند شرط Firebase الذي يتطلب وضع الملف ضمن استثناءات الأرشيف، وهذا لم يُغيّر. لا تغيّر `app/google-services.json` دون توجيه.
- artifacts التي ينتجها CI run `53012321184` مخصصة للتحقق: Debug standalone وRelease موقّع بمفتاح مؤقت مع إعداد Firebase غير إنتاجي؛ لا تمثل إصدارًا إنتاجيًا ولا تحقق جهاز.

## مراجع حالية وتاريخية

- الرسم: `docs/generated/GRADLE-MODULE-DEPENDENCIES.md`.
- الحدود: `docs/architecture/BOUNDARIES.md`.
- قبول الإصدار والجهاز: `docs/guides/DEVICE-ACCEPTANCE-191.md`.
- وثائق `docs/r6/` و`STRUCTURE-REVIEW-R6-AR.md` ونسخ r3/r4.1 تسجل خط أساس أو تاريخ مراحل سابقة؛ لا تستخدم أعدادها لوصف وحدات Gradle الحالية.

## تحديث تحقق أحدث ومراجعة الاكتمال

هذه الإضافة أحدث من ملاحظات «لا يوجد بناء» أعلاه، التي تصف حالة ما قبل تشغيل CI. على commit `0113dbb` نجح Android CI run `53056229116` في إنشاء أرشيف مصدر منقوص Firebase، وبناء Debug وRelease/R8، واختبارات الوحدة التي يحددها الـworkflow، وAndroid Lint. لا تمثل النتيجة اختبار جهاز أو تحققًا من شهادة الإنتاج الأصلية؛ توقيع Release في CI مؤقت، وDebug يستخدم حزمة اختبار `.ci`.

لا تُعلن الهيكلة الشاملة مكتملة: مصادر الميزات التي فُحصت لا تستخدم `ViewModel` أو `StateFlow`، ولا توجد وحدة `:feature:settings`، كما أن جرد Repository/Domain/Data وربط Main Composition بحاجة إلى مراجعة ونقل مسؤوليات فعلي إضافي. شهادة توقيع الإنتاج غير موجودة في الشجرة، وحارس `verify_architecture_contracts191.py` يستمر في الفشل عند شرط استثناء Firebase الحقيقي؛ لم يُغيّر Firebase. التفاصيل ومسارات الملفات في [مراجعة الاكتمال](../../ARCHITECTURE-COMPLETION-STATUS-191.md).
