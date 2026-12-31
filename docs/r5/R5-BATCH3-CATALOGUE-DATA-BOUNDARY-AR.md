# RabieTV2 191 — R5 الدفعة الثالثة: فصل Catalogue عن Data

## التغييرات الفعلية

1. أزيل إنشاء `StoredOrderRepository` و`PreferencesTextStore` و`JsonStringListCodec` من `features/catalogue/screen/MainOrder.kt`. أصبحت الميزة تعتمد على عقد `domain.catalogue.OrderRepository` عبر `MainOrderScope191`.
2. أزيل إنشاء `FileSmartCacheRepository` و`GsonSmartCacheCodec` من `features/catalogue/screen/MainSmartCache.kt`. أصبحت الميزة تعتمد على عقد `domain.catalogue.SmartCacheRepository<ChannelRecord>` عبر `MainSmartCacheScope191`.
3. انتقل إنشاء محولات Data الملموسة إلى `application/composition/main/MainScreenSourcesGraph191.kt`، وهو جذر تركيب التطبيق الذي يحق له ربط Data بعقود Domain.
4. أضيف عقد `domain.sources.CatalogueReplySource191` لملكية قارئ رد الكتالوج وإطلاق الملف المؤقت. أصبح `data.sources.CatalogueReplySource` ينفذ العقد.
5. نُقل `CatalogueJson135` من الحزمة العامة إلى `features/sources/xtream`، وأصبح يستقبل `CatalogueReplySource191` بالحقن بدلاً من استدعاء Data مباشرة.

لم تتغير أسماء ملفات الكاش أو مفاتيح الترتيب أو سياسة TTL أو طريقة قراءة JSON أو مسؤولية حذف الملف المؤقت. بقيت محولات التخزين والشبكة الملموسة في Data.

## الحماية والتحليل

- أضيف `tools/verify_catalogue_data_boundary191.py`.
- أضيف Gradle task `verifyCatalogueDataBoundary191` إلى مهام `preBuild` و`check`.
- أُعيد توليد `docs/generated/PROJECT-FILES.tsv`.
- أُعيد توليد رسم الاعتماديات.

أصبحت حافة `feature:catalogue → data` غير موجودة في التحليل المعجمي الحالي. ما زالت `feature:sources → data` قائمة، ويجب فصل محولات Xtream وStalker وM3U في دفعة لاحقة.

## حدود التحقق

هذا تحقق بنيوي للمصدر، وليس إثباتاً لتجميع التطبيق. لم يعمل Gradle 8.5 بسبب تعذر DNS إلى `services.gradle.org`، ولذلك لم تنفذ اختبارات Android أو Release/R8.
