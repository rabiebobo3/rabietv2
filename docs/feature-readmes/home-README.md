# features/home — الشاشة الرئيسية

- `HomeActivity.kt` و`HomePresentation191.kt` ومكوّنات الصفوف/الحساب/الصلاة المرتبطة بالـViews تبقى موائمات Android في App.
- `:feature:home` يملك `HomePreferences191` و`AccountSnapshot191` و`HomeAccountGateway191`؛ بوابة الحساب تقرأ حقول Firebase نفسها وتعيد snapshot محدودًا ولا تكشف `DatabaseReference` للمضيف.
- تركيب `HomeBackgroundAccess191` وGuide/Updates/Downloads والتنقل يبقى في App composition؛ لا تنقل Activity أو مواردها لمجرد تغيير المسار.
- اختبارات التفضيلات تبقى Robolectric؛ لا يُدّعى تنفيذها في الفحوص الساكنة.
