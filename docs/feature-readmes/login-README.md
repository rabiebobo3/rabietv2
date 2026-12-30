# features/login — تسجيل الدخول

- `LoginActivity.kt` و`LoginPresentation191.kt` — نقطة الدخول وربط واجهة Android في `:app`.
- `LoginAuthController191.kt`، `LoginPreferences191.kt`، `LoginAuthProviders191.kt`، `LoginNotifications191.kt`، وواجهتا `LoginOfflineEntryAccess191` و`LoginUpdateResultFactory191` — ملكية ميزة Login في `:feature:login`.
- مزوّد Firebase وإشعار الإذن/الاشتراك يعيشان في وحدة Login؛ App ينشئ العرض ويطلب الإذن من الشاشة الظاهرة فقط.
- مفاتيح وملف `fb_session` محفوظة دون تغيير؛ اختبار تكامل العرض يبقى في App، واختبارات سياسة الميزة في `tests/unit/features/login`.
