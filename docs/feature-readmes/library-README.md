# features/library — المكتبة الشخصية

- `MainPersonalLibrary191.kt`، `PersonalLibraryComposition191.kt` — ربط المكتبة بالشاشة
- `binding/` — عقود الربط الخاصة بالميزة
- المنطق في `domain/favorites/PersonalLibrary191.kt` وسجل المشاهدة في `domain/history/WatchHistory191.kt`؛ تملك وحدة Gradle `:feature:favorites` تخزين التفضيلات القديم في `feature/favorites/.../PersonalLibraryPreferences191.kt` واختبار تكامله. يبقى تركيب شاشة Android في `feature/src/main` و`app` للحفاظ على واجهة التطبيق.

> ملاحظة: ملفات هذه الميزة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد (انظر `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`، البند 1).
