# features/guide — الدليل (المباريات والصلاة)

- `MatchPolicy153.java` — سياسة المباريات
- `PremiumMatchRow152.kt` — صف عرض المباراة (عرض فقط)
- `PrayerManager.kt` — مواقيت الصلاة

> ملاحظة: ملفات هذه الميزة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد (انظر `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`، البند 1).

- سياسة المباريات `MatchPolicy153` مملوكة لـ `:domain` واختباراتها معه؛ يبقى هنا مدير الصلاة وصف العرض.
