# features/main — تركيب الشاشة الرئيسية ودورة حياتها

- `MainActivity.kt`: مدخل Android فقط، دون حالة الميزات أو API ميزات عامة.
- `composition/MainScreenComposition191.kt`: جذر حقن خاص بالشاشة؛ ينشئ المالكين ويربط العقود، ولا يُمرر للميزات.
- `runtime/`: روابط الإقلاع والإدخال ودورة الحياة والريموت وموارد الشاشة. لكل ملف ربط مستقبل مستقل وليس Activity.
- `ui/`: روابط العرض والأسطح والحوارات وأحداث المحولات.
- `navigation/`: روابط التنقل والبحث وإسقاط التصفح.
- `util/`: ثوابت وأدوات مستقلة.
- `../../presentation/bindings/`: عقود النطاقات الـ54 ومزودو المالكين المحددون صراحة.
- `../../core/ui/AndroidScreenHost191.kt`: بوابة Android دون حالة الميزات.

راجع `docs/COMPLETE-SCREEN-ARCHITECTURE-191-AR.md` و`docs/SCREEN-CAPABILITIES-191.tsv` في جذر المشروع. المستندات الأقدم سجلات تاريخية.
