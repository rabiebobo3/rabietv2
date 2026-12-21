# features/login — تسجيل الدخول

- `LoginActivity.kt` — نقطة الدخول
- `LoginPresentation191.kt` — العرض
- `LoginAuthController191.kt`، `LoginAuthProviders191.kt` — تدفّق المصادقة ومزوّدوها (ما يزالان ضمن App لارتباطهما بتكامل Firebase ومضيف التطبيق).
- `:feature:login` يملك `LoginPreferences191` وملف `fb_session`؛ اختبارات القراءة والحفظ والمسح في الوحدة.
- Activity والعرض والإشعارات المرتبطة بمضيف Android ما تزال ضمن `:app`.
