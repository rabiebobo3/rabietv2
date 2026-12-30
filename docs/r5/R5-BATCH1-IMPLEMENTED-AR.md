# RabieTV2 191 — تنفيذ R5 / الدفعة المعمارية الأولى

## ما تغير فعلياً

تم نقل عقود Binding وعددها 54 من مجلد مشترك `app/src/main/java/com/rabie/tv2/presentation/bindings` إلى مجلدات `binding` داخل الميزات المالكة لها، مع تغيير package declarations إلى أسماء حزم تعكس المالك الحقيقي.

| الميزة | عدد العقود المنقولة |
|---|---:|
| main | 11 |
| playback | 14 |
| sources | 15 |
| catalogue | 7 |
| dlna | 3 |
| cast | 1 |
| library | 2 |
| offline | 1 |
| **الإجمالي** | **54** |

تم الحفاظ على أسماء الأصناف والواجهات، أسماء الدوال، أنواع المعاملات، مسؤوليات Actions، وتنفيذ الـ providers. أضيفت imports صريحة في ملفات الاستهلاك بدلاً من الاعتماد على أن العقود كانت في الحزمة نفسها.

كما نُقلت ملاك موارد التشغيل `MainNovaSession191` و`MainRecoverySession191` و`MainPlaybackResources191` معاً إلى `features/playback/session`، و`MainUiTasks191` إلى `core/ui/tasks`، و`MainViewBindings191` إلى `presentation/screen`.

ونُقل جذر التركيب وأربعة ملفات graph/helpers من `features/main/composition` إلى `application/composition/main`، وأصبحت حزمته `com.rabie.tv2.di.composition.main`. صار `MainActivity` يعتمد عليه من خلال import صريح، وأصبح موضع Composition Root يعكس دوره كتجميع للتطبيق لا كتنفيذ تابع لميزة Main.

كما نُقلت سياسات `LiveRecovery151` و`LiveFailureBudget136` إلى `domain/playback` لأنها منطق تشغيل مستقل لا يحتاج Android، ونُقلت اختبارات هاتين السياستين إلى `tests/unit/domain`. أصبحت `MainRecoverySession191` تعتمد على سياسات Domain مباشرة. بقيت أسماء الأصناف وسلوك السياسات كما هي.

## لماذا هذا تغيير معماري؟

العقود لم تعد موضوعة كلها تحت `presentation` رغم أن أصحابها الفعليون هم ميزات مختلفة. أصبح كل عقد في حزمة ميزة محددة، وأصبحت العلاقة بين كود الميزة وعقده مرئية في package/import structure. لم يتغير سلوك التطبيق المقصود.

هذا لا يجعل الميزات مستقلة بالكامل بعد؛ فبعض العقود ما زالت تعتمد على أنواع توافق قديمة في `com.rabie.tv2`، كما أن Composition Root يربط عدة ميزات عمداً. الدفعات التالية ستعالج هذه الاعتماديات عبر Ports وUse Cases، لا بإخفائها وراء wildcard imports.

## حراس واختبارات تم تحديثها

- `gradle/architecture-boundaries.gradle`: يتحقق الآن من وجود 54 عقداً داخل `features/*/binding` ومن تطابق package مع مجلد الميزة.
- `tests/architecture/app/java/com/rabie/tv2/FeatureBoundaries191Test.java`: يبحث عن العقود في مواقعها الجديدة ويثبت أن كل عقد يملك Actions صريحة ولا يعتمد على Activity أو Composition Root أو عقد Binding آخر.
- `tools/verify_playback_surface_owner191.py` و`tools/verify_playback_player_owner191.py`: تم تحديث مسارات العقود ومالك جلسة Nova.
- `tools/verify_feature_binding_ownership_r5.py`: يثبت عدد العقود وحزمها وملكيتها وعدم اعتمادها على Composition أو Binding آخر.
- `tools/r5_feature_dependency_graph.py`: يولد خريطة رمزية تقريبية على مستوى ملفات المصدر؛ بعد النقل اختفت حواف `feature:sources → feature:main` و`feature:playback → feature:main` في هذا التحليل، وأصبحت روابط التجميع من `application` إلى الميزات المالكة. لا يعد ذلك إثباتاً مترجمياً نهائياً.
- `tools/audit_project.py`: أعيد توليد `docs/generated/PROJECT-FILES.tsv` بعد النقل.

## التحقق المنفذ

- جرد ملفات الإنتاج: 519 ملفاً/مورداً، PASS.
- فحص استيراد عقود Binding: 108 تعريفات class/interface، صفر imports مفقودة.
- اختبارات Java بنيوية مستقلة شُغلت مباشرة باستخدام JUnit-compatible local runner: 8 اختبارات PASS (3 FeatureBoundaries و5 ScreenOwnershipCompletion).
- حراس ملكية Sources وCatalogue وPlayback وCast وDLNA: PASS.
- حارس ملكية Player وSurface: PASS بعد تحديث مسار العقد.
- MainActivity: ما زالت 12 دالة عضو، ولا توجد خصائص `lateinit`.

## حدود التحقق

لم يتم تشغيل Gradle/JUnit/Robolectric/Android Lint/Release في هذه الدفعة. لا يوجد Android SDK مضبوط في بيئة التنفيذ، ولا توجد توزيعة Gradle 8.5 محلية؛ محاولة Gradle أعادت `UnknownHostException: services.gradle.org`. لذلك تعد نتائج Python source guards والتحقق البنيوي فقط، ولا تثبت نجاح تجميع Kotlin/Java أو APK.

## الخطوة المعمارية التالية

استكمال تحويل اعتماد `features/main` أحادي الاتجاه إلى Ports/Use Cases، وتقليل الاعتماد على `MainViewBindings191` وموارد الشاشة العامة، ثم فصل تنفيذ البروتوكولات والخدمات إلى package-owned services/use cases مع اختبارات عقد وانحدار قبل حذف أي توافق قديم.
