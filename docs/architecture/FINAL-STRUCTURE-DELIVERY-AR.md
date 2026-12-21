# تسليم متابعة الهيكلة — RabieTV2

## الحالة التنفيذية

أُنجزت متابعة عملية على الفرع النشط `arena/c2a1f0c0-rabietv2` انطلاقاً من checkout عند الأساس `c31dd9f`. لا يوجد commit أو push في هذه المتابعة، ولم تُحذف تغييرات العمل الموجودة مسبقاً.

أصبحت وحدات Gradle التالية معرّفة ومتصلة بمالكيها:

- المضيف: `:app`
- الأساس: `:core`, `:core:network`, `:core:lifecycle`
- المجال والبيانات: `:domain`, `:data`
- التشغيل: `:playback`
- الميزات: `:feature:live`, `:feature:movies`, `:feature:series`, `:feature:player`, `:feature:favorites`, `:feature:search`, `:feature:downloads`, مع `:feature:dlna` كميزة إضافية قائمة.

## ما تغيّر في هذه المتابعة

1. أُزيلت مجلدات Playback الخارجية من `app/build.gradle`; لم يعد App يجمع ملفات من source roots تابعة لـPlayback.
2. بقيت وصلات Android التي تعتمد على الشاشات والموارد والتركيب داخل `app/features/player`. ونُقلت مُحضّرة Media3 العامة `Media3Preparation191` إلى مصدر Playback ليُبنى ضمن `:playback`.
3. أُنشئت `:feature:player` ونُقلت إليها جلسة ميزة المشغل `PlaybackFeatureSession191` واختبار ملكيتها لكل شاشة؛ صار App يعتمد على هذه الوحدة عند تركيب الشاشة.
4. أُنشئت `:core:lifecycle` لعقود مضيف Android العامة التي تستخدمها طبقة العرض والتركيب. بقيت محولات Activity والـContext المرتبطة مباشرة بمضيف التطبيق في App.
5. أُنشئت `:core:network` لسياسة تطبيع مهلات الشبكة، وربطت بها أداة فحص الوصول HTTP في Data. لا تنقل هذه السياسة تنفيذ Volley أو بروتوكولات M3U/Xtream/Stalker خارج مالكها في Data.
6. أُضيف حارس Gradle `verifyFinalModuleLayout191` لمنع رجوع مصدر Playback إلى source set الخاص بـApp، والتحقق من ملكية player/network/lifecycle والاختبارات.
7. حُدّثت جردات المشروع وحواجز التحقق لتشمل الوحدات الجديدة. يسجل جرد المصدر الحالي 628 ملف إنتاج/مورد معيّناً، ولا توجد ملفات إنتاج متبقية في جذر `feature/src/main` القديم.

## حدود المطابقة

الشجرة أصبحت أقرب بكثير إلى التخطيط المطلوب، مع الوحدات الأساسية والميزات المسماة. لكن هذا لا يساوي أن كل شاشة أو واجهة ميزتها مكتفية بذاتها: توجد موائمات كثيرة مرتبطة بـMainActivity وموارد Android داخل App عمداً لأنها تعتمد على مضيف التطبيق. جرد الملكية الحالي يسجل 30 موائماً/ملفاً مضيفاً ضمن player؛ فصل هذه الملفات أكثر يتطلب تفكيك اعتمادها على سياق الشاشة والـcomposition، ولا ينبغي نقلها شكلياً إلى مكتبة ثم الإبقاء على اعتماد عكسي.

## التحقق

نجحت فحوص المصدر الثابتة: جميع أدوات `tools/verify_*.py`، و`tools/verify_r5_integrated_source.sh`، و`tools/audit_project.py`، و`tools/verify_package_refactor191.py`، و`tools/verify_architecture_contracts191.py`، وجرد الملكية `tools/r5_architecture_inventory.py`.

**لم يُبنَ APK في هذه البيئة.** بعد ذلك حاولت تجهيز الأدوات فعلياً: وفّرت Java 17 Runtime مؤقتاً من حزمة PyPI، لكنه ليس JDK كاملاً ولا يحتوي `javac`. وحصلت على `android.jar` لمستوى API 34 مؤقتاً عبر GitHub API، لكنه ليس Android SDK كاملاً ولا يتضمن `build-tools` أو `aapt2` أو `sdkmanager`. محاولة تنزيل Temurin JDK من GitHub انتهت بإعادة توجيه إلى `release-assets.githubusercontent.com` غير المسموح به في هذه البيئة، وتشغيل Gradle بعد توفير Runtime تعذر لأن `gradlew` يحتاج تنزيل Gradle 8.5 من `services.gradle.org`، وهو خارج قائمة المضيفين المتاحة. لذلك لم أقدّم APK سابقاً أو من commit مختلف على أنه ناتج هذه التغييرات، ولا أدّعي نجاح Gradle/JUnit/Robolectric/Lint/R8 أو تحقق جهاز. يلزم توفر JDK 17 كامل وAndroid SDK كامل وإتاحة تنزيل Gradle ومكتبات البناء ثم تنفيذ:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :feature:player:testDebugUnitTest :core:network:test :core:lifecycle:test --no-daemon --console=plain
```

أضفت في المشروع `tools/bootstrap-android-toolchain.sh` لتثبيت JDK/SDK/Gradle داخل `.build-tools/` المحلية (المستبعدة من Git)، و`tools/build-final-debug-apk.sh` لبناء APK وتشغيل اختبارات المالكين ثم وضع APK جديد في `deliverables/`. يمكن تشغيلهما بعد إتاحة روابط التنزيل المطلوبة. إذا ظهر فشل بناء/اختبار بعد توفر البيئة، يجب إصلاحه قبل وصف APK بأنه نهائي.
