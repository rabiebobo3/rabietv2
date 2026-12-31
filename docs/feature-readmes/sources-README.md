# features/sources — مصادر المحتوى
- `stalker/` — مصادر MAC/Stalker: الجلسة، الفهرس، البث المباشر، المسلسلات، وفهرس Ultimate
- `xtream/` — مصادر Xtream Codes
- `m3u/` — قوائم M3U
- `servers/` — إدارة السيرفرات والتبديل التلقائي عند الفشل (`MainServers`, `MainFailover`)
- عقود Xtream مفصولة حسب سير العمل في `binding/`: موارد الطلب المحايدة، الطلبات، الكتالوج، الحلقات، والعقد التجميعي كلها مملوكة لوحدة Sources؛ تنفيذ Volley يبقى في App composition.
- تملك `:feature:sources` جلسة الشاشة `session/SourceFeatureSession191` ومجمّع حالة البروتوكول وموارد `servers/SourceRequests191` و`ServerScreenResources191`. يحقن App مجس الوصول للشبكة وcallback تبديل المصدر، ويغلق الجلسة عند إنهاء الشاشة؛ لا يحتفظ مالك الطلبات بـActivity أو View.
- تملك Sources أيضًا عقد الوصول الضيق الذي تستخدمه Catalogue لمعرّف الطلب والطابور؛ لا تعتمد وحدة Catalogue على وحدة Sources، ويُحقن العقد عبر App composition. App يبقي على واجهة رفيعة `SourceRequestAccess191` لبقية ميزات App، ويربطها عبر `SourceRequestAccessAdapter191`؛ كما تبقى موائمات النقل الخاصة بـVolley عند حد App.
