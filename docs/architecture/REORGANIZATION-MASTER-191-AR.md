# خطة الهيكلة المعتمدة والتسليم الشامل — RabieTV2 / 191

## 1. نطاق هذه النسخة

هذه الوثيقة هي المرجع التنفيذي لتنظيم المصدر المرفوع `Rabie23-Architecture-Source.zip` وإعادة تثبيت هوية خط RabieTV2 191. احتُفظ بمنطق الميزات وواجهات Android وبيانات المستخدم وبنية الطلبات الحالية؛ لا تُجرى إعادة تسمية جماعية للأصناف أو مفاتيح التخزين لمجرد تحسين شكل المجلدات.

الهوية المعتمدة في شجرة التسليم:

| الخاصية | القيمة |
|---|---|
| `namespace` | `com.rabie.tv2` |
| `applicationId` | `com.rabie.tv2` |
| `versionCode` | `191` |
| `versionName` | `10.9-mac148-complete-191` |
| `minSdk` | `23` |
| `targetSdk` | `34` |
| Media3 | `1.2.1` |

كان الأرشيف الوارد فرع استعادة تجريبياً يعلن `com.rabie.tv2.compare23` في إعداد التطبيق، بينما README وقالب Firebase وعقود خط RabieTV2 تعلن `com.rabie.tv2`. صُحّح `applicationId` إلى الهوية المعتمدة، وعُدّل حارس الحزم حتى لا يسمح بإرجاع المعرّف التجريبي. هذا تصحيح لهوية البناء، وليس ترحيلاً لبيانات تطبيق مثبت أو دليلاً على تطابق شهادة التوقيع.

## 2. طبقات Gradle واتجاه الاعتماد

```text
                 :app
        /           |            \
       v            v             v
     :domain      :data       Android UI/SDK
                    |
                    v
                 :domain
```

| الوحدة | الملكية | المسموح | الممنوع |
|---|---|---|---|
| `domain` | سياسات، نماذج، تنسيق الطلبات، ملكية الجلسات، عقود التخزين والتشغيل | Kotlin/JDK وعقود مستقلة عن المنصة | Android، Firebase، Volley، Gson، Data، UI، Playback SDK |
| `data` | HTTP، Volley، Gson، SharedPreferences، تحويل الاستجابات ومستودعات التخزين | Domain + مكتبات/واجهات المنصة اللازمة للمحوّلات | استيراد App أو Features أو MainActivity أو Playback UI أو Firebase |
| `app` | Composition Root، ميزات Android، الشاشات، دورة الحياة وربط المنفذات | Domain وData وAndroid SDK | تسريب تفاصيل Activity إلى Domain/Data |

لا تُحوّل كل ميزة إلى Gradle module منفصل في هذه الدفعة؛ الرسم الحالي يحتوي روابط بين الميزات لا تزال تحتاج Ports/Events واختبارات قبل أن يصبح فصلها إلى وحدات مستقلة آمناً. إنشاء موديولات مستقلة الآن سيحوّل الاقتران البرمجي إلى اعتماد Gradle صلب ولن يحل السبب.

## 3. توزيع الملكية داخل App

| المسار | المسؤولية الوحيدة |
|---|---|
| `application/` | جذر تركيب التطبيق، Crash handling، Firebase service entry points |
| `application/composition/main/` | إنشاء جلسات الميزات، ربط Data adapters، تركيب رسم الشاشة الرئيسية |
| `core/` | أدوات مشتركة غير مملوكة لميزة: diagnostics، concurrency، storage access contracts، navigation utilities |
| `features/main/` | نقطة دخول MainActivity، دورة حياة الشاشة، التنقل، اختصارات الريموت، واجهة الشاشة |
| `features/sources/` | مصدر المحتوى: `m3u/` و`xtream/` و`stalker/` و`servers/` و`session/` |
| `features/catalogue/` | حالة الفهرس، عرض الصفحات، البحث والتحديث وترتيب النتائج |
| `features/playback/` | أوامر التشغيل، Media3 adapter، استعادة التشغيل، heartbeat وwatchdog |
| `features/cast/` | Cast session، handoff، proxy وواجهة التحكم |
| `features/dlna/` | SSDP discovery، SOAP control، media relay وmovie relay |
| `features/offline/` | قائمة التحميلات وتشغيل المحتوى المحلي |
| `features/library/` | المفضلة وسجل المشاهدة وربط المكتبة الشخصية |
| `features/home/` | الصفحة الرئيسية وعروضها وخلفياتها |
| `features/login/` | مصادقة الدخول والاشتراك |
| `features/guide/` | دليل البرامج والصلاة |
| `features/updates/` | فحص/تقديم التحديثات |
| `presentation/` | محولات العرض المشتركة وحالات Presentation العامة، لا قواعد الأعمال |
| `compat/` | واجهات توافق صغيرة للمستدعين التاريخيين فقط |
| `castproxy/` | مكونات نقل Cast منخفضة المستوى المستعملة من ميزة Cast/DLNA |

## 4. قواعد الملكية والتفاعل بين الميزات

1. `MainActivity` مدخل منصة، وليس مستودعاً لقواعد الأعمال أو مالكاً للاعب أو الجلسات.
2. `application/composition` هو جذر الربط المعتمد للـadapters الجديدة. توجد تسعة ملفات legacy خارج هذا الجذر ما زالت تشير مباشرةً إلى Data؛ لا تُعدّ هذه الملفات فصلاً مكتملاً، وهي مدرجة بالاسم في الحارس أدناه حتى تُرحّل تدريجياً إلى Ports.
3. `features/sources/{m3u,xtream,stalker}` لا تستورد `data` مباشرة؛ تستعمل عقود/Ports، وتبقى مواءمة Volley وفك البيانات داخل Data أو Composition adapters. الحارس يمنع عودة هذا الاعتماد.
4. Catalogue لا يستورد مستودعات Data مباشرة؛ يعتمد على عقود Domain.
5. وصول الميزات الأخرى إلى موارد Playback يمر من عقود `core/playback`، ولا يجوز الرجوع إلى أصناف مالك الجلسة الداخلية.
6. `PlaybackPlayerOwner191` يملك مرجع اللاعب، و`SurfaceCoordinator191` يملك ربط الأسطح؛ لا يُنشأ ExoPlayer ثانٍ عند الانتقال بين Mini Player وFull Player.
7. كل طلب مصدر محكوم بملكية generation/request lease وإلغاء فعلي بقدر ما يدعمه الناقل؛ لا تستقبل الشاشة callback متقادماً بعد تبديل المصدر.
8. كل جلسة شاشة تغلق مواردها مرة واحدة عند نهاية دورة حياتها: Sources وCatalogue وPlayback وCast وDLNA.
9. أي نقل package يجب أن يراجع Manifest، Reflection، Gson/serialization، R8، أسماء الخدمات والـproviders، ومفاتيح التخزين قبل قبوله.
10. أي ترحيل Settings يتم بمفتاح/namespace/type/default منفصل، ولا يُمسح أو يعاد تشكيل ملف تفضيلات كامل.

## 5. ما هو منفذ فعلياً في شجرة المصدر

- فصل Gradle إلى `app` و`data` و`domain` مع اتجاه `app → data → domain` و`app → domain`.
- جذر تركيب Main مفصول إلى 22 ملف Kotlin في `application/composition/main` بدلاً من عقدة Composition واحدة ضخمة.
- 54 عقد Binding موزعة في حزم الميزات، مع جرد صريح للعمليات المنقولة.
- جلسات مستقلة ومربوطة بدورة الحياة لمجالات Sources وCatalogue وPlayback وCast وDLNA.
- سياسات Playback وSurface وSource request ownership موجودة في Domain.
- M3U وXtream وStalker مفصولة كمسارات ملكية، مع adapters مركبة من جذر التركيب.
- Data وDomain لهما حراس Gradle موجودة؛ أضيف حارس إضافي يمنع رجوع Data مباشرة إلى مسارات بروتوكولات المصادر، وحارس Python يسجل الاستثناءات التسعة القديمة خارج Composition بدقة بدلاً من اعتبارها مفصولة.
- تصحيح `applicationId` وحارس يمنع عودة `.compare23`.
- CI يستعمل إعداد Firebase المثال فقط لتجميع اختبارات البناء عندما لا يوجد secret؛ لا ينتج هذا اتصال Firebase صالحاً أو بيانات تشغيل إنتاجية.

## 6. الجرد الحالي

يتم توليد جرد ملفات الإنتاج والموارد بواسطة `python3 tools/audit_project.py` في `docs/generated/PROJECT-FILES.tsv`.

يتم توليد خريطة رموز المزايا بواسطة `python3 tools/r5_feature_dependency_graph.py` في `docs/generated/R5-FEATURE-DEPENDENCY-GRAPH.*`.

هذه الخريطة تحليل مصدري/معجمي وليست تحليل bytecode أو graph وقت تشغيل. وجود حافة لا يعني بالضرورة اعتماداً خاطئاً؛ لكن لا يجوز إعلان الاستقلال الكامل عند استمرار روابط بين الميزات.

## 7. ما لا يجوز إعلانه مكتملاً

- إزالة كل روابط Main/Sources/Playback/Catalogue المتبقية؛ بعض عقود ربط الشاشة ما زالت تجمع state من أكثر من ميزة.
- ترحيل إشارات Data المباشرة التسعة خارج جذر التركيب إلى منافذ واضحة: `compat/catalogue/CatalogueStringRequest135.java`، `core/network/BoundedHurlStack135.java`، `core/storage/ScreenPreferences191.kt`، `core/storage/SettingsFeatureAccess191.kt`، `core/ui/ScreenRecordUtilities191.kt`، `features/home/HomeChrome191.kt`، `features/playback/player/NovaSourceAdapter191.kt`، `features/playback/session/MainNovaSession191.kt`، و`presentation/catalogue/StalkerScreenState191.kt`. هذه قائمة دين تقني صريحة وليست اعتماداً مسموحاً للتوسع.
- استقلال كل ميزة كـGradle module؛ لم يثبت بعد graph خالٍ من الاعتماد المتبادل.
- اكتمال ترحيل كل إعدادات المستخدم إلى Settings repository؛ يجب إنهاء بقية المفاتيح القديمة واختبار namespace/type/default لكل واحد.
- اختبار Cast وDLNA على مستقبل حقيقي، واختبارات SOAP/SSDP على شبكة فعلية.
- نجاح Android compile وRobolectric وLint وR8/Release وAPK؛ لا يُستنتج هذا من حراس Python أو Kotlin.
- تحديث التطبيق المثبت بنفس الشهادة؛ مفتاح التوقيع الإنتاجي الأصلي غير موجود في الأرشيف.

## 8. متطلبات تحقق خارجي قبل أي APK إنتاجي

- توفير Android SDK 34 وBuild Tools 34.0.0 وGradle 8.2.2/JDK 17 متوافقاً (بحسب إعدادات AGP/Gradle المعلنة في المشروع).
- توفير `app/google-services.json` الحقيقي المسجل للحزمة `com.rabie.tv2`.
- توفير الشهادة الأصلية وكلمات مرورها خارج المستودع عبر متغيرات `RABIE_KEYSTORE` و`RABIE_STORE_PASSWORD` و`RABIE_KEY_ALIAS` و`RABIE_KEY_PASSWORD`.
- تشغيل Domain/Data/App tests وRobolectric، ثم Lint Debug/Release، ثم Release/R8.
- التحقق من شهادة APK الناتج مقابل شهادة التطبيق المثبت قبل تحديثه.
- اختبار الهاتف وAndroid TV: الريموت والتركيز، Mini/Full Player بنفس اللاعب، التبديل بين المصادر، Failover/Recovery، Cast وDLNA، التخزين والتحميلات.

لا ينفذ هذا المستودع نشر OTA أو إصداراً عاماً.
