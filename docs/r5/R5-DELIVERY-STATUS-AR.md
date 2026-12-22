# RabieTV2 191 — حالة تسليم R5 الموحّدة

## هوية المصدر

- الأساس: `RabieTV2-191-r4.1-comprehensive-architecture-refactor.zip`.
- `applicationId`: `com.rabie.tv2`.
- `versionCode`: `191`.
- `versionName`: `10.9-mac148-complete-191`.
- لم تُغيّر مفاتيح التخزين أو معرّف التطبيق في دفعات R5 المسجلة.

## التغييرات المدمجة في شجرة المصدر الحالية

1. نقل 54 Binding contract إلى حزم الميزات المالكة لها.
2. نقل Composition Root إلى `application/composition/main`.
3. فصل سياسات Playback الخالصة عن Android ووضعها في Domain.
4. إضافة منافذ Playback/Nova/Recovery واستخدامها بدلاً من أصناف التنفيذ الملموسة عبر حدود الميزات.
5. إزالة اعتماد Catalogue المباشر على محولات Data الخاصة بالترتيب والكاش وحقن عقود Domain.
6. إضافة عقد Domain لقراءة ردود Catalogue ونقل إنشاء محول Data إلى Composition Root.
7. إضافة عقد تنزيل M3U قابل للإلغاء وحقن محول HTTP من Composition Root.
8. إضافة حراس ملكية/حدود واختبارات مصدر ثابتة للميزات والموارد.

## التحقق المنفذ في بيئة هذه الحزمة

- `tools/audit_project.py`: PASS، 523 ملف إنتاج/مورد ضمن الجرد.
- حراس ملكية Sources وCatalogue وPlayback وCast وDLNA: PASS.
- حارس Playback feature ports: PASS.
- حارس M3U/Data boundary: PASS.
- حارس Catalogue/Data boundary: PASS.
- تجميع ملفات Kotlin في Domain باستخدام `kotlinc 1.9.0` وJVM 17: PASS، مع تحذيرات nullability/deprecation قديمة.
- تحليل الاعتماديات المعجمي: 389 ملف مصدر، 438 نوعاً، 90 حافة عابرة للمالكين. هذا التحليل تقريبي وليس تحليلاً مترجمياً.

يمكن إعادة تنفيذ فحوص المصدر وتجميع Domain عبر:

```bash
bash tools/verify_r5_integrated_source.sh
```

## نواقص تمنع وصفها بإعادة هندسة نهائية مكتملة

1. ما زالت `features/sources/xtream` تستخدم محولات Data مباشرة، ومنها `XtreamSource191` و`XtreamCatalogueContent191` و`XtreamCatalogueParser` و`XtreamEpisodeParser`.
2. ما زالت أجزاء من Stalker في `features/sources/stalker` تستدعي مستودعات ومحولات Data مباشرة، بما فيها النقل وفك الردود والكتالوج والحلقات والصفحات.
3. ما زالت هناك حواف اعتماد بين ميزات مختلفة، منها Main/Sources/Catalogue/Home/Guide وPlayback/Cast، كما يعرضها الرسم المعجمي. بعضها قد يكون تجميعاً مقصوداً، وبعضها يحتاج Port أو Event واضحاً.
4. توحيد جميع حزم Kotlin مع مساراتها لم يكتمل، ولا يجوز اعتباره منجزاً.
5. لم يثبت بعد تجميع التطبيق Android الكامل أو تشغيل اختبارات Gradle/Robolectric أو Android Lint أو Release/R8 أو إنتاج APK.
6. لم تُنفذ اختبارات جهاز فعلية للهاتف وAndroid TV في هذه البيئة.

## سبب تعذر التحقق الكامل

محاولة `./gradlew --version --no-daemon` فشلت قبل بدء Gradle لأن `services.gradle.org` لم يُحل عبر DNS (`UnknownHostException`). لا توجد Android SDK مضبوطة في بيئة التنفيذ. لذلك لا يوجد دليل على نجاح Android build أو Release/R8 أو APK.

## حكم التسليم

هذه شجرة مصدر متكاملة تجمع تعديلات R5 المنفذة فوق r4.1، لكنها **ليست إصداراً نهائياً مقبولاً لإعادة هندسة شاملة مكتملة**. لا يجوز وصفها بأنها مكتملة أو جاهزة للنشر قبل معالجة حدود Xtream وStalker والاعتماديات المتبقية، ثم نجاح مجموعة تحقق Gradle/Android والجهاز.

لا تغيّر هذه الحزمة شهادة التوقيع أو توفر مفتاح التوقيع الأصلي؛ يجب استخدام نفس مفتاح التوقيع الأصلي في بيئة البناء الآمنة.

## دفعة متابعة مصدرية إضافية

أضيفت دفعة `R5-BATCH5-XTREAM-PORT-SPLIT-AR.md` بعد التسليم السابق:
- تقسيم Xtream إلى Request/Catalogue/Episode ports واستخدام كل منفذ في موضعه.
- إبقاء العقد التجميعي للتوافق عند composition boundary فقط.
- توثيق مراجعة ملكية Player وربط Surface وتنسيق Failover دون تغيير سلوكها.

هذه الدفعة لم تُبنَ ولم تُختبر بواسطة Gradle عند تسجيلها. تحديث متابعة لاحق: نقلت متابعة 140 تنفيذ الوصول إلى Data خلف `CancellableTextRequestTransport`، وأزالت `org.json` وVolley من عقود/تنفيذ Stalker feature عبر `StalkerPayload191`، مع إبقاء المحللات في Data. كما نقلت عقد Portal المشترك إلى Domain. لا يغطي نجاح CI السابق هذه التغييرات الجديدة؛ يلزم تشغيل CI جديد بعد الدفع. تبقى حواف composition والتكامل الفعلي مع مستقبلات Cast/DLNA قيد المراجعة/القبول.
