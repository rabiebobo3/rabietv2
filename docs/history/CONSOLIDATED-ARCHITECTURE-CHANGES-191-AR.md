# RabieTV2 191 — سجل التعديلات الهيكلية الموحّدة r4.1

هذه الشجرة مبنية على `RabieTV22-191-r4.1-prayer-backgrounds-restored-source.zip` الأصلي، وجميع التعديلات التالية مدمجة في مصدر واحد. جذر المشروع بقي في مكانه، ولم يُضف مجلد `src/` خارجي.

## البنية الأصلية التي تم الحفاظ عليها

- `MainActivity` كمدخل Android خفيف، و`MainScreenComposition191` كجذر تركيب الشاشة.
- عقود binding وActions الموجودة، وطبقات `domain` و`data` و`app`.
- بروتوكولات M3U/Xtream/Stalker، وواجهات التحميل الحالية، وبيانات الاعتماد وروابط الخوادم.
- Media3 وإعداداته وسياسات retry/timeouts والتشغيل.
- Cast وDLNA وrelay وخدمات Android وبيانات المستخدم.
- `applicationId=com.rabie.tv2` و`versionCode=191` و`versionName=10.9-mac148-complete-191`.

## التعديلات الهيكلية المدمجة

1. **Source loading:** أوامر مستقلة Playlist/M3U وLocalFile وXtream وStalker، مع planner وdispatcher وadapter دون استبدال دوال التنفيذ القديمة.
2. **Sources session:** `SourceFeatureSession191` يجمع طلبات المصادر وهوية التفعيل وحالة تحقق السيرفر وحالة جلسات Stalker وXtream. فصل حالة Stalker protocol عن حالة صفحات Catalogue.
3. **Catalogue session:** `CatalogueFeatureSession191` يملك مخزن القنوات وحالة العرض والتنقل والتحديث وصفحات Stalker والبحث والمكتبة الشخصية لكل شاشة.
4. **Playback session:** `PlaybackFeatureSession191` يجمع Nova وRecovery وSmart Playback وlink cache وموارد التشغيل لكل شاشة.
5. **Player ownership:** `PlaybackPlayerOwner191<P>` في Domain يملك مرجع اللاعب النشط والاحتياطي، ويمنع ازدواج ملكية نفس الكائن، ويتحقق من اختيار Nova قبل الترقية.
6. **Surface ownership:** `SurfaceCoordinator191` أصبح نقطة الربط والفصل الوحيدة لمسارات Nova وPlaybackStart وFailover. تهيئة العرض الأولية تبقى في `MainUiInit191`.
7. **Cast session:** `CastFeatureSession191` يجمع مالك Cast SDK الخاص بالشاشة. `CastProxySessionOwner191` يملك generation وcallback الجاهزية أحادي الاستخدام.
8. **DLNA session:** `DlnaFeatureSession191` يجمع SOAP control وSSDP discovery. `DlnaServiceSessionOwner191` يبقى مرتبطًا بعمر خدمة Android ويمتلك proxy metadata وWakeLock/WifiLock.
9. **Verification:** اختبارات ملكية وجلسات وحراس مصدرية وجرد ملفات الإنتاج وتقرير ترتيب عمليات Media3 محدثة.

## التحقق

- سلامة الأرشيف وجرد الملفات: PASS — 518 ملف إنتاج/مورد مسجل.
- حراس Source/Catalogue/Playback/Cast/DLNA: PASS.
- تم تشغيل 58 حالة تحقق Kotlin/JVM مباشرة، وبعض اختبارات session wrappers استخدمت stubs محلية لواجهات Android/Volley. هذه ليست نتيجة تشغيل Gradle/JUnit/Robolectric للمشروع كاملًا.
- محاولة `bash gradlew :app:testDebugUnitTest :domain:test :data:test --no-daemon --stacktrace` توقفت قبل تشغيل Gradle بسبب `UnknownHostException: services.gradle.org` أثناء تنزيل Gradle 8.5.
- لم يتم Android compile أو Lint أو Release/R8 أو إنتاج APK أو اختبار جهاز/مستقبل Cast/DLNA فعلي.

## الحدود

هذا الأرشيف يحتوي التعديلات الهيكلية المذكورة فعلًا، لكنه لا يدّعي اجتياز اختبارات Gradle أو قبول الأجهزة الفعلية. لم تُغيّر روابط الخوادم أو headers أو credentials أو timeouts أو retry policies أو مخطط البيانات أو manifest أو هوية التطبيق أو الإصدار. لا تعتبره APK مختبرًا أو إصدارًا جاهزًا للنشر قبل استكمال تحقق Gradle وAndroid والجهاز الفعلي.
