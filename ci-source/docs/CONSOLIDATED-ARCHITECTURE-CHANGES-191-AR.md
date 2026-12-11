# RabieTV2 191 — Consolidated architecture changes

This archive is based on the original r4.1 source tree and overlays all source-architecture changes made in steps 1 and 2. The project root remains at the archive root (there is no extra `src/` directory).

## Implemented in this consolidated source
- Protocol-neutral source commands for M3U/GitHub playlist, local file, Xtream, and Stalker/MAC.
- Source-load planning separated from dispatch.
- Dedicated dispatcher routes each command to its existing protocol implementation.
- Production adapter wiring through `SourceLoadAdapter191`; existing fetch/read methods remain the execution endpoints.
- Planner, dispatcher, and coordinator unit tests added/updated.
- Project file inventory updated.

## Existing architecture retained
The original r4.1 project already contains domain/app/data modules, playback surface and recovery coordinators, catalogue/session coordinators, Cast session ownership, DLNA discovery/control/relay owners, and the existing MainActivity composition graph. This consolidation preserves them unchanged except for the source-load files listed above.

## Verification status
- Archive integrity and source-tree overlay: checked.
- Gradle build and full test suite: not verified in this environment. Gradle 8.5 wrapper download failed because `services.gradle.org` could not be resolved (UnknownHostException).
- APK/device acceptance: not performed.

This is a single consolidated source archive of the changes actually implemented here; it does not claim that the broader MainActivity/playback/catalogue/Cast/DLNA redesign has been fully completed or that an APK was built.

## إضافات هيكلية لاحقة على r4.1

### ملكية جلسة خدمة DLNA

أضيف `DlnaServiceSessionOwner191` كمالك صريح لموارد خدمة بث DLNA من الهاتف: خادم البروكسي، عنوان التحكم ونوع الخدمة، عنوان القناة، ومرجعي WakeLock/WifiLock. أصبحت `DlnaCastService` مسؤولة عن دورة حياة Android والإشعار والأوامر، بينما انتقلت ملكية هذه الموارد وحالة الجلسة إلى المالك.

حافظ الربط على ترتيب الآثار الأصلي:
- عند START: اقتناء WakeLock، ثم تشغيل foreground notification، ثم اقتناء WifiLock.
- عند STOP: تحرير WifiLock، ثم إيقاف proxy، ثم إغلاق MovieRelay172 وMovieRelay174، ثم تحرير WakeLock.
- عند onDestroy: إيقاف proxy، ثم إغلاق المرحّلين، ثم تحرير/تصفير قفلي الطاقة.

أضيف `DlnaServiceSessionOwner191Test` لاختبار القيم الافتراضية واستقلال بيانات الجلسة واقتناء/تحرير القفلين، وأضيف `tools/verify_dlna_service_owner191.py` للتحقق من ربط المالك وترتيب START/STOP/onDestroy على مستوى المصدر.

التحقق المنفذ لهذه الإضافة: فحص ملكية/ترتيب المصدر PASS، وجرد ملفات الإنتاج PASS (511 ملفًا). اختبار Robolectric لم يُشغّل لأن Gradle 8.5 لم يتمكن من التنزيل (`UnknownHostException: services.gradle.org`). لا يُدّعى نجاح تجميع Android أو APK.

### ملكية تسليم Cast وخدمة البروكسي

أضيف `CastProxySessionOwner191` لامتلاك generation الخاص بطلبات بروكسي Cast وحالة النشاط وcallback الجاهزية أحادي الاستخدام. أصبحت خدمة `CastProxyService143` تستخدم تذاكر المالك في بدء الطلب، التحقق قبل تجهيز relay، نشر الجاهزية، الإيقاف، وعند تدمير نسخة خدمة قديمة.

الحماية الجديدة تمنع نسخة Service قديمة من إبطال طلب أحدث، وتمنع فشل بدء طلب قديم من إلغاء callback طلب أحدث. لم تتغير صيغة Intent أو URL المحلي أو headers أو طريقة relay أو إعدادات Cast.

أضيفت ثلاثة اختبارات JVM في `CastProxySessionOwner191Test` لحالات callback القديم، التسليم مرة واحدة، تقاعد الخدمة القديمة، وفشل بدء طلب قديم. وأضيف `tools/verify_cast_proxy_owner191.py` كحارس ربط مصدري.

التحقق المنفذ: حارس ربط Cast PASS، حارس ملكية/ترتيب DLNA PASS، وجرد الإنتاج PASS (512 ملفًا). اختبارات JVM/Robolectric لم تُشغّل لعدم توفر Gradle 8.5؛ لا يُدّعى نجاح APK أو اختبار جهاز.

تم أيضًا تجميع مالكي Cast وDLNA مباشرةً باستخدام `kotlinc` وتشغيل smoke tests معزولة لهما. اختبار DLNA استخدم stubs محلية لواجهات Android؛ لا يُقدّم ذلك كبديل عن Android SDK أو Robolectric.

أضيف أيضًا حارسًا مبكرًا داخل `CastProxyService143.onStartCommand`: إذا وصلت Intent قديمة بعد طلب أحدث، تتوقف نسخة الخدمة القديمة قبل `startForeground` أو `relay?.close()`، حتى لا تغلق relay أحدث. هذا الحارس مربوط بتذكرة المالك ويغطيه `verify_cast_proxy_owner191.py`.
