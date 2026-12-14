# دفعة R5-5 — تقسيم منافذ Xtream ومراجعة حدود التشغيل

## التغييرات المصدرية

- تقسيم عقد Xtream الشامل إلى ثلاثة عقود صغيرة:
  - `XtreamRequestPort191`: تنفيذ طلبات الشبكة فقط.
  - `XtreamCataloguePort191`: تفسير ردود التصنيفات وعناصر الكتالوج.
  - `XtreamEpisodePort191`: تحويل بيانات الحلقات.
- إبقاء `XtreamDataPort191` كعقد تجميعي للتوافق عند Composition Root؛ المحول الحالي يطبّق العقود الثلاثة، ولا يتغير سلوك الشبكة أو parsing.
- `MainXtreamScope191` يقدّم لكل سير عمل المنفذ المحدد، و`MainXtream.kt` يستخدم منفذ الطلبات/الكتالوج/الحلقات بحسب العملية بدلاً من الواجهة الشاملة.
- دفعة Stalker السابقة أبقت عقود الجلسة والكتالوج والمسلسلات منفصلة، مع عقد النقل عند حد Android.

## مراجعة UI / Player / Failover

- ملكية مشغّل Media3 تبقى في `PlaybackPlayerOwner191` داخل جلسة Playback، ولا تنقلها واجهة UI.
- ربط mini/full surfaces يمر عبر `SurfaceCoordinator191`؛ لا ينبغي لطبقة الواجهة إنشاء ملكية مستقلة للمشغّل.
- تنسيق التبديل التلقائي يمر عبر `FailoverActivationCoordinator` في Domain، بينما تبقى عمليات Android/UI في محول `MainFailoverExecution191`.
- لم تتغير هذه السياسات أو ترتيب خطواتها في هذه الدفعة لتجنب تغيير سلوك التشغيل دون تنفيذ اختبارات Gradle.

## حدود التحقق

- هذه دفعة فصل عقود مصدرية، وليست إثباتاً لترجمة التطبيق.
- لم يتم تشغيل Gradle أو اختبارات الوحدة أو Robolectric أو Lint أو Release/R8 أو APK.
- اختبارات Cast/DLNA الموجودة في المصدر لم تُنفذ هنا، والاختبار الفعلي مع مستقبل Cast/DLNA يحتاج أجهزة/مستقبلات حقيقية.
- ما زال نقل إنشاء `RequestQueue`/Volley من عقود Stalker إلى composition-only seam عملاً متبقياً، كما أن إزالة `org.json` من feature boundary تتطلب تحويل DTO واختبارات تكافؤ parser.

## فحوص المصدر الساكنة التي نُفذت لهذه الحزمة

- `tools/audit_project.py`: PASS — 540 ملف إنتاج/مورد ضمن الجرد.
- `tools/verify_sources_data_ports191.py`: PASS.
- `tools/verify_xtream_workflow_ports191.py`: PASS — 8 checks.
- حراس Playback owner وSurface owner: PASS.
- حراس Cast session/proxy وDLNA session/service owner: PASS.
- `tools/verify_package_refactor191.py`: PASS.

هذه الفحوص تقرأ المصدر وتتحقق من حدود/ترابطات محددة؛ لا تعادل Kotlin compilation أو Gradle tests أو تجربة فعلية.
