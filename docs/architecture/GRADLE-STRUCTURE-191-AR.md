# تنظيم هيكلة RabieTV2 — إصدار 191

## البنية التنفيذية

- `app/`: موديول Android النهائي، نقطة الدخول، ربط الميزات، Manifest وموارد Android وR8.
- `domain/`: موديول Kotlin/JVM لقواعد العمل والسياسات والنماذج المستقلة عن Android.
- `data/`: موديول Android Library لمصادر البيانات والشبكة والتخزين ومحولات المزودين؛ يعتمد على `domain` فقط.
- `app/src/main/java/com/rabie/tv2/`: مناطق الملكية داخل التطبيق: `application`, `core`, `features`, `presentation`, `castproxy`.
- `tools/` و`docs/`: التحقق الآلي والتوثيق وسجلات النقل.

## ربط Gradle

الموديولات الفعلية المضمنة في `settings.gradle` هي `:app`, `:data`, `:domain`. ملفات البناء موجودة في جذر كل موديول، مع `build.gradle` رئيسي لتعريف إصدارات الإضافات. تم ربط ملفات المصدر والموارد بمسارات Gradle القياسية، مع الاحتفاظ بتصريحات الحزم الحالية دون إعادة تسمية الأصناف.

اتجاه الاعتماد المعتمد: `app → data → domain`، ويستهلك `app` أيضاً `domain` مباشرة. لا يوجد اعتماد `data → app`، ولا اعتماد `domain` على Android أو Data.

## الاختبارات

- اختبارات Domain المستقلة: `tests/unit/domain/kotlin` و`tests/unit/domain/java`.
- اختبارات Android والتكامل والواجهات: `tests/unit/app/java`.
- نُقلت 241 حالة اختبار مع الحفاظ على محتواها وبصماتها؛ 101 إلى Domain و140 إلى App. خريطة النقل الكاملة: `docs/generated/TEST-MIGRATION.tsv`، وخريطة Domain: `docs/generated/DOMAIN-TEST-MIGRATION.tsv`.

## ثوابت الهوية

- `applicationId` و`namespace`: `com.rabie.tv2`.
- `versionCode`: `191`.
- `versionName`: `10.9-mac148-complete-191`.
- `minSdk`: 23، `targetSdk`: 34، `compileSdk`: 34.
- Java/Kotlin target: 17.

## حدود مهمة

`core` و`features` و`playback` مناطق ملكية package داخل `:app` حالياً، وليست جميعها Gradle modules مستقلة. لم يتم اختلاق موديولات فارغة أو نقل ملفات مع إبقاء الاعتماديات غير صحيحة. يجب فصل أي منطقة إلى موديول مستقل فقط بعد إزالة اعتمادياتها الخارجية وتحديد عقودها بوضوح.

## نتائج التحقق

- `tools/audit_project.py`: فهرسة 598 ملف إنتاج/مورد بنجاح.
- `tools/r5_feature_dependency_graph.py`: تحليل 472 ملف إنتاج و532 رمزاً و92 علاقة، دون علاقات مبهمة.
- `tools/verify_batch_checkpoint191.sh`: مجموعة حراس الملكية والحدود والتشغيل والمصادر وStalker وXtream وCast وDLNA وSettings وDownloads نجحت.
- تم تجميع Domain إنتاجياً باستخدام `kotlinc` و`javac` على JVM 17؛ نجح إنشاء `domain.jar`.
- تعذر تشغيل Gradle Wrapper بسبب عدم الوصول إلى `services.gradle.org` (فشل DNS). لذلك لم يُثبت بعد بناء Android أو تشغيل JUnit/Robolectric عبر Gradle أو Lint/R8 أو توقيع APK أو اختبار جهاز.

لم تُضمّن شهادة التوقيع أو أسرار الخدمات. يتطلب بناء Release شهادة الإنتاج الأصلية من المستخدم.
