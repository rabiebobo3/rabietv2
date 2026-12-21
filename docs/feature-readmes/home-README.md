# features/home — الشاشة الرئيسية

- `HomeActivity.kt` — نقطة الدخول (إطار Android فقط) وتفوّض إلى `HomePresentation191`
- `HomePresentation191.kt`، `HomeChrome191.kt` — العرض والإطار البصري
- `HomeRows191.kt`، `HomeMatches191.kt`، `HomePrayer191.kt` — صفوف الشاشة والمباريات والصلاة
- `HomeAccount191.kt`، `HomeAccountGateway191.kt` — الحساب
- `:feature:home` يملك `HomePreferences191` و`AccountSnapshot191` مع اختبارات Robolectric خاصة بالوحدة.
- تبقى Activity والعرض وموائمات Android المضيفة في `:app`؛ لا تُعدّ هذه الملفات منقولة إلى المكتبة.
