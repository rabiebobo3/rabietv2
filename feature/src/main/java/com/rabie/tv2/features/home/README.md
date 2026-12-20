# features/home — الشاشة الرئيسية

- `HomeActivity.kt` — نقطة الدخول (إطار Android فقط) وتفوّض إلى `HomePresentation191`
- `HomePresentation191.kt`، `HomeChrome191.kt` — العرض والإطار البصري
- `HomeRows191.kt`، `HomeMatches191.kt`، `HomePrayer191.kt` — صفوف الشاشة والمباريات والصلاة
- `HomeAccount191.kt`، `HomeAccountGateway191.kt` — الحساب
- `HomePreferences191.kt` — التفضيلات

> ملاحظة: ملفات هذه الميزة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد (انظر `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`، البند 1).
