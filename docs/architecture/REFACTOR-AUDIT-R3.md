# تدقيق معماري فعلي — RabieTV2 191-r3

تاريخ الفحص: 2026-12-08  
المصدر: `RabieTV2-191-r3-project-source.zip` فقط.  
نطاق الفحص: كامل ملفات الإنتاج في `app/` و`data/` و`domain/`، اختبارات الوحدات، ملفات Gradle وManifest وProGuard، الوثائق وسكربتات التدقيق.  
هذا تقرير مصدر ثابت؛ لم يُنفّذ التطبيق على جهاز ولم ينجح Gradle في البدء بسبب تعذّر الوصول إلى `services.gradle.org`.

## خلاصة القياس المثبت

- الموديولات الفعلية: `app → (data, domain)` و`data → domain` و`domain` مستقل. `data/build.gradle` يقيّد اعتماده على `:domain` وحده، وحراس البناء يفحصون الاعتمادات ومراجع Activity. `domain/build.gradle` يفرض Kotlin/JDK فقط.
- جرد الإنتاج: 385 ملف مصدر/مورد عبر الموديولات الثلاثة، بعد تشغيل `tools/audit_project.py`.
- `MainActivity`: 358 تصريح خاصية في العمق الأول؛ 79 حقلًا خلفيًا، 10 `lateinit`، 10 خصائص مفوضة، 259 accessor، و18 دالة عضو وفق `tools/measure_main_activity.py`. هذه أرقام القياس الحالي، وليست تقدير 89/13 الوارد في وثائق أقدم.
- امتدادات `MainActivity`: 332 اسم دالة فريدًا بطول 6 فأكثر. مطابقة أسماء الدوال في `tools/feature_coupling.py` تقديرية وليست تحليلًا رمزيًا.
- توجد 10 أزواج ميزات ذات استدعاء متبادل بحسب القياس التقديري، وأبرزها `main↔playback` و`main↔sources` و`playback↔sources`.
- حارس `ArchitectureGuardsTest` الحالي يمنع نمو الحقول الخلفية فوق 79 و`lateinit` فوق 10، ويمنع الأصناف المتداخلة غير المسموحة والامتدادات المظللة. ويختبر غياب اعتماد Activity في عدد من مالكي Cast/DLNA/Playback.
- `app/build.gradle`: `versionCode=191` و`versionName=10.9-mac148-complete-191` و`applicationId=com.rabie.tv2` و`compileSdk=34` و`minSdk=23` و`targetSdk=34`. لم تُغيّر.
- Release مفعّل فيه R8 وتقليص الموارد. إعداد التوقيع يعتمد على `RABIE_KEYSTORE` ومتغيرات الأسرار الأربعة؛ لم تُرفق مفاتيح توقيع في الأرشيف.

## سجل المشاكل والقرارات

| الحالة | المسار | المسؤولية المختلطة / الاعتماد المثبت | الأثر | التعديل المطلوب | اختبار القبول |
|---|---|---|---|---|---|
| متبقٍ | `feature/src/main/java/com/rabie/tv2/features/main/MainActivity.kt` | ما زالت Activity تجمع دورة الحياة وربط العرض مع 79 حقلًا خلفيًا و10 `lateinit`، إضافة إلى نقاط دخول تستعملها امتدادات الميزات. الموجّهات الـ259 ليست كلها حالة مملوكة لـActivity، لذلك لا يصح عدّها حقولًا خامًا. | تغييرات المصدر والتشغيل والتنقل قد تتقاطع عبر الشاشة، ويصعب اختبار ملكية الحالة دون Activity. | مواصلة استخراج مجموعات الحالة الخام فقط بعد تتبع جميع المراجع؛ الإبقاء على lifecycle وview binding في Activity؛ عدم استبدالها بمجمّع getters/setters أو Manager مركزي. | خفض عدّ الحقول مع اختبار مالك مستقل، اختبار دورة حياة، واختبار عدم الوصول إلى Activity من المالك الجديد. |
| متبقٍ | `feature/src/main/java/com/rabie/tv2/features/main/*.kt` و`features/{sources,playback,catalogue,library,offline}/` | 332 امتدادًا على MainActivity، مع 10 أزواج اقتران متبادل تقديريًا. بعض الامتدادات تنسق العرض فعلًا، وبعضها يقرأ حالة ميزات أخرى أو يستدعي امتدادات ميزة ثانية. | الاقتران لا يظهر في حدود Gradle؛ نقل ملف وحده لا يغير هذا الاعتماد. | استخراج العقود لكل اتجاه اتصال مثبت، وتمرير callbacks/قيم محددة بدل Activity، مع إبقاء تنسيق العرض في طبقة app. عدم إنشاء Service Locator. | اختبارات العقود، وحارس يثبت عدم إعادة مراجع Activity إلى المالك المستخرج، وإعادة قياس الاقتران. |
| متبقٍ | `features/main/MainActivity.kt`، `features/sources/stalker/`، `features/sources/xtream/`، `features/sources/m3u/`، `data/sources/` | دورة المصدر تستخدم `domain/sources/SourceRuntime191` و`SourceActivationScope`، لكن Activity ما زالت توصل إلغاء Volley/بحث/DLNA والتحقق عبر callback وتنتج lease تتحقق أيضًا من `isFinishing/isDestroyed/activeServerId`. | هوية المصدر محمية جزئيًا؛ ربط إلغاء Android وعقد جلسة المصدر ما زال عند نقطة الشاشة. | الحفاظ على ترتيب `beforeSourceChange` ثم إبطال الجلسة ثم تعيين المصدر. فصل orchestration المتبقي عبر عقد واضح بعد إثبات كل مستهلك. | `SourceRuntime191Test`، اختبارات تبديل المصدر أثناء طلب/تحميل، ورفض callback القديم بعد تبديل المصدر. |
| متبقٍ | `features/catalogue/` و`presentation/catalogue/` و`domain/catalogue/` | توجد `CatalogueStore191` و`CatalogueScreenState` و`CatalogueRefreshState191` و`CatalogueSessionCoordinator`، لكن بعض الوصول لا يزال يمر عبر خصائص Activity وامتدادات المصادر. | قد يبقى ربط واجهة الفهرس وجلسة التحميل موزعًا، رغم وجود ملاك مستقلين. | توحيد نقطة ملكية جلسة الفهرس والصفحات فقط حيث تتطابق الدلالات؛ عدم تغيير ثبات مراجع القوائم المشتركة أو قواعد ترتيب المزوّد. | اختبارات `CatalogueSessionCoordinatorTest` و`CatalogueLoading191Test` و`CataloguePageCoordinatorTest`، مع تبديل المصدر أثناء صفحة قيد التنفيذ. |
| متبقٍ | `features/playback/player/` و`features/playback/smart/` و`features/sources/servers/MainFailover.kt` و`features/main/runtime/` | يوجد `Media3Preparation191` لتجهيز Media3، لكن Nova/recovery/failover/lifecycle/surface ما زالت موزعة على محولات وامتدادات مختلفة. ترتيب كل مسار ليس موحدًا بالضرورة. | احتمال تراجع ترتيب stop/setMediaItem/setMediaSource/prepare/play أو تحرير اللاعب عند دمج مسارات متشابهة ظاهريًا. | لا دمج قبل توثيق التسلسل التنفيذي لكل مسار؛ استخراج قرارات السياسة إلى domain وتأثيرات Media3 إلى app adapters مع المحافظة على ترتيب كل مسار. | اختبارات ترتيب التأثيرات، وإلغاء التحضير القديم، وملكية اللاعب/السطح، وتشغيل Nova والاسترجاع والبدائل. قبول جهاز مطلوب. |
| متبقٍ | `features/cast/ui/CastSessionOwner191.kt` و`features/cast/` و`CastProxyService143` | `CastSessionOwner191` يملك listener والجلسة ويفصلها عن Activity، لكن بدء/إيقاف proxy والخدمة وتسليم المصدر لا يزال يمر عبر جسور Android وامتدادات MainActivity. | خطر تسليم متأخر أو تحرير موارد جلسة قديمة عند الانتقال بين المحلي وCast. | استكمال عقد handoff وهوية أمر مستقلة، وتوثيق مالك socket/proxy/service ونقطة الإغلاق؛ عدم تغيير سلوك fallback أو headers. | `CastSwitch167Test` و`LiveCastHandoff160Test` و`LiveCastSource159Test`، مع اختبار إلغاء handoff قديم. |
| جزئي | `features/dlna/control/DlnaControlTransport191.java` و`features/dlna/discovery/DlnaDiscovery191.kt` و`features/dlna/live/DlnaCastService.kt` و`features/dlna/movie/MovieDlnaRuntime191.kt` | ملكية أمر DLNA ذات revision، وticket للاكتشاف، ومالكو HTTP/relay موجودون. لكن `DlnaCastService` يحتفظ بحالة تشغيل وWakeLock/WifiLock وproxy في companion/service، وواجهة MainActivity تنسق بدء/إيقاف الخدمة. | الملكية موزعة بين خدمة Android ومالكي البروتوكول؛ يلزم إثبات أن الإيقاف/إعادة التشغيل لا يحرر مورد جلسة أحدث. | توثيق دورة حياة الخدمة والـproxy والاتصالات؛ نقل أي حالة متبقية فقط مع اختبار lifecycle. الحفاظ على سياسات relay والرابط المباشر والمهلات الحالية. | `DlnaDiscovery191Test` و`DlnaSend191Test` و`DlnaProxyServer191Test` و`DlnaRelay163Test` و`DlnaLiveStream191Test`، مع اختبار start/stop متكرر. |
| متبقٍ | `MainActivity.kt` الأصناف المتداخلة: `Ch` و`Server` و`XtreamCallback` و`ServerItem` و`RefreshView156` وAdapters | نماذج توافق ومحولات واجهة متداخلة داخل Activity؛ `Ch/Server` يرثان نماذج domain، وتوجد قواعد R8/JSON تاريخية. | إزالة أو نقل نموذج بلا فحص Gson والكاش وR8 قد تكسر بيانات قديمة أو انعكاس Gson. | فصل النماذج والمحولات كلٌّ حسب مسؤوليته، مع الحفاظ على أسماء الحقول والقيم الافتراضية وقواعد R8؛ لا حذف واجهة توافق دون حصر كل مستهلك. | `ModelCompatibilityTest` و`SmartCacheCodecTest` و`SmartCacheRepositoryTest` وبناء Release/R8 واختبار بيانات قديمة. |
| متبقٍ | `features/home/` و`features/login/` و`features/library/` و`features/offline/` و`features/guide/` و`features/updates/` | توجد سياسات domain ومالكو بيانات/تخزين مستقلون في بعض هذه الميزات؛ لا يثبت الفحص النصي وحده أن كل تنسيق شاشة مستقل عن Activity. لم يظهر في التدقيق عطل سلوكي محدد يبرر إعادة كتابة هذه الشاشات. | خطر إدخال تغييرات واسعة بلا دليل إذا أعيد تنظيمها لمجرد الشكل. | عدم إعادة الكتابة. فصل الاعتماد فقط عند إثبات حالة مشتركة أو طلب شبكة/تخزين داخل واجهة أو اقتران متبادل محدد. | اختبارات التكامل الحالية للمكتبة والمفضلة والدخول والاشتراك والتحميل، مع قبول الهاتف وAndroid TV. |
| معالج | `docs/history/ARCHITECTURE-private178.md` و`docs/history/CLOSURE-PLAN.md` و`docs/architecture/STRUCTURE-ANALYSIS.md` | وثائق r3 متعارضة: بعضها يذكر 89/13 وحقول DLNA وامتداد `dlnaStartProxy` كأنها ما زالت قائمة، بينما المصدر والحارس يقيسان 79/10 ولا يحتويان أسماء DLNA القديمة أو الامتداد المكرر. | توجيه إعادة الهيكلة إلى مشاكل سبق حلها وتضليل تقرير الإكمال. | تحديث الحالة إلى القياسات الفعلية، وفصل الوثائق التاريخية عن قائمة العمل الحية. | إعادة تشغيل أدوات القياس ومقارنة نتائجها مع الوثائق وحراس البناء. |

## ما هو مفصول بالفعل في المصدر

- `domain`: نماذج وسياسات مستقلة تشمل المصدر، الفهرس، المكتبة، الحساب/الاشتراك، الدليل، وحالة التشغيل الذكي.
- `data`: محولات المزوّدين والشبكة وفك الاستجابات والتخزين، مع اعتماد Gradle على `domain` فقط.
- `SourceRuntime191` و`SourceActivationScope`: هوية تفعيل المصدر وإبطال الجلسات.
- `CatalogueStore191` وحالة الشاشة/التحديث والمنسق: أجزاء من ملكية الفهرس والتحميل.
- `CastSessionOwner191`: listener والجلسة واتصال Cast SDK.
- `DlnaControlTransport191` و`DlnaDiscovery191` و`DlnaSend191` و`DlnaProxyServer191` و`DlnaLiveStream191` و`MovieDlnaRuntime191`: أجزاء مستقلة من التحكم والاكتشاف والوساطة.
- `Media3Preparation191` وموارد التشغيل وجلسات Nova/recovery وsurface/heartbeat: أجزاء من حدود التشغيل.
- `ArchitectureGuardsTest` وحراس Gradle: حدود مصدرية وموديولية تمنع عدة أنواع من الرجوع.

هذه قائمة بما هو موجود في المصدر، وليست إثباتًا لتجربة runtime أو جهاز.

## التحقق المنفذ في هذه البيئة

| الفحص | النتيجة |
|---|---|
| SHA-256 للـZIP الأصلي ونسخته المحفوظة | متطابق |
| `python3 tools/audit_project.py` | PASS — 385 ملف إنتاج/مورد |
| `python3 tools/measure_main_activity.py` | PASS — 79 backing / 10 lateinit / 332 امتدادًا |
| `python3 tools/feature_coupling.py` | اكتمل القياس — 10 أزواج متبادلة تقديريًا |
| `python3 tools/media3_order.py` | اكتمل توليد خريطة مواضع الاستدعاء |
| `./gradlew ...` | لم يبدأ: ملف wrapper غير قابل للتنفيذ مباشرة؛ جُرّب `bash gradlew` |
| `bash gradlew testDebugUnitTest verifyDataArchitecture verifyProjectOrganization --no-daemon` | BLOCKED قبل Gradle: `UnknownHostException: services.gradle.org` أثناء تنزيل Gradle 8.5 |
| اختبارات JVM/Android وLint وR8 وRelease/APK | لم تُنفّذ؛ Gradle 8.5 غير متاح دون الشبكة |
| توقيع APK بمفتاح الإصدار السابق | لم يُنفّذ؛ لا keystore أو أسرار توقيع مرفقة |
| اختبار الهاتف/Android TV/Cast/DLNA ومزوّدي MAC/Xtream/M3U | لم يُنفّذ؛ يتطلب بيئة وأجهزة/حسابات اختبار فعلية |

## حدود هذا التسليم

لم يُجرَ تغيير منطقي على بروتوكولات المزوّدين أو URLs/headers/timeouts/retry أو ترتيب تشغيل Media3 أو التخزين. سبب ذلك أن Gradle لم يتمكن حتى من تنزيل توزيعة البناء؛ إدخال إعادة هيكلة Kotlin/Java غير قابلة للترجمة والتحقق في هذه البيئة سيعرّض المصدر والسلوك للخطر. التعديل المنفذ في هذا التسليم هو توثيق التدقيق وتصحيح الوثائق الحية التي ثبت تعارضها مع المصدر، مع إعادة توليد فهرس الإنتاج وخريطة Media3. لذلك لا يُعلن هذا التسليم اكتمال إعادة الهيكلة ولا APK صالحًا للتجربة.
