# features/guide — الدليل (المباريات والصلاة)

- `:feature:guide` يملك `PrayerManager.kt` وموائم الصلاة/الموقع/الطقس والأذان، إضافة إلى سياسة عرض المدن والطقس. يعتمد الموديول صراحةً على Core وDomain، ولا يعتمد على Activity أو App.
- App يركّب خدمات Guide داخل Home عبر منفذ الشاشة في Composition Root؛ موارد وواجهة Home تظل في ملاكها.
- عنصر `PremiumMatchRow152` مملوك لـ`:feature:home` لأنه مستهلك Home الوحيد، وسياسة تنسيقه في Domain؛ مورد `premium_tile152` المشترك مملوك لـCore UI.
- بقية الخطة التاريخية للحزم في `STRUCTURE-REVIEW-R6-AR.md` لا تصف تغييرات هذا الاستخراج الجزئي.
