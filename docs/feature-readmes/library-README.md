# features/library — المكتبة الشخصية

- `MainPersonalLibrary191.kt`، `PersonalLibraryComposition191.kt` — ربط المكتبة بالشاشة
- `binding/` — عقود الربط الخاصة بالميزة
- المنطق في `domain/favorites/PersonalLibrary191.kt` وسجل المشاهدة في `domain/history/WatchHistory191.kt`؛ وتملك `:feature:favorites` تخزين التفضيلات وPort `PersonalLibraryAccess191` الذي يستهلكه Main. ينشئ App composition موائم التخزين ويظل تركيب شاشة Android في App.

> ملاحظة: ملفات هذه الميزة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد (انظر `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`، البند 1).
