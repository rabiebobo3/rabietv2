# سجل التغييرات المعماري التراكمي — الإصدار 191

هذا السجل يلخص التغييرات المسجلة في الفرع من أساسه التراكمي `c31dd9f252c87aa46d5c18f6eff0d7a496cf463e`؛ ليس تصريحاً بأن كل عناصر معيار القبول اكتملت. المستودع يحتوي سجل Git كاملاً في بيئة التطوير، ويحتوي ملف المصدر ZIP على الشجرة الحالية والملفات الموثقة لا على مجلد `.git`.

## تغييرات ملكية رئيسية

| التغيير | الملفات/النطاق | سبب التغيير والحد المتبقي |
|---|---|---|
| فصل Domain/Data وCore وPlayback | وحدات Gradle الحالية في `settings.gradle` | عقود وسياسات مستقلة، مع إبقاء موائمات المنصة عند الحافة. بعض مصادر App لا تزال ضمن الميزات المضيفة وليست مكتبات ميزات مكتملة. |
| تنظيم بروتوكولات المصادر | Domain/Data/`feature/sources` واختبارات M3U/Xtream/Stalker | ملكية الطلب والجلسة والإلغاء والأجيال؛ طوابير Volley وربط الشاشة يظلان موائمات App. |
| تنظيم التشغيل | `domain/playback`, `playback`, `feature/playback` واختباراتها | ملكية مشغل/جلسة/سطح/تعافي مفصولة تدريجياً؛ محولات Media3 وViews المرتبطة بالـActivity باقية في App، ولم يُثبت handoff على جهاز فعلي. |
| نقل سياسات/نماذج غير مرتبطة بالمضيف | Kotlin في Domain، وسياسات/واجهات ومختبرات Guide/Home/Login/Catalogue/Sources/Cast | وضع كل تنفيذ مستقل مع مالكه واختبار JVM/Robolectric المناسب؛ تفاصيل UI وموارد Android تظل في App. |
| نقل DLNA إلى المالك الفعلي | `DlnaMediaHttp191`, `MovieDlnaRuntime191`, `MovieRelay172/174`, `MovieRelaySession191`, `MovieXml174` واختبار ملكية المرحّل | إبقاء النقل/التحكم والسياسات تحت `:feature:dlna` بدلاً من تجميع التنفيذ المستقل في App؛ App لا يزال يملك Activity/service/UI bridge. |
| نقل Portal إلى Sources | `Ultimate187Host.kt`, `PortalScreenPort191.kt`, `Ultimate187Host191Test.kt` | جعل المضيف محايداً للوجهة ويعتمد منفذ الشاشة، مع ترك تركيب المشغل والموارد/الطوابير في App. |
| تصحيح ملكية عقود Portal والاعتماديات | `feature:sources/stalker/PortalScreenPort191.kt`, `feature/{sources,dlna,guide}/build.gradle` | وضع المنفذ تحت حزمة الميزة المالكة بدل الحزمة المسماة Core، وإزالة اعتماد Sources وDLNA غير المستخدم على Data واعتماد Guide غير المستخدم على Domain؛ بقيت التبعيات المباشرة اللازمة للمصادر فقط. |
| إزالة مسارات Cloud/logout/M3U المهجورة | `MainServerAccountAndCloud191.kt`, `MainM3u.kt`, `MainServersScope191`, `verify_cloud_server_csv_boundary191.py` | حُذفت محولات Firebase/CSV وحوارات logout/check غير المستدعاة بعد فحص كل المستهلكين؛ شاشة Cloud الفعلية تعرض رسالة الإدارة فقط. أزيلت كذلك دالتا M3U القديمتان اللتان لا تستدعيهما الإنتاج، وما تبعهما من Actions ومرجع Login. بقي محلل CSV النقي واختباراته، وأضيفت حواجز ملكية تمنع عودة المسارات غير الموصولة. |
| جعل حدود Gradle قواعد تنفيذية | `architecture_module_graph191.py`, `verify_gradle_module_boundary191.py` | فحص الاعتماديات المباشرة يرفض دورات الوحدات، واعتماد Feature على شقيقها/App/Data، واعتماد Core/Data/Playback للخارج، مع سماح صريح لاعتمادات Data في الاختبارات فقط. أُدرج الفحص في التحقق المتكامل وأضيفت حالات اختبار اصطناعية لكل قاعدة. |
| تصحيح هوية الحزمة | `app/build.gradle`, حارس الهوية في `tools/verify_architecture_contracts191.py` | إعادة `versionName` إلى `10.9-mac148-complete-191` كما طلب المستخدم؛ لا تغيير لـapplicationId/namespace أو versionCode أو إعداد شهادة الإنتاج. |
| إضافة رسم الاعتماديات المباشر | `tools/architecture_module_graph191.py`, `docs/generated/GRADLE-MODULE-DEPENDENCIES.*` | توثيق الرسم المصدر الحالي (24 وحدة، 52 اعتماداً معلناً، بلا دورات معلنة)؛ الرسم ليس إخراجاً محلولاً من Gradle. |
| إنشاء وحدة Settings فعلية | `feature/settings`, `settings.gradle`, اعتماد App وHome، واختبار `SettingsFeatureAccess191` | نقل بوابة Settings Android-facing من Core إلى ميزة مستقلة، مع إبقاء Domain session وData repository عند حدودهما؛ UI وإدارة أحداث الحوار ما زالت في App. نقل `HomePicksPreferences191` إلى `:feature:home` (مع اختبار تكامل SharedPreferences) لتجنّب اعتماد Core باتجاه Feature. |
| ترقية Playback owner إلى ميزة مستقلة | نقل `feature/player` إلى `feature/playback` وتحديث المستهلكين، حواجز البنية، وسير CI | أصبح مالك جلسة التشغيل الحقيقي في `:feature:playback` بدلاً من اسم `:feature:player`؛ الاختبار يحافظ على مثيل/مالك اللاعب المشترك داخل الشاشة ويثبت العزل بين الشاشات. `:playback` يبقى وحدة مكونات التشغيل المشتركة. |
| إنشاء وحدة History متصلة بالتركيب | `feature/history`, `MainFeatureSessions191`, `CatalogueFeatureSession191`, و`PersonalLibrary191` | جلسة الشاشة الجديدة تحقن مالك Domain نفسه في المكتبة، فتفصل lifecycle سجل المشاهدة دون تكرار الحالة أو كسر عقد `personalLibrary.watchHistory`. أضيفت اختبارات للحد/الحفظ والاستعادة والعزل. |
| فصل تخزين Favorites | منفذ Domain جديد، واجهة `:feature:favorites` خفيفة، محوّل Data SharedPreferences/Gson، تركيب App واختبار تكامل parity | إخراج Android والتسلسل من كود الميزة مع إبقاء المفاتيح القديمة ومعاملات الكتابة؛ اعتماد `:data` محصور بالاختبارات. لم يُشغّل Gradle على هذا التغيير بعد لغياب Java محلياً. |

## التغييرات الموثقة في commits القريبة

- `a549e62`: نقل تنفيذ نقل وسائط DLNA إلى وحدته واختباره.
- `e36cc8c`: نقل مضيف Portal ومنفذه واختباره إلى Sources.
- `77da905`: نقل runtime/relay/XML لمحتوى أفلام DLNA واختبار الملكية إلى DLNA.
- `d1057a6`: إزالة استيرادات App المتبقية من مرحّل DLNA المنقول.
- `277c78f`, `bcf4640`: تحديث تقرير التسليم وجرد الملكية ورسم الاعتماديات.
- تغييرات هذه الدفعة التالية: إعادة قيمة versionName المطلوبة، إضافة تدقيق الحدود وحساب الرسم/التقرير، وتوليد ملف المصدر التراكمي.

## الحذف أو الاستبدال

لم تُحذف وظيفة أو مفتاح بيانات عمداً في تغييرات النقل المذكورة أعلاه؛ الملفات التي انتقلت من مسارها القديم تحتفظ بملكية/اختبار جديدين. قد تُظهر المقارنة التاريخية مع الأساس ملفات حذف/إضافة لأن المسار أو المحتوى تغيّر، بما في ذلك نقل Activities والموارد إلى المالك الجديد. المرجع الحرفي لحالة الملفات والمسارات هو `git diff --name-status --find-renames <base>..HEAD` مع جرد الملكية `docs/generated/PROJECT-FILES.tsv`، وليس عدّ ملفات A/D وحده كحذف وظائف.

## ما لم يكتمل

1. App ما زال يحوي 220 ملف مصدر، بينها 168 موائماً/ملفاً في حزم الميزات و42 ملف Main؛ لم يتحقق شرط أن يكون App تركيباً فقط.
2. وحدات `:feature:settings` و`:feature:playback` و`:feature:history` موجودة وتُستخدم في الإنتاج. ما زالت واجهة حوار الإعدادات وبعض واجهات Main/Player داخل App، وواجهة `PersonalLibrary.watchHistory` جسر توافق أثناء النقل. لم يُتحقق من بناء هذه الدفعة في Android محلياً بسبب غياب JDK.
3. لا يوجد إثبات تثبيت فوق نسخة قديمة، اختبار Android TV فعلي، أو تحقق Cast/DLNA/Playback على جهاز.
4. توقيع Release في CI مؤقت. شهادة الإنتاج لا توجد في مساحة العمل، ولم تُستخرج/تُغيّر.
5. لا يمكن تشغيل Gradle محلياً لغياب JDK (`JAVA_HOME` و`java` غير متاحين). يُذكر كل run CI برقمه وبـSHA؛ لا يعادل تجربة جهاز.
