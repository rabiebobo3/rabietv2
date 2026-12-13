# RabieTV2 191 — خط الأساس لإعادة الهندسة R5

تاريخ التدقيق: 2026-12-11  
المصدر: `RabieTV2-191-r4.1-comprehensive-architecture-refactor.zip` كما استُخرج في جلسة العمل الحالية.

## 1. حدود هذا التسليم

هذه هي الدفعة الأولى: تثبيت خط أساس قابل لإعادة التشغيل قبل تعديل حدود الميزات. لم تُنقل أصناف إنتاجية ولم تتغير أسماء الحزم أو مفاتيح التخزين أو إعدادات التطبيق في هذه الدفعة. السبب هو أن النقل قبل رسم الاعتماديات الفعلية قد يكسر Android Manifest أو الاستدعاءات القديمة أو تسلسل البيانات.

## 2. الجرد القابل لإعادة التشغيل

الأداة: `python3 tools/r5_architecture_inventory.py`

نتيجة المصدر الحالي:

- ملفات Kotlin/Java في `app/src/main/java/com/rabie/tv2`: 254.
- ملفات ضمن الحزمة الأساسية `com.rabie.tv2`: 212.
- ملفات موزعة على حزم فرعية: 42.
- `MainScreenComposition191.kt`: 196 سطراً.
- خصائص Binding الكسولة في Composition: 54.
- مراجع Providers في Composition: 54.
- وحدات Gradle الحالية: `:app`, `:data`, `:domain`.

توزيع ملفات app حسب المجلد الأعلى:

| المجلد | العدد |
|---|---:|
| presentation | 71 |
| main | 38 |
| core | 24 |
| playback | 23 |
| dlna | 21 |
| sources | 19 |
| cast | 10 |
| home | 9 |
| catalogue | 9 |
| offline | 8 |
| login | 6 |
| application | 4 |
| guide | 3 |
| updates | 3 |
| library | 2 |
| castproxy | 2 |
| compat | 2 |

## 3. تفسير الحزم

وجود 212 ملفاً في `com.rabie.tv2` رغم وجودها في مجلدات ميزات مختلفة لا يعني وحده أن البناء معطوب؛ Kotlin يسمح بأن يختلف مسار الملف عن تصريح package. لكنه يعني أن تلك الملفات لا تحصل على عزل الحزم المتوقع، وأن فحص الاعتماديات عبر imports وحدها لا يرى كثيراً من الروابط بين الأصناف الموجودة في الحزمة نفسها.

لذلك لا تُجرى إعادة تسمية جماعية. يلزم ترحيل كل مجموعة مع فحص Manifest وReflection وGson/serialization وR8 والمراجع ومفاتيح التخزين، ثم تشغيل الاختبارات ذات الصلة.

## 4. نتائج أدوات التحقق الموجودة

نجحت في هذه الجلسة الأدوات الثابتة التالية:

- `tools/audit_project.py`: `PROJECT_ORGANIZATION_PASS`، 518 ملف إنتاج/مورد مسجلاً.
- `tools/measure_main_activity.py`: خاصية مفوضة واحدة، صفر `lateinit`، 12 دالة عضو.
- `verify_cast_feature_session191.py`: 3 checks.
- `verify_cast_proxy_owner191.py`: PASS.
- `verify_catalogue_feature_session191.py`: 6 checks.
- `verify_dlna_feature_session191.py`: 4 checks.
- `verify_dlna_service_owner191.py`: PASS.
- `verify_playback_feature_session191.py`: 4 checks.
- `verify_playback_player_owner191.py`: 9 checks.
- `verify_playback_surface_owner191.py`: 6 checks.
- `verify_source_feature_session191.py`: 6 checks.

هذه اختبارات/حراس ثابتة محددة، وليست بديلاً عن Gradle compilation أو اختبارات Android.

## 5. تحذير حول قياس الاقتران

الأداة القديمة `tools/feature_coupling.py` أعادت صفراً من الامتدادات وأزواج الاقتران في هذه الشجرة. لا يُفسر ذلك على أنه انعدام الاقتران: الأداة تعتمد على مطابقة أسماء امتدادات MainActivity، ولا تحل مراجع Kotlin ولا تفحص كل استدعاءات الأصناف ضمن الحزمة المشتركة. لذلك يجب عدم استخدامها وحدها لقبول استقلال الميزات.

## 6. عائق البناء في بيئة التدقيق

تم تشغيل `bash ./gradlew :domain:tasks --all --no-daemon`. لم يبدأ Gradle؛ تعذر حل DNS للمضيف `services.gradle.org` أثناء تنزيل Gradle 8.5 (`UnknownHostException`). لذلك لا توجد نتيجة بناء أو JUnit أو Robolectric أو Lint أو Release/R8 أو APK من هذه الجلسة.

## 7. ترتيب الدفعات التالية

1. بناء خريطة اعتماد رمزية على مستوى Kotlin، بما في ذلك الاستدعاءات ضمن الحزمة الأساسية، مع استثناءات توافق موثقة.
2. فصل عقود `MainScreenComposition191` حسب الميزة دون تغيير السلوك.
3. تحويل أول مجموعة من استدعاءات main↔sources إلى Ports/Use Cases واختبارات عقد.
4. إكمال استقلال Sources (M3U/Xtream/Stalker) مع الحفاظ على ملكية الجلسات الحالية.
5. متابعة Playback وCatalogue وCast/DLNA بعد تثبيت اختبارات الانحدار.
6. ترحيل أسماء الحزم/Gradle modules تدريجياً فقط عندما تكون حدود الكود مثبتة.

## 8. ثوابت لا تتغير في إعادة الهندسة

`applicationId/package = com.rabie.tv2`، و`versionCode = 191`، وشهادة التوقيع، ومفاتيح التخزين وإعدادات المستخدم، وDLNA وCast، وسلوك الهاتف وAndroid TV. لا OTA ولا نشر عام ضمن هذا العمل.
