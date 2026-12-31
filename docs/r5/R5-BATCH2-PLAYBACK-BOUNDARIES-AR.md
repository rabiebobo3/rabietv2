# RabieTV2 191 — R5 الدفعة الثانية: حدود Playback بين الميزات

## التغيير المنفذ

أضيفت عقود وصول مشتركة في `core/playback` حتى لا تحتاج الميزات الأخرى إلى معرفة أصناف التنفيذ الداخلية في `features/playback/session`:

- `PlaybackResourcesAccess191`: عقد الوصول إلى القناة الحالية ومشغل Media3 وحالة التشغيل التي تحتاجها الميزات المتعاونة.
- `NovaSessionAccess191`: عقد محدود لعمليات وحالة Nova التي تحتاجها Sources وCast وMain.
- `RecoverySessionAccess191`: عقد محدود لحالة الاسترجاع المشتركة بين Sources وCast وMain.

أصبحت `MainPlaybackResources191` و`MainNovaSession191` و`MainRecoverySession191` تنفذ العقود. بقيت الأصناف الفعلية ومالكوها داخل Playback، ولم تُنقل ملكية المشغل أو جلسات Nova/Recovery إلى الميزات المستهلكة.

تم تحديث عقود Binding في Sources وCast وDLNA وCatalogue وLibrary وMain لتستقبل عقود الوصول بدلاً من أنواع التنفيذ الملموسة. كما نُقلت ثلاثة عقود Binding كانت موضوعة في `features/playback/binding` لكنها تخدم ملفات Main حصراً إلى `features/main/binding`:

- `MainLiveWatch191Scope191`
- `MainSurfaceCoordinator191Scope191`
- `MainSurfaceScope191`

أُبقيت أسماء الأصناف والدوال وسلوك التنفيذ كما هي، وتغيرت أنواع الاعتماديات ومواضع العقود فقط.

## نتيجة تحليل الاعتماديات

أُعيد توليد `docs/generated/R5-FEATURE-DEPENDENCY-GRAPH.csv` وملف Markdown بعد التغيير. انخفض عدد الحواف بين مالكي المصدر من 98 في بداية هذه الدفعة إلى 92 وفق محلل الرموز المعجمي. والأهم أن الحواف التالية اختفت من الرسم:

- `feature:sources → feature:playback`
- `feature:cast → feature:playback`
- `feature:main → feature:playback`

لا تزال هناك اعتماديات أخرى يجب معالجتها، منها `feature:playback → feature:sources` و`feature:playback → feature:cast`، كما أن Catalogue ما زال يعتمد مباشرة على بعض أصناف Data. محلل الرسم تقريبي وليس بديلاً عن تحليل المترجم.

## الحماية

أضيف `tools/verify_playback_feature_ports191.py`، كما أضيف Gradle task باسم `verifyPlaybackFeaturePort191` إلى `gradle/architecture-boundaries.gradle` ليمنع عودة الاعتماد على أصناف Playback الملموسة من خارج ميزة Playback.

أُعيد توليد `docs/generated/PROJECT-FILES.tsv` وأصبح الجرد يسجل 521 ملف إنتاج/مورد.

## التحقق

نجحت أدوات المصدر التالية بعد التعديل:

- `tools/audit_project.py`
- `tools/r5_feature_dependency_graph.py`
- `tools/verify_feature_binding_ownership_r5.py`
- `tools/verify_playback_player_owner191.py`
- `tools/verify_playback_surface_owner191.py`
- `tools/verify_source_feature_session191.py`
- `tools/verify_catalogue_feature_session191.py`
- `tools/verify_cast_feature_session191.py`
- `tools/verify_dlna_feature_session191.py`
- `tools/verify_cast_proxy_owner191.py`
- `tools/verify_dlna_service_owner191.py`
- `tools/verify_playback_feature_ports191.py`

قياس MainActivity بقي 12 دالة عضو دون خصائص lateinit مباشرة.

## حدود التحقق

محاولة تشغيل Gradle 8.5 ما زالت تفشل قبل بدء Gradle بسبب `UnknownHostException: services.gradle.org`. لم يتم لذلك إثبات تجميع Android أو تشغيل Gradle tasks أو Robolectric أو Lint أو Release/R8. هذه الدفعة تعديل معماري فعلي مع تحقق مصدر ثابت، وليست دليلاً على نجاح بناء التطبيق الكامل.
