# حالة الهيكلة الحالية — RabieTV2 / 191

هذه الوثيقة تصف بنية المصدر الحالية كما هي مسجلة في `settings.gradle` وملفات `build.gradle`. وهي أحدث من خطوط الأساس التاريخية في `docs/r6/` ومراجعات r3/r4.1. عند اختلاف وثيقة قديمة مع إعداد Gradle أو المصدر الحالي، تُقدّم ملفات المصدر وأدوات التحقق ثم تُحدّث الوثيقة القديمة.

## الهوية والثوابت

- `namespace` و`applicationId` الأساسي: `com.rabie.tv2`.
- `versionCode`: `191`؛ `versionName`: `10.9-mac148-complete-191`.
- `minSdk 23` و`targetSdk 34`.
- خيار CI المنفصل `-PciStandalone=true` يضيف `.ci` إلى معرّف حزمة Debug ويغيّر اسمها المرئي إلى `RabieTV2 Test`. لا يغيّر هذا الخيار هوية إصدار الإنتاج.
- لم تُغيّر مفاتيح التخزين أو شهادة الإنتاج أو مخططات بيانات التطبيق ضمن وصف الهيكلة. لا توجد مفاتيح توقيع في حزمة المصدر.

## وحدات Gradle المسجلة

يسجل `settings.gradle` **24 وحدة Gradle**. التحقق المصدري للرسم يقرأ تصريحات `project(...)` المباشرة، ولا يدّعي أنه بديل عن حل Gradle الفعلي أو compilation.

| المجموعة | الوحدات | الدور العام |
|---|---|---|
| التطبيق المضيف | `:app` | نقطة دخول Android، Composition Root، ربط الشاشات والمحولات، تجميع وحدات المنتج. |
| النواة | `:core`, `:core:lifecycle`, `:core:network`, `:core:screen-state` | عقود ومرافق مشتركة؛ تشمل وحدة شاشة مستقلة عن Android، وعقود الشبكة، ودعم lifecycle. |
| الأعمال | `:domain` | سياسات ونماذج ومنسقو جلسات مستقلة عن واجهة المستخدم؛ Kotlin/JVM. |
| البيانات | `:data` | محولات HTTP وفك الاستجابات والتخزين والمستودعات، مع اعتماد إنتاجي على Domain وCore Network. |
| التشغيل | `:playback` | ملكية مشتركة لجلسة التشغيل ومتكاملات Media3 التي تستعملها الميزات. |
| الميزات | `:feature:live`, `:feature:movies`, `:feature:series`, `:feature:home`, `:feature:login`, `:feature:updates`, `:feature:guide`, `:feature:catalogue`, `:feature:sources`, `:feature:cast`, `:feature:playback`, `:feature:history`, `:feature:downloads`, `:feature:favorites`, `:feature:search`, `:feature:dlna` | عقود/سياسات أو تكاملات Android مملوكة لمجالات الميزات؛ نوع Gradle وواجهات كل وحدة يحدده `build.gradle` الخاص بها. |

## اتجاه الاعتماد وحدوده

- `:domain` لا يعتمد على Android أو App أو Data أو واجهة مستخدم.
- `:data` يعتمد على `:domain` و`:core:network` في مسار الإنتاج؛ لا يعتمد على `:app`.
- `:app` يركب الـfeatures وData وDomain وCore وPlayback بدل جعل Domain/Data يعتمدان عليه.
- وحدات الميزات تعلن تبعياتها مباشرة في ملفاتها؛ لا يُفترض استقلالها لمجرد وجود مجلد. الوصول إلى ميزات شقيقة أو إلى تفاصيل Activity يجب أن يبقى عبر العقود/المنافذ وComposition Root المملوكة بوضوح.
- آخر فحص للرسم المصدري سجل 24 وحدة و50 تصريح اعتماد مشروع مباشر، بلا دورات وبلا حواف إنتاجية ممنوعة وفق قواعد الأداة. هذه نتيجة تحليل التصريحات المصدرية، وليست نتيجة Android build.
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

## خلاصة إعادة التنظيم والملكية الحالية

جرد `docs/generated/STRUCTURE-4-OWNERSHIP-INVENTORY.md` الحالي يسجل 210 ملفًا في شجرة App، منها 156 ملفًا تحت حزم الميزات، و42 ملفًا لربط Main و32 adapter للشاشة/المشغل. يغلق `docs/generated/STRUCTURE-4-APP-ADAPTER-TRIAGE.csv` قرار المالك لكل ملف من هذه الملفات الـ156: 133 عقد تركيب/Binding تبقى في App لأنها تشكل حدود المضيف وتركيب الشاشات، و23 محولًا تبقى في App لارتباطها بدورة حياة Android أو Activity/Service أو الموارد أو Firebase أو ربط التطبيق؛ النتيجة **0 ملفات بلا قرار مالك**. لا تعني هذه القرارات نقل كل واجهة Android إلى feature module؛ App يظل مالك التركيب ومحولات المنصة عمدًا.

نُقلت الملكيات المستقلة إلى وحداتها: DLNA HTTP relay ومالك جلسة الخدمة؛ عقود/منافذ Sources وXtream/Stalker؛ Gateway الحساب وLogin providers/notification/offline port؛ Cast provider وخدمة البروكسي وCastRelay وTS window؛ ومدير المواقيت/الموقع إلى Guide مع تبعيات Core/Domain. بقي `PlaybackCatalogueAccess191` في App لأن نقله إلى `:feature:playback` ينشئ حافة إنتاجية بين ميزتين شقيقتين يمنعها حد الرسم الحالي. لم تتغير هويات الحزم المسجلة أو عقود Manifest اللازمة للخدمات، ولا توجد ملفات إنتاج باقية في جذر `feature/src/main` القديم.

نُقلت الاختبارات إلى المالك الأقرب: 13 ملف Kotlin لاختبارات/مساعدات Xtream وStalker وSmart Cache من App إلى Data، واختبار Cast relay إلى `:feature:cast` مع مورد fixture، واختبار DLNA إلى `:feature:dlna`، واختبار Media3 إلى Playback، واختبار Xtream loader إلى Domain، واختبار حالة العرض إلى `:core:screen-state`. أُضيف `verify_test_owner_layout191.py` وحارس ownership للمصفوفة كي لا تعود هذه الملفات إلى App أو تعتمد اختبارات Data/Domain على طبقات أعلى.

هذه جولة الهيكلة التنظيمية مكتملة على مستوى تعيين المالك ومراجعة حدود المصدر وفق القرارات الموثقة. لم تُجرَ Gradle/Android compilation أو JUnit/Robolectric أو Lint/R8 أو قبول أجهزة؛ تُترك هذه الفحوص لبوابة التحقق النهائية المنفصلة ولا يُستنتج نجاحها من الحراس الساكنة.
## التحقق والحالة

- التحقق الساكن من عقود الهيكلة: **204 فحوص**.
- مجموعة التحقق المصدري المتكاملة: **145 أداة/حارس Python** عند تشغيلها على شجرة المصدر الموجودة في ZIP.
- جرد الاختبارات المصدرية الحالي يسجل `app=42` و`core=13` و`data=34` و`domain=149` و`playback=3` و`feature:cast=3` و`feature:catalogue=5` و`feature:dlna=15`، إضافة إلى اختبارات ملاك الميزات الأخرى؛ نقل الاختبار لا يعني أنه نُفّذ في هذه المرحلة.
- جرد ملكية المصدر وقائمة triage وفحص رسم الوحدات أدوات مصدرية؛ لا تثبت صحة bytecode أو سلوك Android. تُحدّث قائمة triage بواسطة `python3 tools/r5_app_adapter_triage191.py`.
- **لم يُجرَ Android/Gradle build في هذه المرحلة** تنفيذًا لطلب تأجيل بناء التطبيق حتى اكتمال التعديلات. لا يُعلن عن APK جديد أو صلاحية تثبيت بناءً على هذه الفحوص.
- عند بلوغ النسخة النهائية فقط، شغّل بناء الوحدات والاختبارات وLint/R8 ثم قبول الهاتف وAndroid TV وCast/DLNA، وسجّل النتائج الفعلية قبل إصدار APK.

## مراجع حالية وتاريخية

- الرسم: `docs/generated/GRADLE-MODULE-DEPENDENCIES.md`.
- الحدود: `docs/architecture/BOUNDARIES.md`.
- قبول الإصدار والجهاز: `docs/guides/DEVICE-ACCEPTANCE-191.md`.
- وثائق `docs/r6/` و`STRUCTURE-REVIEW-R6-AR.md` ونسخ r3/r4.1 تسجل خط أساس أو تاريخ مراحل سابقة؛ لا تستخدم أعدادها لوصف وحدات Gradle الحالية.
