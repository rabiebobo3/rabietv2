# features/home — الشاشة الرئيسية

- `HomeActivity.kt` — نقطة الدخول (إطار Android فقط) وتفوّض إلى `HomePresentation191`
- `HomePresentation191.kt` — تركيب App وربط المضيف
- `HomeChrome191.kt`، `HomeChromeHost191.kt` — إطار Home البصري وعقد المضيف (داخل `feature/home`)
- `HomePrayer191.kt`، `HomePrayerHost191.kt` — تجربة الصلاة وعقد المضيف (داخل `feature/home`)
- `HomeRows191.kt`، `HomeRowRenderer191.kt`، `HomeRowsHost191.kt` — صفوف الشاشة وعقد المضيف (داخل `feature/home`)
- `HomeMatches191.kt`، `HomeMatchesHost191.kt` — عرض المباريات وعقد المضيف (داخل `feature/home`)
- `HomeAccount191.kt`، `HomeAccountGateway191.kt`، `HomeAccountHost191.kt` — سياسة الحساب، بوابة القراءة، وعقد المضيف (داخل `feature/home`)
- `HomePreferences191.kt` — التفضيلات (داخل `feature/home`)

> ملاحظة: ملفات هذه الميزة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد (انظر `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`، البند 1).
