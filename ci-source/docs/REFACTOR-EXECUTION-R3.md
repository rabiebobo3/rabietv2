# سجل تنفيذ إصلاحات الهيكلة — r3

المصدر الأساسي: `RabieTV2-191-r3-audited-source.zip`  
SHA-256 قبل التعديل: `908adc0f564421a42a17a1b7b1ab10e693a110a79c9c594cb7eef67719f84dde`

هذا السجل يميّز بين التعديل المنفذ والتحقق الذي شُغّل فعليًا. لا يعني وجود عقد أو اختبار أن بناء Android كاملًا نجح.

## سجل البنود

| الحالة | الملفات والرموز | قراء/كتّاب الحالة قبل التعديل | المالك بعد التعديل | الاعتماد المزال | السلوك المحفوظ | اختبار القبول / الدليل |
|---|---|---|---|---|---|---|
| متحقق جزئيًا (اختبار Kotlin مستقل؛ تكامل Android غير متحقق) | `app/.../MainActivity.kt`: `isSearchActive`, `originalItemsForSearch`; `app/.../navigation/MainSearch.kt`: `filterSearchUi191`; `MainNavigation.kt`: `setModeUi191`, `renderGalleryUi191`; `MainOrder.kt`: `saveCustomOrder`; `presentation/catalogue/CatalogueScreenState.kt` | البحث يكتب الحقلين؛ التنقل يمسحهما؛ العرض والترتيب يقرآن `isSearchActive` | `CatalogueScreenState<T>` يملك `searchActive` ولقطة `preSearchItems` وعمليات begin/restore/clear | أزيلت حالة البحث الخام من `MainActivity` وأصبح المستهلكون الفعليون يتعاملون مع مالك حالة الفهرس مباشرة بدل حقلين على الشاشة | حفظ لقطة واحدة عند أول إدخال، عدم استبدالها أثناء تحديث الاستعلام، إرجاع قائمة mutable جديدة مع الحفاظ على هوية عناصرها، تحرير اللقطة بعد الاستعادة، ومسحها عند تغيير الوضع؛ يبقى منطق البحث/التصفية والتشغيل الصوتي دون تغيير | اختبارات `CatalogueScreenStateTest` الجديدة؛ شُغّل `kotlinc` على المالك واختبار عقد مستقل ونجح `SEARCH_SNAPSHOT_CONTRACT_PASS`. لم تُشغّل اختبارات Gradle أو compile app بسبب غياب Gradle 8.5 وSDK |
| متعذر بأمان في هذه البيئة | `MainActivity.kt`, `MainLiveRecovery.kt`, `MainHeartbeat191.kt`, `MainLifecycle191.kt` | `Activity` وامتدادات التشغيل تقرأ/تكتب handlers وrunnable واللاعب والقناة؛ `Heartbeat191` يستهلك Port لكن المحول يلتقط Activity | مالك دورة حياة مستقل يملك الجدولة والبدء والإيقاف، مع adapter محدود | يتطلب إعادة تصميم دورة حياة وربط callbacks وتتبّع كل المستهلكين | يجب الحفاظ على heartbeat مرة واحدة، وإبطال القناة القديمة، وإزالة callbacks عند الإيقاف والتدمير | لم يُنفذ؛ لا يمكن إثبات compile/lifecycle في غياب Android SDK وGradle. لم يتم نقل حقول شكليًا |
| متعذر بأمان في هذه البيئة | `SourceRuntime191`, `SourceActivationScope`, `MainActivity.cancelSourceRequests`, جلسات Stalker/Xtream وM3U وكتالوج | `Activity` تنسق إلغاء Volley والبحث وDLNA وتبديل source identity؛ الملاك domain/data تملك أجزاء من الجلسات | منسق تفعيل في app يربط عقود المصدر بمحوّلات Android، مع الحفاظ على ترتيب الإبطال الحالي | يتطلب تتبع كامل ترتيب التغيير والمراجع المشتركة واختبارات request cancellation | لا تغيير في ترتيب `beforeSourceChange` ثم إبطال الجلسة ثم تعيين المصدر؛ لا تغيير في URLs/headers/timeouts/retry | لم يُنفذ؛ لا تعديل لمسارات MAC/Portal أو Stalker أو Xtream أو M3U دون اختبارات البناء والسلوك |
| متعذر بأمان في هذه البيئة | `MainCast.kt`, `CastSessionOwner191.kt`, `DlnaCastService.kt`, relay/proxy والخدمات | الملاك الحالية تملك أجزاء من الجلسة/النقل؛ Activity وخدمات Android تنسق handoff وموارد الخدمة | مالك جلسة/أمر صريح مع adapters Android وموارد مرتبطة بالجيل | يتطلب اختبارات callback قديم وstart/stop/start وإغلاق sockets/locks | الحفاظ على relay/direct/fallback والـheaders المصرح بها والمهلات | لم يُنفذ؛ لا تعديل أمني أو سلوكي بلا تشغيل اختبارات DLNA/Cast |
| لم يبدأ (لا مشكلة سلوكية مثبتة) | Home/Login/Library/Offline/Guide/Updates | توجد ملاك domain/data في مواضع موثقة؛ لا يثبت التدقيق الحالي خللًا يستدعي إعادة كتابة | إبقاء الملكية الحالية حتى يظهر مستهلك/كاتب مختلط مثبت | لا اعتماد محدد مثبت لإزالته في هذه الدفعة | الحفاظ على الواجهات والخدمات والتخزين | لا تغيير؛ لا تُخترع مشكلة لتوسيع النطاق |

## فحص البيئة والأساس

| الأمر/الفحص | النتيجة |
|---|---|
| `sha256sum RabieTV2-191-r3-audited-source.zip` | مطابق للبصمة المتوقعة |
| `cmp` بين الأرشيف ونسخة الحفظ | متطابق |
| `java -version` | OpenJDK 21.0.12 |
| `./gradlew --offline --version` | تعذر التشغيل لأن bit التنفيذ غير مضبوط في الأرشيف |
| `bash gradlew --offline --version` | حاول Wrapper تنزيل Gradle 8.5؛ فشل DNS: `UnknownHostException: services.gradle.org` |
| البحث عن Gradle 8.5 وAndroid SDK و`android.jar` و`apksigner` | لم توجد ملفات قابلة للاستخدام في المسارات المفحوصة |
| `python3 tools/audit_project.py` قبل التعديل | PASS: 385 ملف إنتاج/مورد |
| `python3 tools/measure_main_activity.py` قبل التعديل | 79 backing / 10 lateinit / 259 accessors / 332 extension names |
| `python3 tools/feature_coupling.py` قبل التعديل | 10 أزواج متبادلة تقديرية؛ أكبرها main↔playback 40/27، main↔sources 33/37، playback↔sources 25/14 |
| `python3 tools/media3_order.py` قبل التعديل | أنشأ خريطة مواضع؛ ليست ترتيب تنفيذ runtime |
| `kotlinc` لعقد `CatalogueScreenState` | PASS: `SEARCH_SNAPSHOT_CONTRACT_PASS` |
| Gradle tests / Android compile / lint / R8 / Release | BLOCKED: Gradle 8.5 غير متاح وAndroid SDK غير موجود |
| keystore / signing secrets | لم يُعثر على keystore أو أسرار توقيع؛ لم تُعرض أي قيم سرية |

## ملاحظات التحقق

- تم الحفاظ على رقم الإصدار والحزمة وSDK والاعتماديات وواجهات التخزين.
- لم تُغيّر مسارات التشغيل أو MAC/Portal أو Cast/DLNA أو طلبات المزوّدين.
- لم يُبنَ APK؛ لذلك لا توجد شهادة APK أو بصمة APK لهذه الدفعة.
- لا تُعد حالة البحث «متحققة بالكامل» قبل تشغيل app unit tests وcompile وLint على بيئة Android مناسبة.

## مقارنة القياس قبل/بعد هذه الدفعة

| القياس | قبل | بعد | التفسير |
|---|---:|---:|---|
| MainActivity backing fields | 79 | 77 | أزيلت ملكية حقلي بحث خام وانتقلت إلى `CatalogueScreenState` مستخدم فعليًا |
| `lateinit` | 10 | 10 | لا تغيير |
| accessors | 259 | 259 | لا إخفاء للاعتماد عبر موجّهات جديدة |
| امتدادات MainActivity | 332 | 332 | لم يُنقل كود إلى امتدادات إضافية ولم تتغير الأسماء لإخفاء القياس |
| أزواج الاقتران المتبادل التقديرية | 10 | 10 | لم تُعالج حدود main/playback/sources في هذه الدفعة |

تم أيضًا ترجمة ملف اختبار `CatalogueScreenStateTest.kt` باستخدام `kotlinc` مع واجهة JUnit stub للتحقق من صحة صياغة Kotlin فقط؛ هذا ليس تنفيذًا للاختبارات ولا بديلًا عن Gradle/JUnit.
