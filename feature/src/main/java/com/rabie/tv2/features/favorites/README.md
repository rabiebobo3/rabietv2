# `features/favorites` — المكتبة الشخصية

- `MainPersonalLibrary191.kt` و`PersonalLibraryComposition191.kt` يربطان واجهة المكتبة بالشاشة.
- `domain/favorites/PersonalLibrary191.kt` يملك المفضلة والإخفاء؛ `domain/history/WatchHistory191.kt` يملك سلوك سجل المشاهدة المستقل.
- وحدة Gradle `:feature:favorites` تملك `PersonalLibraryPreferences191` واختبار التكامل الخاص بها؛ تحافظ على مفاتيح المفضلة/الإخفاء القديمة. سجل المشاهدة يُقرأ ويُكتب عبر منفذ Domain إلى `data/database/WatchHistoryDatabase191.kt` مع ترحيل من المفتاح القديم ومرآة كتابة للتوافق.
- يظل هذا المجلد في `feature/src/main` مسؤولاً عن ربط الشاشة والواجهة القديمة، بينما تبقى سياسة المكتبة في Domain وتهيئة الربط في app.
- `binding/` يحتوي عقود الربط الخاصة بالميزة.

> ملاحظة: بعض الملفات القديمة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد؛ راجع `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`.
