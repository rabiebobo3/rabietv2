# features/catalogue — الفهرس
- `store/` — تحليل JSON وسلامة البيانات والتخزين على القرص وجلسة الفهرس
- `screen/` — ربط الشاشة: جلسة الفهرس والترتيب والتحديث والذاكرة الذكية
- `feature/catalogue/.../features/player/binding/PlaybackCatalogueAccess191.kt` — عقد محايد للمنصة يحدد فقط قيم الكتالوج التي يستهلكها مشغّل App.
- طابور الطلب وgeneration identity يصلان عبر `CatalogueSourceRuntimeAccess191`، المملوك لوحدة Sources. لا تضيف Catalogue اعتماد Gradle على Sources؛ App composition يكيّف المالك الواحد ويحقن capability في screen bindings.
