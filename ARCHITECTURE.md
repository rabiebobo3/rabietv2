# RabieTV2 — خريطة الهيكلة الحالية

> **الحالة:** آخر تحقق CI على `0113dbb` (run `53056229116`) نجح في Debug، اختبارات الوحدة المحددة، Release/R8 وAndroid Lint. هذا لا يعني اكتمال الهيكلة الشاملة أو تحقق الجهاز/توقيع الإنتاج؛ فجوات MVVM/StateFlow وSettings ownership والمراجعة الكاملة لحدود Repository موثقة في [مراجعة الاكتمال](ARCHITECTURE-COMPLETION-STATUS-191.md). سجل حدود المصدر الحالي: 23 وحدة Gradle/54 اعتمادًا مباشرًا/0 دورات/0 حواف إنتاج ممنوعة. الجرد التفصيلي والحدود في [حالة الهيكلة الحالية](docs/architecture/STRUCTURE-4-CURRENT-STATUS-AR.md).

هذا الملف هو نقطة البداية لفهم الشجرة الحالية؛ التقارير التاريخية محفوظة في `docs/history/` ولا تُستخدم لتمثيل أرقام الوحدات الحالية.

## كيف تسير الاعتمادات

```text
Android host (:app)
  ├── feature modules (screen/session/policy owners)
  ├── core modules (Android/shared capabilities)
  ├── playback (Media3 owners/adapters)
  ├── data (Firebase, HTTP, persistence adapters)
  └── domain (platform-neutral contracts and policy)

feature modules ──> domain / core capabilities (inward only)
data ──> domain + core:network
core ──> domain
```

الرسم الحالي يسجل **23 وحدة Gradle، 54 اعتماد مشروع مباشر، صفر دورات، وصفر حواف إنتاجية محظورة**. هذه نتيجة تحليل تصريحات Gradle، وليست رسم اعتماديات محلولاً من تجميع Android.

## الوحدات ومن يملك ماذا

| الوحدة | الملكية المقصودة |
|---|---|
| `:app` | Activities وServices وManifest وموارد التطبيق وAndroid entrypoints وApp composition وموائمات المضيف التي تحتاج إلى Activity/View أو تربط ميزة بميزة. ليس كل ما في `app/features` قابلاً للنقل إلى مكتبة مستقلة. |
| `:domain` | نماذج وسياسات وعقود JVM مستقلة عن Android: مصادر المحتوى، الكتالوج، التشغيل، الحساب، البحث، المكتبة، الإعدادات وغيرها. |
| `:data` | تنفيذات التخزين والشبكة ومحوّلات Firebase/HTTP وواجهات Domain repository. يُنشئها App composition؛ لا تستوردها الميزات مباشرة. |
| `:core` | مرافق وعقود Android مشتركة وإعدادات شاشة. |
| `:core:network` | عقد/مرافق شبكة منخفضة المستوى تستخدمها Data. |
| `:core:lifecycle` | مضيفات Android ودعم دورة الحياة المشترك. |
| `:core:screen-state` | حالة عرض مشتركة مستقلة عن شاشات التطبيق. |
| `:playback` | مشغلات Media3 ومكوّنات تشغيل مشتركة بين شاشات/سيناريوهات التشغيل. |
| `:feature:cast` | جلسة Cast وعقدها وموائم SDK الخاص بها. Activity/service bridge النهائي يبقى عند App. |
| `:feature:catalogue` | حالة الكتالوج وسياسة العرض/التحديث المستقلة عن Android. |
| `:feature:dlna` | بروتوكول DLNA والـrelay والتحكم وملكية الجلسات؛ ربط واجهات المضيف في App. |
| `:feature:downloads` | دورة تنزيل المحتوى وواجهات DownloadManager المحايدة عن Activity؛ إطلاق Activity يتم عبر callback من App. |
| `:feature:favorites` | وصول المكتبة الشخصية وتكاملها مع Home picks. |
| `:feature:guide` | سياسات/منطق Guide والصلاة. |
| `:feature:history` | جلسة سجل المشاهدة لكل شاشة. |
| `:feature:home` | عقود Home وواجهاتها التي يمكن امتلاكها دون نقل Activity المضيف. |
| `:feature:live`, `:feature:movies`, `:feature:series` | سياسات وتدفقات مستقلة لأنواع الكتالوج ذات الصلة. |
| `:feature:login` | منطق/حالة الدخول وواجهات Login التي لا تحتاج امتلاك Activity المضيف. |
| `:feature:playback` | جلسة التشغيل لكل شاشة وعقد `PlaybackSourceRuntimeAccess191`؛ يستخدم `:playback` للمكونات المشتركة ويمرر App موارد Volley من دون كشف Sources implementation. |
| `:feature:search` | منسق/سياسة البحث. |
| `:feature:sources` | جلسة Sources لكل شاشة، طوابير/موارد الطلب، بروتوكولات Stalker وXtream وM3U، وعقود نقل المصادر بما فيها capability طلبات Catalogue الضيقة. App يحقن adapters/callbacks ويركبها؛ Catalogue لا يعتمد على module Sources مباشرة. |

`SourceFeatureSession191` و`SourceRequests191` و`ServerScreenResources191` تقع الآن في `:feature:sources`. أما عقود مثل `SourceRequestAccess191` وموائمات Volley التي تعبر حدوداً بين الميزات فتُركب عند App composition لتجنب اعتماد الميزات الشقيقة على بعضها.

## شجرة App باختصار

- `app/src/main/AndroidManifest.xml` و`app/tv/res/`: هوية التطبيق ومكوّنات Android والموارد.
- `app/src/main/java/com/rabie/tv2/application/`: Application وخدمات/واجهات تطبيقية.
- `.../application/composition/` و`.../di/composition/`: جذور تركيب الشاشة وبدء التشغيل؛ إنشاء موائمات Data/Volley وربط capabilities.
- `.../features/main/`: مضيف Main وواجهاته وnavigation وlifecycle وscreen bindings.
- `.../features/sources|player|catalogue|.../`: موائمات شاشة App التي تتطلب Android host أو تربط الميزات بالعقود. وجود package للميزة داخل App لا يجعله Gradle module؛ تنفيذات الميزة المستقلة تكون في `feature/<name>/`.
- `app/src/main/java/com/rabie/tv2/` لا يضم كل منطق التطبيق في ملف Activity واحد؛ الواجهات موزعة حسب المسؤولية مع بقاء التوصيل النهائي في App.

## التحقق والبناء

### التحقق الساكن المتاح دون Android toolchain

```bash
python3 tools/audit_project.py
python3 tools/architecture_module_graph191.py
bash tools/verify_r5_integrated_source.sh
```

تأكد أن هذه الفحوص ساكنة: لا تثبت نجاح Kotlin/Java compilation أو JUnit أو سلوك جهاز.

### تحقق Android المطلوب عند توفر بيئة البناء

- JDK 17 وAndroid SDK Platform/Build Tools 34، ثم `local.properties` يشير إلى SDK.
- Debug APK: `./gradlew :app:assembleDebug`
- فحوص المشروع: `./gradlew check`
- Release/R8/Lint واختبارات Android يجب تشغيلها ضمن CI/بيئة كاملة مع أسرار التوقيع المناسبة؛ لا تضع keystore أو كلمات مرور في المستودع.

بيئة التعديل المحلية لا تحتوي JDK/Android SDK، لكن التحقق الفعلي متاح عبر CI: run `53056229116` نجح على commit `0113dbb` في بناء Debug وRelease/R8 واختبارات Gradle التي يحددها workflow وLint. الـAPK artifacts موقعة بمفتاح CI مؤقتة (Debug بحزمة `.ci`، وRelease ليس تحديثًا للإنتاج). لم يُتحقق من شهادة الإنتاج أو التشغيل على جهاز حقيقي. حارس Python `verify_architecture_contracts191.py` ما زال يفشل بشرط Firebase المعروف؛ لم يُغيّر إعداد Firebase. اقرأ [مراجعة الاكتمال](ARCHITECTURE-COMPLETION-STATUS-191.md) قبل اعتبار أي تسليم مكتملًا.

## مراجع الصيانة

- [حالة الهيكلة والأرقام الحالية](docs/architecture/STRUCTURE-4-CURRENT-STATUS-AR.md)
- [جرد الملكية الحالي المولّد](docs/generated/STRUCTURE-4-OWNERSHIP-INVENTORY.md)
- [قائمة ملكية كل ملفات الإنتاج والموارد](docs/generated/PROJECT-FILES.tsv)
- [اعتماديات وحدات Gradle](docs/generated/GRADLE-MODULE-DEPENDENCIES.md)
- [رسم اعتماديات الميزات](docs/generated/R5-FEATURE-DEPENDENCY-GRAPH.md)
- [حدود الملكية والتنظيم](docs/architecture/PROJECT-ORGANIZATION.md)
- [دليل البناء والتوقيع](docs/guides/BUILDING.md)
- [قبول الجهاز الفعلي](docs/guides/DEVICE-ACCEPTANCE-191.md)
