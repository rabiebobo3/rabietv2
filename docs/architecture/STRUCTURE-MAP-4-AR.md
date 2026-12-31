# خريطة الهيكلة المستهدفة والحالة المنفذة — RabieTV2

هذه الخريطة تربط الشجرة المطلوبة بمواقع المصدر الحالية، وتفصل بين «وجود حدّ ملكية» وبين استقلال ميزة/موديول Gradle. لا يُنقل ملف مشترك لمجرد مطابقة اسم المجلد إذا كان ذلك يكرر حالة الكتالوج أو يكسر مسار مصدر M3U/Xtream/Stalker.

```text
RabieTV2/
├── app/             Android host: application, lifecycle/effect adapters, navigation, presentation, di/composition, tv/res
├── core/            Android core library: common, network, storage, settings; database/ توثيق حدّ لا تنفيذ عام
├── domain/          sources, playback, catalogue, search, favorites, history, downloads,
│                    recovery, failover, cast, dlna
├── data/            sources/{m3u,xtream,stalker}, repositories, database, storage
├── playback/        `:playback` Gradle module owns per-screen session state; engine/commands/watchdog/recovery Android adapters remain app-host sources
├── feature/         جذور الملكية الفعلية للميزات داخل package features/*
└── tests/           unit/{app,domain}, integration, architecture
```

## ربط المسارات

| المسار في الشجرة المطلوبة | موقع التنفيذ الحالي |
|---|---|
| `app/application`, host composition | `app/src/main/java/com/rabie/tv2/application`, `di/composition`، و`features/main` (نُقلت شاشة Main وعقود الربط/runtime إليها؛ ليست ميزة مستقلة قابلة للفصل عن Activity بعد) |
| `app/navigation`, `presentation`, `tv` | `app/src/main/java/.../navigation`, `presentation` و`app/tv/res` |
| `core/common`, `network`, `storage` | `core/src/main/java/com/rabie/tv2/core/*`، مبنية ضمن `:core`؛ تفضيلات تثبيت فئات Home تُدار عبر Favorites مع بقاء اسم الحزمة للتوافق |
| `settings` | بوابة Android-facing المشتركة في `:core`، وجلسة/عقد Domain في `:domain`، وموائم SharedPreferences في `:data`; تحتفظ البوابة باسم الحزمة `com.rabie.tv2.core.settings` للتوافق، ولا توجد وحدة Settings مستقلة لأن الوصول تستخدمه طبقات وميزات متعددة |
| Android `lifecycle`/Activity host adapters | `app/src/main/java/com/rabie/tv2/core/lifecycle/*`؛ تبقى في composition host لأنها تعتمد على LifecycleOwner/Activity Result وAppCompat |
| `core/database` | `core/.../core/database/README.md`: توثيق يشرح لماذا لا تُضاف واجهة ثانية في طبقة App؛ منفذ التخزين في Domain والتنفيذ في Data |
| `domain/history` + `feature/history` | `WatchHistory191` لسلوك Domain؛ `WatchHistoryFeatureSession191` يملك جلسة الشاشة ويحقن نفس المالك في PersonalLibrary |
| `data/sources/{m3u,xtream,stalker}` | `data/src/main/java/com/rabie/tv2/data/sources/{m3u,xtream,stalker}` |
| `data/repositories`, `storage` | `data/.../repositories`, `data/.../storage` مع تفضيلات Android القديمة في محولات App القائمة |
| `data/database` | `WatchHistoryDatabase191`: SQLite، ترحيل أول قراءة من `watch_history` في SharedPreferences، ومرآة كتابة للتوافق مع الرجوع |
| `playback/session` | أدوات التشغيل المشتركة في `:playback`; جلسة الميزة لكل شاشة في `:feature:playback` واختباراتها في `tests/unit/features/playback` |
| Playback Android effects/adapters | `playback/src/main/java/com/rabie/tv2/playback/{engine,commands,watchdog,recovery}` تُستهلك من app-host source set، وتُستثنى جلسات Playback التي يملكها الموديول |
| `feature/live`, `movies`, `series` | لكل منها `*CatalogueFeature191` فعلي يملك قسم الكتالوج؛ App composition يوجّه الأنماط بينها دون نسخ حالة المتجر، وتبقى parsing والتحميل الخاص بالمزود داخل source adapters |
| `feature/cast`, `catalogue`, `guide`, `sources` | سياسات Cast والجلسة، سياسة المباراة، محلل CSV، وتخزين الكتالوج موزعة فعلياً على `:domain`/`:data` مع اختبارات كل مالك؛ تبقى واجهات الشاشة وخدمات Android في المصدر المضيف المشترك مؤقتاً |
| `feature/playback`, `favorites`, `search`, `downloads` | `feature/playback` + `feature/{favorites,history,search,downloads}`; تبقى واجهات Activity للمشغل تحت `app/features/player`؛ سجل المشاهدة أصبح منطق Domain مستقلًا، وربط المكتبة الشخصية باقٍ في ميزة favorites؛ ما زال جزء من التنفيذ غير معزول كوحدات Gradle مكتملة |
| `tests/unit`, `integration`, `architecture` | اختبارات موزعة بحسب مالكها في `core`, `playback`, `features/*`, `domain`, و`app`، مع اختبارات تكامل وArchitecture مركزية |

## اتجاه الاعتماد وحدود التغيير

- وحدات Gradle الفعلية تشمل `:app`, `:core`, `:data`, `:domain`, `:playback` وميزات ذات ملكية مستقلة مثل `:feature:downloads`, `:feature:favorites`, `:feature:history`, `:feature:playback`, `:feature:search`, `:feature:live`, `:feature:movies`, و`:feature:series`.
- `:core` يبني مصادره واختباراته بنفسه، و`:playback` يبني جلسات التشغيل واختباراتها؛ تبقى آثار Android المعتمدة على Activity/Views في app host. `:app` يركّب الوحدات، بينما `:data → :domain` وميزات السياسة تتجه للداخل فقط.
- SQLite موجود حالياً لميزة سجل المشاهدة فقط؛ لا يوجد Room أو قاعدة موحدة للكتالوج/التفضيلات/التحميلات. بقية التخزين تبقى بواجهات التفضيلات والملفات للحفاظ على مفاتيح المستخدم وبياناته.
- `live`, `movies`, و`series` لها مالك فعلي لقسم الكتالوج؛ لا تُنشأ لها نسخ مستقلة من حالة التصفح لأن تدفق المصادر الحالي يشارك مخزن الشاشة.
- نقل تنفيذ إضافي يتطلب تقليل روابط الميزات وحارساً يمنع تكرار حالة مصدر/كتالوج، ثم اختبارات سلوك لكل مسار. هذه القيود جزء من تعريف الشجرة، وليست إخفاءً عن مستوى اكتمالها.

## التحقق

أُضيفت حراسات مصدرية لوجود منفذ وتطبيق History وقواعد الاختبار، ولجذور live/movies/series. شغّل `python3 tools/verify_architecture_contracts191.py` و`python3 tools/audit_project.py` للتحقق الثابت، ثم اختبارات `testDebugUnitTest` و`testReleaseUnitTest` لتشغيل اختبار التكامل. هذه الحراسات لا تحل محل JDK 17 وAndroid SDK وتشغيل Gradle/JUnit/Robolectric/Lint/R8، ولا تثبت صلاحية APK أو اختبار جهاز.
