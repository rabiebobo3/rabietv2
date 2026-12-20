# features/cast — Chromecast
- `live/` — بث القنوات المباشرة: المصدر والتسليم والتبديل
- `service/` — خدمة البروكسي ومزوّد خيارات Cast (مذكوران في AndroidManifest بالاسم)
- مالك أجيال طلبات البروكسي `CastProxySessionOwner191` نُقل إلى `:domain` واختباراته معه؛ الخدمة هنا adapter Android.
- `ui/` — ربط الواجهة (`MainCast`)
