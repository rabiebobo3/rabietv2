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

جُدد `docs/generated/STRUCTURE-4-OWNERSHIP-INVENTORY.md` من المصدر في 2026-12-20: يسجل **192** ملف Kotlin/Java تحت App، منها **137** ملفًا ضمن `app/features/`؛ وتدقيق المحولات يصنفها **127** عقد/تركيب App و**10** مضيفات Android، بلا عناصر غير محسومة. منها 41 ملف Main و30 مضيفًا للشاشة/المشغل. لا توجد ملفات إنتاج باقية في جذر `feature/src/main` القديم. هذه الأعداد لا تعني أن كل منطق الميزات خرج من App؛ المتبقي هو فصل السياسات المختلطة عن Host bindings مع الحفاظ على التركيب في App، لا نقل محولات Android نقلاً شكليًا.

ما تبقى من التنظيم ينقسم إلى عمل مصدر يمكن تنفيذه تدريجيًا، وبوابة Android لا يمكن إثباتها بالحراس الساكنة:

1. إكمال مراجعة حدود App/feature على مستوى كل ملف، والتحقق أن كل منطق قابل للنقل له مالك واحد داخل Domain/Feature، بينما Activity/Service/Manifest/Resources تبقى Host adapters. مصفوفة المراجعة الحالية كاملة بلا unresolved، لكنها تعتمد على إشارات مصدرية؛ المطلوب مراجعة الأجزاء المختلطة يدويًا.
2. مواصلة خفض التشابك داخل `Main` و`player` و`Sources` و`Catalogue`، خصوصًا الحدود بين الجلسة/المضيف وواجهات التمديد والـbinding؛ لا تكرر state أو Player أو تغيّر ترتيب مصادر المحتوى.
3. استكمال نقل الاختبارات Android-bound إلى مالكيها أو إبقائها في App عندما تتطلب Activity/Manifest، ثم تشغيلها فعليًا بدل الاكتفاء بوجود ملفاتها أو نجاح حراس النص.
4. تحديث هذه الوثيقة والجردات بعد كل دفعة. لا تُعد تسمية الأصناف المرقمة أو namespaces المخزنة ولا تغيّر مخطط Firebase كتنظيف شكلي.
5. البوابة غير المنجزة: compile/test Gradle، Robolectric، Lint، R8/Release، APK/signature، ثم قبول الهاتف وAndroid TV وCast/DLNA. نجاح التحليل الساكن لا يثبت هذه البنود.

### ملفات Host مختلطة تتطلب مراجعة حدود قبل أي نقل آخر

- `NovaRecoveryAdapter191.kt` (320 سطرًا): Android/Media3/Volley effects مع سياسات Recovery؛ لا يُنقل كاملًا، بل تستخرج قرارات السياسة إلى owners الحالية وراء ports واختبارات.
- `MainNavigation.kt` (260): التنقل وعمليات الشاشة/Activity؛ يجب أن يبقى الربط في App مع تثبيت intent semantics.
- `MainStalkerSession.kt` (233): adapters/Callbacks وجلسة screen مركبة؛ نُقل Android URI adapter منها إلى Sources، وباقي الملف يحتاج تقطيع حسب transport/session/UI.
- `MainFailoverExecution191.kt` (240): execution منسق مع Playback lease وواجهة App؛ يحافظ على ownership/generation ولا يعاد إنشاء orchestration بالتوازي.
- `MainRefresh.kt` (222): ربط تحديث Catalogue بالـActivity والموارد والجلسة؛ فصل policy دون نقل binding.
- `DlnaCastService.kt` (159): Android Service وManifest bridge؛ يبقى service entrypoint في App، ويمكن فصل policy فقط عند وجود عقد اختبار مناسب.

هذه قائمة أولويات وليست توجيهًا لنقل الملفات كاملة. عدم وجود compiler حاليًا يرفع مخاطر تعديل imports/extension dispatch وAGP wiring، لذا تُراجع كل نقطة منفردة ولا توصف بأنها مكتملة بمجرد نجاح regex guard.

## التحقق والحالة — 2026-12-20

- الرسم المصدري الحالي: **23 وحدة، 54 اعتمادًا مباشرًا، 0 دورات، 0 حواف إنتاج ممنوعة**.
- الجرد: **697 ملف إنتاج/مورد** مصنفًا بلا مالك مجهول؛ تحليل الرموز: **547 ملفًا، 621 رمزًا، 141 حافة، 0 التباس**.
- ملفات حراس Python: **137**؛ في جولة شاملة نجح **136/137**. المحول الوحيد غير الناجح هو شرط التحقق من كون `app/google-services.json` غير متتبع؛ الملف غائب من working tree لكن Git index ما زال يتتبعه، ولم أغيّر حالته اتباعًا للتوجيه. محولات App ضمن `features/`: **137** (**127** عقد/تركيب App و**10** مضيفات Android، **0** غير محسوم).
- فحوص الدفعات الأخيرة شملت Home وLogin وDownloads وSettings وUpdates وملكية محولات App؛ `git diff --check` ناجح. هذه حواجز مصدرية وليست compile أو runtime proof.
- لم يتوفر Java/JDK/`kotlinc` صالح للبناء في هذه الجلسة؛ لم تُشغّل Android/Gradle compile ولا JUnit/Robolectric/Lint/R8/APK أو اختبار جهاز.
- فحص العقود الشامل متوقف عند شرط Firebase الذي يتطلب ملفًا حقيقيًا مهملاً/مستثنى من الأرشيف. لا تغيّر `app/google-services.json` دون توجيه؛ لم يُدّع نجاح الفحص الشامل.

## مراجع حالية وتاريخية

- الرسم: `docs/generated/GRADLE-MODULE-DEPENDENCIES.md`.
- الحدود: `docs/architecture/BOUNDARIES.md`.
- قبول الإصدار والجهاز: `docs/guides/DEVICE-ACCEPTANCE-191.md`.
- وثائق `docs/r6/` و`STRUCTURE-REVIEW-R6-AR.md` ونسخ r3/r4.1 تسجل خط أساس أو تاريخ مراحل سابقة؛ لا تستخدم أعدادها لوصف وحدات Gradle الحالية.
