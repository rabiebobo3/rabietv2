# features/login — تسجيل الدخول

- `LoginActivity.kt` — نقطة الدخول
- `LoginPresentation191.kt` — العرض
- `:feature:login` يملك `LoginAuthController191` و`LoginAuthProviders191` و`LoginUpdateResultFactory191` و`LoginPreferences191`؛ مزود Firebase والإشعارات يتبعان الميزة ولا يحتفظان بواجهة.
- `:feature:login` يملك أيضًا ملف `fb_session`؛ اختبارات القراءة والحفظ والمسح في الوحدة.
- Activity والعرض والإشعارات المرتبطة بمضيف Android ما تزال ضمن `:app`.
