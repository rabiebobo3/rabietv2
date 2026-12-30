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

## ما أُنجز وما تبقى من التنظيم الشامل

جرد `docs/generated/STRUCTURE-4-OWNERSHIP-INVENTORY.md` الحالي يسجل 218 ملفًا في شجرة App، منها 162 ملفًا تحت حزم الميزات، و42 ملفًا لربط Main و32 adapter للشاشة/المشغل. أُضيف `docs/generated/STRUCTURE-4-APP-ADAPTER-TRIAGE.csv` كقائمة مراجعة سطرية لكل ملف App متبقٍ تحت حزم الميزات مع إشارات مصدرية أولية؛ التصنيف الآلي ليس قرار نقل ولا يثبت أن كل ملف Android-bound. نُقل DLNA HTTP media relay واختباراته إلى `:feature:dlna`، وثمانية عقود Stalker/Xtream المحايدة عن Android إضافةً إلى عقد Sources/Catalogue إلى `:feature:sources` (`15` ملف إنتاج)، وGateway الحساب إلى `:feature:home`، ومزوّدا Login وواجهة نتيجة التحديث إلى `:feature:login` مع تبعيات Firebase/lifecycle المعلنة. بقي عقد Player/Catalogue في تركيب App لأن نقله إلى `:feature:playback` ينشئ حافة إنتاجية بين ميزتين شقيقتين يمنعها حد الرسم الحالي. جميع العقود المنقولة عامة كي تستهلكها تركيبة App؛ ولا توجد ملفات إنتاج باقية في جذر `feature/src/main` القديم. هذه الأعداد ليست إعلانًا أن App صار Composition Root فقط.

الخطوات المتبقية تُنفّذ تدريجيًا مع الحفاظ على سلوك التطبيق:

1. مراجعة قائمة triage للـ162 ملفًا المتبقية واحدًا واحدًا، واستبدال التصنيف الآلي بحكم مالك مدعوم بتتبّع callers والاعتمادات والاختبارات؛ انقل فقط منطق الميزة المستقل خلف Port إلى مالك `:feature:*`، وأبقِ Activity/Resource/Manifest في المضيف.
2. تخفيف معرفة `Main` و`player` بتفاصيل الميزات عبر عقود مالكها، مع إبقاء تركيبها في App. لا تُنشئ مالك حالة أو لاعبًا موازيًا.
3. نقل كل اختبار إلى مالك الإنتاج الذي يختبره؛ نُقلت سابقًا اختبارات نقية إلى Domain/Feature Catalogue، وفي المراجعة الحالية نُقلت 13 ملف Kotlin لاختبارات/مساعدات اختبارية مجمدة من App إلى Data (Xtream وStalker وSmart Cache)، واختبار ثابت Media3 إلى Playback، واختبار تدفق Xtream الخالص إلى Domain، واختبار حالة العرض الخالص إلى `:core:screen-state`. بقيت اختبارات تكامل Composition Root أو Android-bound في App عند الحاجة. النقل هنا تنظيمي ولم تُنفّذ الاختبارات عبر Gradle في هذه المرحلة.
4. بعد كل دفعة، حدّث الحراس والجرد المولّد، وشغّل فحوص المصدر. لا تنفّذ إعادة تسمية جماعية لأسماء الأصناف المرقمة أو namespaces المخزنة قبل قبولها واختبارات التوافق.
5. أجّل compilation وJUnit/Robolectric وLint/R8 وقبول الأجهزة إلى بوابة النسخة النهائية حسب طلب المستخدم؛ لا تعتبر نجاح التحليل الساكن اكتمالًا أو إصدارًا.

## التحقق والحالة

- التحقق الساكن من عقود الهيكلة: **204 فحوص**.
- مجموعة التحقق المصدري المتكاملة: **144 أداة/حارس Python** عند تشغيلها على شجرة المصدر الموجودة في ZIP.
- جرد الاختبارات المصدرية الحالي يسجل `app=44` و`core=13` و`data=34` و`domain=149` و`playback=3` و`feature:catalogue=5` و`feature:dlna=14`، إضافة إلى اختبارات ملاك الميزات الأخرى؛ نقل الاختبار لا يعني أنه نُفّذ في هذه المرحلة.
- جرد ملكية المصدر وقائمة triage وفحص رسم الوحدات أدوات مصدرية؛ لا تثبت صحة bytecode أو سلوك Android. تُحدّث قائمة triage بواسطة `python3 tools/r5_app_adapter_triage191.py`.
- **لم يُجرَ Android/Gradle build في هذه المرحلة** تنفيذًا لطلب تأجيل بناء التطبيق حتى اكتمال التعديلات. لا يُعلن عن APK جديد أو صلاحية تثبيت بناءً على هذه الفحوص.
- عند بلوغ النسخة النهائية فقط، شغّل بناء الوحدات والاختبارات وLint/R8 ثم قبول الهاتف وAndroid TV وCast/DLNA، وسجّل النتائج الفعلية قبل إصدار APK.

## مراجع حالية وتاريخية

- الرسم: `docs/generated/GRADLE-MODULE-DEPENDENCIES.md`.
- الحدود: `docs/architecture/BOUNDARIES.md`.
- قبول الإصدار والجهاز: `docs/guides/DEVICE-ACCEPTANCE-191.md`.
- وثائق `docs/r6/` و`STRUCTURE-REVIEW-R6-AR.md` ونسخ r3/r4.1 تسجل خط أساس أو تاريخ مراحل سابقة؛ لا تستخدم أعدادها لوصف وحدات Gradle الحالية.
