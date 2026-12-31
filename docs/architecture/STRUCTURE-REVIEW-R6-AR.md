# مراجعة تنظيم الهيكلة — RabieTV2 (r4.1 / 191)

التاريخ: 2026-12-12 — الأساس: الأرشيف `rabie34.zip` (شجرة `rabie_r41_work`).

## حدود هذه المراجعة
- فحص ثابت للمصدر والملفات؛ شُغِّلت أدوات التحقق الـ14 في `tools/` قبل التعديل وبعده وكلها `PASS`.
- **لم يُشغَّل Gradle ولا اختبارات Android ولا Lint ولا R8** (بيئة الفحص بلا شبكة ولا Android SDK). لذلك اقتصرت التعديلات على ما يمكن إثبات سلامته بالأدوات الموجودة، وتُرك الباقي لخطة مرحلية (القسم 5).
- الأرقام أدناه مقاسة من المصدر نفسه.

## 1) الإيجابيات
1. **فصل موديولات واضح ومفروض آليًا**: `domain` (Kotlin/JDK فقط) ← `data` ← `app`. مهام `verifyDomainBoundary` و`verifyDataModuleDependencies` و`verifyDataArchitecture` و`verifyProjectOrganization` و`verifyMainScreenArchitecture` مربوطة بـ`preBuild` و`check`، فلا يمكن كسر الحدود دون أن يفشل البناء.
2. **`domain` نظيف**: 83 ملفًا بلا اعتماد على Android/Gson/Firebase، وكل الحزم تطابق المجلدات تقريبًا (ملف واحد استثناء). `data` كذلك: 51 ملفًا بلا أي عدم تطابق.
3. **تنظيم `app` حسب الميزة**: 12 مالكًا (`main, home, login, updates, guide, sources, catalogue, playback, cast, dlna, offline, library`) + `application/core/compat/presentation/castproxy`، وكل ملف إنتاج مُلزَم بمالك (يُفرض في `verifyProjectOrganization`).
4. **جذر تركيب (Composition Root) صريح** في `application/composition/main` و54 عقد Binding مملوكة للميزات، لا تعتمد على بعضها (مفروض في `verifyMainScreenArchitecture`).
5. **تغطية اختبارات واسعة**: 185 ملف اختبار (114 في `app` و71 في `domain`) تشمل حراس معمارية واختبارات Robolectric وDLNA/SOAP.
6. **CI منضبط**: اختبارات debug+release، بناء R8 مع رفع `mapping.txt`، Lint يُفشل الـjob، وتوقيع CI مؤقت بوضوح (ليس مفتاح الإنتاج).
7. **أسرار خارج المصدر**: مفتاح TMDB من البيئة/`local.properties`، التوقيع من متغيرات بيئة ويفشل بصراحة عند غيابها، `allowBackup=false`.
8. **وسم الوثائق التاريخية** كتاريخية بدل إيهام القارئ بأنها قياس حي.

## 2) السلبيات (مرتّبة بالأثر) وما تم بشأنها

| # | السلبية | الأثر | الحالة |
|---|---|---|---|
| 1 | **146 من 255 ملفًا في `app` (57%) تعلن الحزمة `com.rabie.tv2` رغم وجودها في مجلدات فرعية** (`features/home/…` وغيرها). شجرة المجلدات تقول «ميزة» والحزمة تقول «جذر». | لا يمكن فرض الحدود على مستوى الحزم؛ التنقل في IDE مضلِّل؛ اعتماد ضمني على الوصول داخل الحزمة نفسها. | ⚠️ لم يُغيَّر (يحتاج إعادة هيكلة من IDE + مراجعة Manifest/R8/reflection + بناء) |
| 2 | **أسماء بأرقام نسخ/تذاكر**: 255 من 389 ملف إنتاج فيها رقم (`…191`, `…143`, `…156`) و123 تبدأ بـ`Main`؛ وأصناف `…Scope191` للـBinding. | قراءة وبحث صعبان؛ الاسم يصف تاريخ العمل لا المسؤولية. | ⚠️ لم يُغيَّر (إعادة تسمية جماعية تحتاج IDE + بناء) |
| 3 | **الاختبارات مسطّحة**: 112 من 114 اختبار `app` في مجلد واحد، و24 اختبار `domain` في جذر الحزمة، و13 ملف `Legacy*` (مرجعيات قديمة) مخلوطة بالاختبارات الفعلية. | صعوبة إيجاد اختبار ميزة؛ المرجعيات القديمة تُقرأ كاختبارات. | ⚠️ لم يُغيَّر (النقل يخلق عدم تطابق حزمة/مجلد حتى يُحلّ البند 1) |
| 4 | **لا اختبارات في `data`** (`data/src/test` غير موجود)؛ اختبارات مستودعات `data` (مثل `StalkerPageRepositoryTest` و`XtreamApiClientTest`) تعيش في `app`. | الموديول لا يُختبر باستقلاله؛ يضعف معنى الفصل. | ⚠️ لم يُغيَّر (يحتاج `testImplementation` في `data/build.gradle` وبناء) |
| 5 | **فوضى التوثيق**: 40 ملفًا مبعثرًا في جذر `docs/` (من 53 إجمالًا)، حالي وتاريخي مخلوطان، و`docs/ARCHITECTURE.md` قديم («private trial178») يصطدم اسمه بـ`ARCHITECTURE.md` الحالي في الجذر. | القارئ لا يعرف أي وثيقة هي المرجع. | ✅ **عُدِّل** |
| 6 | **لا README في الجذر**، و5 ميزات من 12 بلا README (`home, login, updates, guide, library`)، و21 ملفًا في `tools/` بلا شرح. | بداية بطيئة لأي مطوّر جديد. | ✅ **عُدِّل** |
| 7 | **نظافة المستودع**: 20 ملف `.pyc` داخل `tools/__pycache__` في الأرشيف و`.gitignore` يغطي القليل فقط. | ضجيج في git. | ✅ **عُدِّل** |
| 8 | **CI يعتمد على `app/google-services.json`** بينما `.gitignore` يستثنيه؛ نسخة جديدة من المستودع لا تُبنى دون خطوة استعادة. | بناء CI هش. | ✅ **عُدِّل** (خطوة اختيارية من Secret + قالب `.example`) |
| 9 | **مستودع JitPack مُعلَن دون أي اعتماد يستخدمه** + رابط Maven Central مكرر. | سطح هجوم سلسلة توريد بلا فائدة. | ✅ **عُدِّل** |
| 10 | **إعداد البناء مبعثر**: لا `build.gradle` جذري ولا Version Catalog؛ نسخ المكتبات متفرقة (Media3 1.2.1 مكررة 3 مرات، Java/Kotlin 17 مكررة). | تحديث الإصدارات يدوي ومعرّض للتفاوت. | ⚠️ لم يُغيَّر (يحتاج بناء للتحقق) |
| 11 | **ملفات تركيب كبيرة وكثيفة**: ثلاثة ملفات `MainScreen*Graph191` (نحو 400–455 سطرًا، 31–38 KB لكل منها) و`MainServers.kt` (~30 KB)؛ و1238 سطرًا أطول من 160 حرفًا في 193 ملفًا. | صعوبة المراجعة والفروق (diff). | ⚠️ لم يُغيَّر (تقسيم/تنسيق دون بناء خطر) |
| 12 | **أمن**: كلمة مرور المستخدم تُحفظ نصًا في `SharedPreferences` (`LoginPreferences191`: المفتاح `password`)؛ و`network_security_config` يسمح بالنص الصريح عمومًا (`base-config`) بينما `usesCleartextTraffic="false"` في Manifest — والأول هو المعتمد فعليًا من API 24. | كلمة المرور قابلة للاستخراج من جهاز مُجذَّر؛ إعداد مضلِّل. | ⚠️ لم يُغيَّر (يغيّر سلوك الجلسات؛ يحتاج قرارك) |
| 13 | **تكرار موارد**: `bg_pack_1.jpg` = `premium_wallpaper152.jpg` (38 KB مطابقان). و`bg_home_photo.jpg` مطابق أيضًا لكنه في `drawable/` (حاوية كثافة مختلفة) فلا يُدمج آليًا. | حجم مستودع طفيف (الـAPK ينقّحه `shrinkResources`). | ⚠️ لم يُغيَّر (منخفض الأثر) |
| 14 | **جذرا مصدر في `domain/src/main`**: `java/` و`kotlin/` بنفس الحزم، وفيه ملف Kotlin واحد داخل `java/` (`ChannelNameCleaner191.kt`). | ازدواج غير لازم. | ⚠️ لم يُغيَّر (يحتاج تحديث الجرد والأدوات؛ يُنفَّذ مع البند 1) |
| 15 | **التصحيح محليًا يتطلب مفتاح الإنتاج**: `debug` موقَّع بإعداد `production` ويفشل دون المتغيرات الأربعة. | عائق للمطوّر الجديد (لكنه مقصود لتحديث النسخة المثبّتة). | ℹ️ قرار تصميمي مُوثَّق في README الجذر |

## 3) ما عُدِّل فعليًا في هذه الحزمة
- `docs/`: من 40 ملفًا مبعثرًا في الجذر إلى `architecture/` (حالي) و`guides/` و`r5/` و`generated/` (مُولَّد) و`history/` (تاريخي) + `docs/README.md` فهرس. نُقل `docs/ARCHITECTURE.md` القديم إلى `history/ARCHITECTURE-private178.md` لإزالة الالتباس مع `ARCHITECTURE.md` الجذر.
- حُدِّثت كل المراجع المتأثرة: `gradle/architecture-boundaries.gradle` (مسار الجرد)، `tools/audit_project.py`، `tools/r5_feature_dependency_graph.py`، `tools/media3_order.py`، README الميزات، تعليق `ArchitectureGuardsTest`، وروابط `ARCHITECTURE.md` الجذر. بعد النقل: **0 مرجع وثائقي مكسور** (كان 0 قبل النقل أيضًا)، وأدوات التحقق الـ14 `PASS`، والجرد المُعاد توليده بعد النقل مباشرة كان مطابقًا بايت-ببايت للأصل (ثم أُضيفت إليه READMEs الميزات الجديدة).
- إضافة: `README.md` (جذر)، `tools/README.md`، وREADME للميزات الخمس الناقصة (أُدرجت في `docs/generated/PROJECT-FILES.tsv` لأن `verifyProjectOrganization` يشترط إدراج كل ملف تحت `src/main`).
- `.gitignore` موسَّع؛ حُذف `tools/__pycache__`.
- `settings.gradle`: حذف JitPack والرابط المكرر.
- CI: `permissions: contents: read` + خطوة اختيارية لاستعادة `google-services.json` من Secret باسم `GOOGLE_SERVICES_JSON`؛ وأُضيف `app/google-services.json.example`.

## 4) لم يُعدَّل عمدًا
لا ملف مصدر (`.kt`/`.java`) ولا مورد ولا Manifest ولا `build.gradle` للموديولات لُمس؛ فالأدوات الـ14 وبعض الاختبارات تقرأ مسارات المصدر مباشرة، وأي نقل بلا بناء كامل قد يكسر البناء دون أن يظهر ذلك هنا.

## 5) الخطة المقترحة للمتبقي (بالترتيب الآمن)
1. **أولًا قرار الأمن (البند 12)**: حفظ رمز الجلسة فقط أو استخدام `EncryptedSharedPreferences` بدل كلمة المرور الخام.
2. **توحيد الحزم لميزة واحدة تجريبية** (مثلًا `login`): في Android Studio → *Refactor › Move* إلى `com.rabie.tv2.features.login`، ثم مراجعة `AndroidManifest.xml` و`proguard-rules.pro` وأي ذكر بالاسم الكامل، ثم `./gradlew :app:testDebugUnitTest :app:lintDebug assembleRelease`. كرّر ميزة ميزة (الأصغر أولًا: `login` ← `updates` ← `guide` ← `library` ← `home`).
3. بعد توحيد حزم كل ميزة: **نقل اختباراتها** إلى مجلد/حزمة الميزة وفصل `Legacy*` في مجلد `legacy/`.
4. **اختبارات `data`**: أضف `testImplementation` (junit وorg.json) في `data/build.gradle` وانقل اختبارات المستودعات إليه.
5. **Version Catalog** (`gradle/libs.versions.toml`) وتوحيد إعدادات Java/Kotlin 17 في مكان واحد.
6. **إعادة تسمية الأرقام**: بعد البند 2 فقط (إعادة تسمية IDE آمنة)، مع حذف الأجزاء الرقمية تدريجيًا.
7. تقسيم `MainScreen*Graph191` و`MainServers.kt` وضبط تنسيق (ktlint/spotless) على الملفات الجديدة فقط أولًا.
