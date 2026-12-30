# features/dlna — البث إلى أجهزة DLNA
- `control/` — بروتوكول التحكم: الأوامر والنقطة الطرفية وSOAP.
- `live/` — البث المباشر والـproxy وHTTP relay؛ يملك `DlnaServiceSessionOwner191` موارد Wake/Wi-Fi والبيانات الوصفية. خدمة Android وقرارات foreground تبقى في App.
- `movie/` — بث الأفلام: relay وXML وربط الواجهة.
- `media/` — فتح روابط الوسائط مع إعادة التوجيه المحدودة.
- اختبارات HTTP relay وRobolectric لمالك موارد الخدمة موجودة مع اختبارات `:feature:dlna`، لا ضمن اختبارات App.
