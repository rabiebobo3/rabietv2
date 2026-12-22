# features/guide — الدليل (المباريات والصلاة)

- `:feature:guide` يملك سياسات عرض الموقع والمدينة والطقس. عنصر `PremiumMatchRow152` مملوك الآن لـ`:feature:home` لأنه مستهلك Home الوحيد، وسياسة تنسيقه في Domain؛ مورد `premium_tile152` المشترك مملوك لـCore UI.
- App يركّب عنصر Guide داخل Home عبر اعتماد Gradle صريح من المضيف.
- `PrayerManager.kt` وواجهات الصلاة/الموقع ما تزال موائمات Android داخل App؛ لم تُنقل إلى المكتبة لأنها تعتمد على Activity وخدمات الموقع وتكاملات المضيف.
- بقية الخطة التاريخية للحزم في `STRUCTURE-REVIEW-R6-AR.md` لا تصف تغييرات هذا الاستخراج الجزئي.
