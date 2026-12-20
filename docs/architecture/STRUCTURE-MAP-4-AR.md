# خريطة الهيكلة المستهدفة والحالة المنفذة — RabieTV2

هذه الخريطة تربط الشجرة المطلوبة بمواقع المصدر الحالية، وتفصل بين «وجود حدّ ملكية» وبين استقلال ميزة/موديول Gradle. لا يُنقل ملف مشترك لمجرد مطابقة اسم المجلد إذا كان ذلك يكرر حالة الكتالوج أو يكسر مسار مصدر M3U/Xtream/Stalker.

```text
RabieTV2/
├── app/             Android host: application, navigation, presentation, di/composition, tv/res
├── core/            common, network, storage, settings, lifecycle; database/ توثيق حدّ لا تنفيذ عام
├── domain/          sources, playback, catalogue, search, favorites, history, downloads,
│                    recovery, failover, cast, dlna
├── data/            sources/{m3u,xtream,stalker}, repositories, database, storage
├── playback/        engine, commands, session, watchdog, recovery
├── feature/         جذور الملكية الفعلية للميزات داخل package features/*
└── tests/           unit/{app,domain}, integration, architecture
```

## ربط المسارات

| المسار في الشجرة المطلوبة | موقع التنفيذ الحالي |
|---|---|
| `app/application` | `app/src/main/java/com/rabie/tv2/application` و`di/composition` |
| `app/navigation`, `presentation`, `tv` | `app/src/main/java/.../navigation`, `presentation` و`app/tv/res` |
| `core/common`, `network`, `storage`, `settings`, `lifecycle` | `core/src/main/java/com/rabie/tv2/core/*`، وتُربط هذه المصادر حالياً ضمن `:app` |
| `core/database` | `core/.../core/database/README.md`: توثيق يشرح لماذا لا تُضاف واجهة ثانية في طبقة App؛ منفذ التخزين في Domain والتنفيذ في Data |
| `domain/history` | `WatchHistory191` لسلوك التاريخ، و`WatchHistoryPersistence191` لمنفذ التخزين المستقل عن المنصة |
| `data/sources/{m3u,xtream,stalker}` | `data/src/main/java/com/rabie/tv2/data/sources/{m3u,xtream,stalker}` |
| `data/repositories`, `storage` | `data/.../repositories`, `data/.../storage` مع تفضيلات Android القديمة في محولات App القائمة |
| `data/database` | `WatchHistoryDatabase191`: SQLite، ترحيل أول قراءة من `watch_history` في SharedPreferences، ومرآة كتابة للتوافق مع الرجوع |
| `playback/*` | `playback/src/main/java/com/rabie/tv2/playback/{engine,commands,session,watchdog,recovery}` |
| `feature/live`, `movies`, `series` | لكل منها `*CatalogueFeature191` فعلي يملك قسم الكتالوج، ويجمع `CatalogueContentDispatch191` التوجيه من دون نسخ حالة المتجر؛ parsing والتحميل الخاص بالمزود يبقيان داخل source adapters |
| `feature/player`, `favorites`, `search`, `downloads` | `feature/.../features/{player,favorites,search,downloads}`؛ سجل المشاهدة أصبح منطق Domain مستقلًا، وربط المكتبة الشخصية باقٍ في ميزة favorites |
| `tests/unit`, `integration`, `architecture` | اختبارات Domain/App وArchitecture، واختبار Robolectric تكاملي يربط سياسة Domain بمحوّل SQLite/التفضيلات في Data |

## اتجاه الاعتماد وحدود التغيير

- وحدات Gradle الفعلية ما زالت `:app`, `:data`, `:domain`. `core`, `feature`, و`playback` مناطق مصدر compile ضمن Android host، وليست Gradle modules جديدة.
- `:data → :domain` فقط؛ `:app` يركب الاثنين. لا يعتمد Data على كود `core` الذي يُبنى ضمن App.
- SQLite موجود حالياً لميزة سجل المشاهدة فقط؛ لا يوجد Room أو قاعدة موحدة للكتالوج/التفضيلات/التحميلات. بقية التخزين تبقى بواجهات التفضيلات والملفات للحفاظ على مفاتيح المستخدم وبياناته.
- `live`, `movies`, و`series` لها مالك فعلي لقسم الكتالوج؛ لا تُنشأ لها نسخ مستقلة من حالة التصفح لأن تدفق المصادر الحالي يشارك مخزن الشاشة.
- نقل تنفيذ إضافي يتطلب تقليل روابط الميزات وحارساً يمنع تكرار حالة مصدر/كتالوج، ثم اختبارات سلوك لكل مسار. هذه القيود جزء من تعريف الشجرة، وليست إخفاءً عن مستوى اكتمالها.

## التحقق

أُضيفت حراسات مصدرية لوجود منفذ وتطبيق History وقواعد الاختبار، ولجذور live/movies/series. شغّل `python3 tools/verify_architecture_contracts191.py` و`python3 tools/audit_project.py` للتحقق الثابت، ثم اختبارات `testDebugUnitTest` و`testReleaseUnitTest` لتشغيل اختبار التكامل. هذه الحراسات لا تحل محل JDK 17 وAndroid SDK وتشغيل Gradle/JUnit/Robolectric/Lint/R8، ولا تثبت صلاحية APK أو اختبار جهاز.
