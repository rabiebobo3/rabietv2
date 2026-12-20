# features/main — تركيب الشاشة الرئيسية ودورة حياتها

- `MainActivity.kt`: مدخل Android فقط، دون حالة الميزات أو API ميزات عامة.
- `app/src/main/java/com/rabie/tv2/di/composition/main/MainScreenComposition191.kt` (جذر التطبيق، خارج ميزة Main): جذر حقن خاص بالشاشة؛ ينشئ المالكين ويربط العقود، ولا يُمرر للميزات.
- `runtime/`: روابط الإقلاع والإدخال ودورة الحياة والريموت وموارد الشاشة. لكل ملف ربط مستقبل مستقل وليس Activity.
- `ui/`: روابط العرض والأسطح والحوارات وأحداث المحولات.
- `navigation/`: روابط التنقل والبحث وإسقاط التصفح.
- `util/`: ثوابت وأدوات مستقلة.
- `binding/`: عقود النطاقات الخاصة بميزة Main فقط؛ أما عقود Playback وSources وCatalogue وCast وDLNA وLibrary وOffline فأصبحت داخل `features/<owner>/binding/` مع اعتماد صريح عليها.
- `app/src/main/java/com/rabie/tv2/core/lifecycle/AndroidScreenHost191.kt`: بوابة Activity/Lifecycle في مضيف Android، بلا حالة ميزات؛ Core لا يعتمد على LifecycleOwner.

راجع `docs/architecture/COMPLETE-SCREEN-ARCHITECTURE-191-AR.md` و`docs/architecture/SCREEN-CAPABILITIES-191.tsv` في جذر المشروع. المستندات الأقدم سجلات تاريخية.
