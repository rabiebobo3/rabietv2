# RabieTV2 191 — سجل تنفيذ R5

هذا السجل يفرق بين التغييرات المنفذة فعلياً وبين ما لم يكتمل بعد. لا يعني نجاح حراس المصدر أن APK تم بناؤه.

## الدفعات المنفذة فوق r4.1

### R5 Batch 1 — ملكية العقود وComposition Root
- نقل 54 Binding contract إلى حزم الميزات المالكة.
- نقل Main Composition Root إلى `application/composition/main`.
- نقل موارد Nova/Recovery/Playback إلى جلسة Playback، وسياسات الاسترجاع المستقلة إلى Domain.
- تحديث حراس التنظيم والجرد.

### R5 Batch 2 — Playback ports
- إضافة `PlaybackResourcesAccess191` و`NovaSessionAccess191` و`RecoverySessionAccess191` في `core/playback`.
- جعل ملاك Playback الفعليين ينفذون هذه العقود.
- تحويل اعتماديات Main/Sources/Cast/DLNA/Catalogue/Library من أصناف Playback الملموسة إلى العقود.
- نقل ثلاثة Binding contracts إلى Main لأنها تُستهلك من ملفات Main.
- إزالة الحواف المعجمية `main/sources/cast → playback` التي نتجت عن هذه الاعتماديات.

### R5 Batch 3 — Catalogue/Data boundary
- نقل إنشاء `StoredOrderRepository` و`FileSmartCacheRepository` من Catalogue إلى Composition Root.
- جعل Catalogue يعتمد على `OrderRepository` و`SmartCacheRepository` من Domain.
- إضافة `CatalogueReplySource191` في Domain، وجعل محول Data ينفذه.
- نقل `CatalogueJson135` إلى Sources/XTream وحقن قارئ الردود بدلاً من الوصول المباشر إلى Data.
- إزالة الحافة المعجمية `feature:catalogue → data`.

### R5 Batch 4 — M3U/Data boundary
- إضافة `CancellablePlaylistDownloader191` في Domain.
- جعل `HttpPlaylistDownloader` ينفذ العقد.
- نقل إنشاء المحول إلى Composition Root وحقنه عبر `MainM3uScope191`.
- الحفاظ على إلغاء الطلب وحذف الملف المؤقت وحد الحجم والمهلات.

## الأدلة الحالية

- جرد المشروع: **523** ملف إنتاج/مورد، بعد إعادة توليده.
- تحليل الرموز المعجمي: **388** ملف مصدر، **438** نوعاً معلناً، **90** حافة مالك عابرة، و0 رموز ملتبسة في المحلل الحالي.
- لا توجد إحالات مباشرة من الميزات غير Playback إلى `MainPlaybackResources191` أو `MainNovaSession191` أو `MainRecoverySession191`.
- لا توجد إحالات مباشرة من Catalogue إلى `com.rabie.tv2.data.*`.
- أدوات ملكية Player وSurface وSources وCatalogue وCast وDLNA الثابتة اجتازت.
- `MainActivity` بقي عند 12 دالة عضو و0 خصائص lateinit مباشرة.
- تم تجميع عقود Domain الجديدة وواجهات Nova/Recovery بواسطة `kotlinc` مع stubs للأنواع الخارجية، وليس تجميع Android الكامل.

## ما لم يكتمل

1. فصل Sources عن Data بالكامل: ما زالت Xtream وStalker تستدعي محولات Data مباشرة.
2. إنهاء استقلال الميزات: ما زالت بعض الميزات تعتمد على presentation state أو على ميزات أخرى عبر ملفات Binding قديمة.
3. تفكيك `MainScreenComposition191` وتقليل شبكة الاعتماديات المتبقية.
4. فصل DLNA/Cast عن تفاصيل Playback المتبقية.
5. توحيد حزم Kotlin مع مسارات الملفات على نطاق المشروع، دون تغيير package IDs الخارجية أو التوافق.
6. إضافة/استكمال اختبارات Data وStalker/Xtream وDLNA/SOAP وRobolectric.
7. تشغيل Gradle 8.5، Android Lint، Release/R8، وإنتاج APK.

## عائق البيئة

`./gradlew --version` حاول تنزيل Gradle 8.5 وفشل بـ `UnknownHostException: services.gradle.org`. لا يوجد Android SDK مضبوط في بيئة التنفيذ. لذلك لم يُعلن نجاح تجميع التطبيق أو Release/R8 أو APK.

## ثوابت يجب الحفاظ عليها

`applicationId/package = com.rabie.tv2`، `versionCode = 191`، `versionName` الحالي، شهادة التوقيع الأصلية، مفاتيح التخزين وقواعد البيانات، وظائف الهاتف وAndroid TV، DLNA وCast، وعدم نشر OTA.
