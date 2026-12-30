# features/updates — التحديثات

- `UpdateBindings191.kt` — حالات تدفّق التحديث (الشاشتان الرئيسية والدخول)
- `LoginActivityUpdates.kt`، `HomeActivityUpdates.kt` — تدفّق التحديث لكل شاشة
- التحقق من الحزمة وهوية التحديث في `core/updates/` (`UpdatePackageVerifier`، `UpdateIdentityPolicy`، `UpdateInput`، `UpdateArchive`)

> ملاحظة: ملفات هذه الميزة تعلن الحزمة `com.rabie.tv2` رغم وجودها في هذا المجلد (انظر `docs/architecture/STRUCTURE-REVIEW-R6-AR.md`، البند 1).
