# RabieTV2 191 — R5 الدفعة الرابعة: فصل M3U عن تنفيذ الشبكة

أزيل إنشاء `HttpPlaylistDownloader` مباشرة من `features/sources/m3u/MainM3u.kt`. أضيف عقد Domain باسم `CancellablePlaylistDownloader191` يرث `PlaylistDownloader` ويضيف `cancel()`، وأصبح `data.sources.HttpPlaylistDownloader` ينفذه.

تستقبل `MainM3uScope191` مصنعاً للمنفذ عبر `createPlaylistDownloader191()`، ويقوم جذر تركيب التطبيق بإنشاء محول Data. بقيت ملكية الإلغاء داخل `PlaylistRequestOwner191`، وما زال كل تنزيل ينشئ محولاً مستقلاً، وتبقى عملية `cancel()` مرتبطة بالطلب نفسه، مع الاحتفاظ بحد الحجم والمهلات وسلوك حذف الملف المؤقت.

أضيف `tools/verify_m3u_data_boundary191.py` ومهمة Gradle `verifyM3uDataBoundary191`.

لم يكتمل فصل Sources عن Data بعد؛ ما زالت محولات Xtream وStalker تستخدم مباشرة من بعض ملفات الميزة. كما لم يتم تشغيل Gradle بسبب فشل DNS عند تنزيل Gradle 8.5.
