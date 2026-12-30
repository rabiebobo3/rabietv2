# فصل Xtream وStalker عن Data — R34

## التغيير المنفذ

تم إنشاء حدّين صريحين بين الميزتين وتنفيذات Data:

- `features/sources/binding/XtreamDataPort191.kt`
- `features/sources/binding/StalkerDataPort191.kt`

وتنفيذ الربط في جذر تركيب التطبيق:

- `application/composition/main/XtreamDataPortAdapter191.kt`
- `application/composition/main/StalkerDataPortAdapter191.kt`

تُحقن المنافذ عبر واجهات Actions الخاصة بالـBinding، ويظل `MainScreenSourcesGraph191` نقطة الربط الوحيدة بين الواجهات والتنفيذات الملموسة.

## Xtream

أزيلت المراجع المباشرة من `MainXtream.kt` إلى:

- `XtreamSource191` و`VolleyCatalogueTransport`.
- `XtreamCatalogueContent191` و`XtreamCatalogueParser`.
- `XtreamEpisodeParser`.

انتقلت مسؤولية إنشاء هذه التنفيذات واستدعائها إلى `XtreamDataPortAdapter191`. بقيت إدارة الجلسة، صلاحية مصدر التشغيل، callbacks، تحديث واجهة المستخدم، وترتيب إدخال السجلات داخل feature/التركيب كما كانت.

## Stalker

أزيلت المراجع المباشرة من ملفات Stalker feature إلى:

- Volley transport وToken decoder.
- Category وLive response decoders.
- Page mapping/insertion policy.
- Series tree/processor/season/episode mappers.
- Episode candidate/season-row decoders.
- Response URL/array decoders وepisode-header policy.

انتقلت هذه الاستدعاءات إلى `StalkerDataPortAdapter191`، بينما بقيت مهلات النقل، إعدادات headers، source activation leases، page leases، ترتيب الطلبات، callbacks، وعمليات تحديث الكتالوج في أماكنها السابقة.

**استكمال الملكية:** عقود `StalkerTransportPort191` وواجهات بيانات الجلسة/الكتالوج/المسلسلات، واجهة التجميع `StalkerDataPort191` ونوع الحمولة المعتمة `StalkerPayload191` أصبحت الآن ضمن `:feature:sources` تحت `feature/sources/src/main/kotlin/.../features/sources/binding/`. كذلك انتقلت واجهتا Xtream المستقلتان `XtreamCataloguePort191` و`XtreamEpisodePort191`، وعقد الوصول الضيق إلى قيم الكتالوج `SourceCatalogueAccess191`، وأصبحت العقود عامة لاستهلاك composition. تنفيذات Data تبقى adapters في App عند composition root، ولا تبقى نسخ هذه العقود في مصدر App؛ انتقل كذلك `XtreamRequestPort191` إلى الوحدة، وأصبح يستقبل `XtreamRequestResources191` المحايد بدل `SourceRequests191`؛ adapter التركيب في App يربط هذا العقد بطابور Volley وطلب Domain lease. انتقلت واجهة التجميع التوافقية `XtreamDataPort191` إلى الوحدة أيضًا؛ جميع عقود Xtream أصبحت ملكًا لـ`:feature:sources` بينما يبقى التنفيذ الملموس وربط Volley في App composition.

## قبل / بعد

| قبل | بعد |
|---|---|
| `features.sources.xtream` يستورد `data.sources.*` مباشرة | Xtream feature يعتمد على `XtreamDataPort191` |
| `features.sources.stalker` يستورد تنفيذات Data مباشرة | Stalker feature يعتمد على `StalkerDataPort191` |
| إنشاء التنفيذات داخل دوال feature | الإنشاء والربط في `application.composition.main` |

## حدود ما لم يتغير

- لم تُنقل state أو قواعد واجهة المستخدم إلى Data.
- لم تُنقل مهام الجلسة أو failover أو paging ownership إلى adapter.
- لا تزال وحدة التطبيق تعتمد على وحدة Data على مستوى Gradle؛ هذا مقصود لأن Composition Root يحتاج التنفيذات.
- لم يتم بناء المشروع أو تشغيل اختبارات Kotlin/Android، حسب طلب عدم البناء.

## التحقق

تم تشغيل الحراس الهيكلية الموجودة وحارس `tools/verify_sources_data_ports191.py`. هذه فحوص مصدر ثابتة فقط، ولا تثبت التوافق البرمجي أو سلوك runtime. يجب إجراء مراجعة compile/test لاحقاً قبل اعتماد النسخة إنتاجياً.
