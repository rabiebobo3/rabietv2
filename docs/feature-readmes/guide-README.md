# features/guide — الدليل (المباريات والصلاة)

- `:feature:guide` يملك عنصر عرض المباراة `PremiumMatchRow152` ومورده Android؛ يعتمد على `MatchRowFormatter191` المملوك لـDomain.
- App يركّب عنصر Guide داخل Home عبر اعتماد Gradle صريح من المضيف.
- `PrayerManager.kt` وواجهات الصلاة/الموقع ما تزال موائمات Android داخل App؛ لم تُنقل إلى المكتبة لأنها تعتمد على Activity وخدمات الموقع وتكاملات المضيف.
- بقية الخطة التاريخية للحزم في `STRUCTURE-REVIEW-R6-AR.md` لا تصف تغييرات هذا الاستخراج الجزئي.
