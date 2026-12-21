# features/updates — التحديثات

- `:feature:updates` يملك حالات Home/Login المستقلة عن Android و`LoginContinuation191` مع اختبارات JVM.
- `UpdateBindings191.kt` وتدفّق الشاشة في `LoginActivityUpdates.kt` و`HomeActivityUpdates.kt` تبقى موائمات App لأنها تعتمد على مضيف النوافذ وFirebase والموارد.
- التحقق من الحزمة وهوية التحديث في `core/updates/` (`UpdatePackageVerifier`، `UpdateIdentityPolicy`، `UpdateInput`، `UpdateArchive`).
