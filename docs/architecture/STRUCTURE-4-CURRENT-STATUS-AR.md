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

اكتملت مراجعة المصدر لهذه الدفعة: نقل لقطة موضع التصفح أثناء تحديث Catalogue من حافظة Views العامة إلى مالك جلسة Catalogue؛ نقل lookup واختيار المجموعة المحفوظة وتصنيف استجابات refresh وتوجيه direct/assigned-panel وتحديد lanes إلى سياسات Domain مع اختبارات؛ نقل قرارات Nova (مسار الخطأ، retries، cooldown/refill، مراحل stall، وعتبات watchdog) إلى سياسات Domain؛ ونقل قرار استعادة URL الهدف عند failover إلى Domain. أزيلت نسخ HTTP/HLS غير المستعملة من Android Service، بينما بقيت lifecycle وواجهات Android/Media3/Volley في App كـHost adapters. جرد الـ137 adapter بلا عناصر غير محسومة، وراجعت يدويًا الملفات المختلطة المذكورة أدناه؛ لا يوجد نقل شكلي إضافي مبرر دون compiler/runtime proof.

**تنظيم المصدر اكتمل ودُفع** على الفرع الحالي (`fab10da` ثم إصلاح ترجمة `debfffb`). نجح CI بعد إصلاح Kotlin على `debfffb` في run `53012321184`، وأُعيد التحقق بنجاح على تحديث الوثائق في run `53014264991`: Debug build، اختبارات الوحدات لكل الوحدات المستهدفة، Release/R8، وLint. يستخدم CI إعداد Firebase ومفتاح توقيع مؤقتين؛ لذلك artifact Release ليس إصدارًا قابلًا لتحديث نسخة إنتاج بمفتاح المستخدم. لا تُعد تسمية الأصناف المرقمة أو namespaces المخزنة ولا تغيّر مخطط Firebase كتنظيف شكلي.

### نتائج مراجعة ملفات Host المختلطة

- `NovaRecoveryAdapter191.kt`: Android/Media3 adapter ما زال كبيرًا، لكنه الآن يفوض قرارات retry/refill/stall/watchdog إلى Domain؛ session/transport callbacks تظل Host-owned وتحتفظ بملكية generation والاختيارات المتأخرة.
- `MainNavigation.kt`: بقي ربط التنقل وعرض الشاشات في App؛ نُقلت lookups واختيار المجموعة المحفوظة إلى Domain، وسياسات folder playback/browse projection قائمة في Domain. لم يُنقل UI/intent wiring.
- `MainStalkerSession.kt`: يحتفظ بربط Volley وUI callbacks؛ bootstrap/content/reconnect orchestration وsession policies مفوضة إلى Domain، وAndroid URI/data adapters ملك `:feature:sources`.
- `MainFailoverExecution191.kt`: يحتفظ بربط callbacks بين Activity وSources وPlayback؛ target selection/activation/readiness/playback leases وسياسة استعادة URL موزعة على Domain/feature owner.
- `MainRefresh.kt`: يحتفظ بربط View/SharedPreferences/RequestQueue؛ viewport snapshot مملوك لـCatalogue، وتصنيف response وخطة refresh في Domain.
- `DlnaCastService.kt`: Android Service/Manifest bridge لإدارة notification/locks/lifecycle؛ أزيلت handlers HTTP/HLS المكررة و`stopCast` غير المستخدم، وتدفق البث واختباراته في `:feature:dlna`.

هذه الحدود مقصودة: النقل الإضافي يتطلب دليل compiler/runtime ولا يُجرى على callbacks أو state ملك Host لمجرد تقليل حجم الملف.

## التحقق والحالة — 2026-12-20

- الرسم المصدري الحالي: **23 وحدة، 54 اعتمادًا مباشرًا، 0 دورات، 0 حواف إنتاج ممنوعة**.
- الجرد الحالي: **708 ملف إنتاج/مورد** مصنف بلا مالك مجهول؛ تحليل الرموز: **558 ملفًا، 633 رمزًا، 140 حافة، 0 التباس**. وحدة `:feature:catalogue` تسجل 6 ملفات تنفيذ و6 اختبارات، وDomain لديه 157 اختبارًا وفق الجرد.
- حراس Python: **140**؛ نجحت **139/140** عند استثناء بوابة Firebase المعروفة. هذا فحص مصدر فقط؛ لا يثبت Kotlin compilation أو سلوك Android.
- من عمليات CI الناجحة run `53012321184` على `debfffb` وrun `53014264991` على تحديث الوثائق؛ نجحت فيهما خطوات Debug وUnit tests وRelease/R8 وLint. لم يوجد Java محليًا (`JAVA_HOME` غير مضبوط)، لذا جرى التحقق النهائي عبر CI بعد دفع التغييرات، لا ببناء محلي.
- التحقق الساكن المنفذ على الدفعة الحالية: حدود failover، سياسة Sources، Home، جلسة Catalogue، lookup وrefresh actions، Nova recovery وعتبات watchdog، وملكية DLNA service/stream؛ `git diff --check` ناجح.
- فحص العقود الشامل ما زال يفشل فقط عند شرط Firebase الذي يتطلب وضع الملف ضمن استثناءات الأرشيف، وهذا لم يُغيّر. لا تغيّر `app/google-services.json` دون توجيه.
- artifacts التي ينتجها CI run `53012321184` مخصصة للتحقق: Debug standalone وRelease موقّع بمفتاح مؤقت مع إعداد Firebase غير إنتاجي؛ لا تمثل إصدارًا إنتاجيًا ولا تحقق جهاز.

## مراجع حالية وتاريخية

- الرسم: `docs/generated/GRADLE-MODULE-DEPENDENCIES.md`.
- الحدود: `docs/architecture/BOUNDARIES.md`.
- قبول الإصدار والجهاز: `docs/guides/DEVICE-ACCEPTANCE-191.md`.
- وثائق `docs/r6/` و`STRUCTURE-REVIEW-R6-AR.md` ونسخ r3/r4.1 تسجل خط أساس أو تاريخ مراحل سابقة؛ لا تستخدم أعدادها لوصف وحدات Gradle الحالية.
