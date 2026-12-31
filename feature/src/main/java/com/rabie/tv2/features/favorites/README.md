# `features/favorites` — المكتبة الشخصية

- `MainPersonalLibrary191.kt` و`PersonalLibraryComposition191.kt` يربطان واجهة المكتبة بالشاشة.
- `domain/favorites/PersonalLibrary191.kt` يملك المفضلة والإخفاء؛ `domain/history/WatchHistory191.kt` يملك سلوك سجل المشاهدة المستقل.
- `:feature:favorites` تملك واجهة التطبيق `PersonalLibraryPreferences191` فقط؛ وهي تعتمد على عقد `domain/favorites/PersonalLibraryPersistence191` ولا تستورد SharedPreferences أو Gson.
- `data/repositories/favorites/SharedPreferencesPersonalLibraryStore191` هو موائم التخزين الذي يحفظ المفاتيح القديمة (`f`, `watch_history`, `deleted_items`, `deleted_groups`) وشكل JSON وحدود `apply()`؛ تهيئه App عند جذر التركيب. سجل المشاهدة الاختياري يُمرر عبر منفذ Domain إلى `data/database/WatchHistoryDatabase191.kt` مع التوافق السابق.
- يبقى ربط الشاشة والواجهة القديمة ضمن App؛ اختبار التكامل في Favorites يستهلك Data كمصدر اختبار فقط ولا يضيف اعتماد Data إلى كود الإنتاج للميزة.
- `binding/` يحتوي عقود الربط الخاصة بالميزة.

> ملاحظة: بعض الملفات القديمة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد؛ راجع `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`.
