# دليل تتبّع الأخطاء وإصلاحها

## 1) كيف تعرف مكان الخطأ
**عطل يوقف التطبيق**: تظهر شاشة التقرير (`CrashReportActivity`) وتحتوي على:
1. أثر العطل الكامل (اسم الملف والسطر).
2. قسم «الأخطاء المبتلَعة الأخيرة»: أخطاء لم توقف التطبيق لكنها قد تكون سبب العطل أو الخلل.

كل سطر في هذا القسم بالشكل: `عدد× الملف:السطر الدالة — نوع الخطأ: الرسالة`
مثال: `42x MainXtream.kt:97 loadLive — SocketTimeoutException` ← افتح `features/sources/xtream/MainXtream.kt` عند السطر 97.

**خطأ لا يوقف التطبيق** (ميزة لا تعمل): في نسخة debug شاهد `Logcat` بالوسم `RabieTV2`. أي `catch` كان يتجاهل الخطأ بصمت صار يمر عبر `core/diagnostics/Diag.java` (سجل محدود الحجم، لا يغيّر السلوك ولا يرمي استثناءً).

## 2) خريطة: الميزة ← مكان الكود
| الميزة | المجلد / الملف |
|---|---|
| تسجيل الدخول | `features/login/LoginActivity.kt` |
| الشاشة الرئيسية | `features/home/HomeActivity.kt` |
| القوائم والواجهة الرئيسية والبحث | `features/main/ui/`, `features/main/navigation/`, `features/main/runtime/`، والمحوّلات في `presentation/adapters/` |
| مصادر MAC / Stalker | `features/sources/stalker/` |
| مصادر Xtream | `features/sources/xtream/MainXtream.kt` |
| قوائم M3U | `features/sources/m3u/MainM3u.kt` |
| إدارة السيرفرات والتبديل التلقائي | `features/sources/servers/` |
| تحديث الفهرس والترتيب | `features/catalogue/screen/MainRefresh.kt`, `MainOrder.kt` |
| الذاكرة المؤقتة الذكية | `features/catalogue/screen/MainSmartCache.kt` |
| المشغّل والجودة والاسترجاع | `features/playback/player/`، الاسترجاع `playback/recovery/`، التجمّد وheartbeat `playback/smart/`، وسياساتها في `domain/playback/` |
| Chromecast | `features/cast/` (`live/` `service/` `ui/`)، `castproxy/` |
| DLNA | `features/dlna/` (`control/` `live/` `movie/` `media/`) |
| التحميل دون اتصال | `features/offline/` (`ui/` `core/`) |
| المباريات ومواقيت الصلاة | `features/guide/` |
| تحديث التطبيق | `core/updates/`, `features/updates/` |
| التقارير عند العطل | `application/CrashGuard.kt`, `CrashReportActivity.kt` |
| إشعارات Firebase | `application/MyFirebaseMessagingService.kt` |

## 3) قاعدة الإصلاح الآمن
- اكتب أو شغّل اختبارًا يعيد الخطأ أولًا (`./gradlew :app:testDebugUnitTest`).
- غيّر سطرًا أو دالة واحدة في كل مرة، ثم أعد الاختبارات.
- لا تحذف `catch` أو ميزة لإخفاء خطأ: عالج السبب، أو اترك `Diag.swallowed(e)` ليبقى الأثر.
- لا تعدّل ملفات الطلبات والمصادقة (`sources/stalker/`, `sources/xtream/`) دون اختبار على جهاز ومزوّد فعلي.

## 4) قراءة الأعطال في نسخة release
اسم الملف في الأثر حقيقي، أما أسماء الدوال والأصناف فمعتَّمة وأرقام الأسطر قد تتغير بعد التضمين. استعمل `mapping.txt` المطابق لنفس البناء مع `retrace`. استدعاءات `Log.d` تُحذف في release، فسجل `Diag` يظهر في تقرير العطل لا في Logcat.
