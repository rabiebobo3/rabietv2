# features/login — تسجيل الدخول

- `LoginActivity.kt` — نقطة دخول Android وموائم الموارد والتنقل في App؛ `LoginPresentation191.kt` و`LoginPresentationResources191.kt` — واجهة Login المملوكة لـ`:feature:login` خلف عقد موارد وواجهات مضيف ضيقة.
- `LoginAuthController191.kt`، `LoginPreferences191.kt`، `LoginAuthProviders191.kt`، `LoginNotifications191.kt`، وواجهتا `LoginOfflineEntryAccess191` و`LoginUpdateResultFactory191` — ملكية ميزة Login في `:feature:login`.
- مزوّد Firebase وإشعار الإذن/الاشتراك يعيشان في وحدة Login؛ App ينشئ العرض ويطلب الإذن من الشاشة الظاهرة فقط.
- مفاتيح وملف `fb_session` محفوظة دون تغيير؛ اختبار تكامل العرض يبقى في App، واختبارات سياسة الميزة في `tests/unit/features/login`.
