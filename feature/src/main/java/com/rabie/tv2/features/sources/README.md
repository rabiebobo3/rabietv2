# features/sources — مصادر المحتوى
- `stalker/` — مصادر MAC/Stalker: الجلسة، الفهرس، البث المباشر، المسلسلات، وفهرس Ultimate
- `xtream/` — مصادر Xtream Codes
- `m3u/` — قوائم M3U
- `servers/` — إدارة السيرفرات والتبديل التلقائي عند الفشل (`MainServers`, `MainFailover`)
- عقود Xtream مفصولة حسب سير العمل في `binding/`: الطلبات، الكتالوج، والحلقات؛ يبقى العقد التجميعي للتوصيل في Composition Root.
- محلل CSV السحابي `CloudServerCsvParser191` مملوك لـ `:domain` واختباراته هناك؛ هذا المجلد يحتفظ بربط الشاشة ومهايئات الشبكة.
