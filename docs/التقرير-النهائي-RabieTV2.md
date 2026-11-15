# 📋 التقرير النهائي — تطبيق RabieTV2

**التاريخ:** 13 نوفمبر 2026 · **الحالة:** v109 مشحونة على Firebase ومؤكدة · **الكود السري الحالي: 109** («5.76-banner»)

---

## 1) بطاقة التطبيق (أرقام مقاسة، لا تخمين)

| البند | القيمة |
|---|---|
| اسم التطبيق الظاهر | Rabietv2 |
| الحزمة | `com.rabie.tv2` |
| versionCode / versionName | **109** / **5.76-banner** (اللوحة مطابقة ✓) |
| الحجم | 12,357,319 بايت (~11.8 MB) |
| SHA-256 (البداية) | `91b99c6e3842c130` |
| minSdk / targetSdk | 21 (أندرويد 5.0) / 34 (أندرويد 14) |
| محرك التشغيل | ExoPlayer (Media3) + محرك NovaPlay المستنسخ 1:1 من NovaPlay 8.42.x |
| البوابة | Stalker Portal (MAC) + Xtream لكل مشترك |
| القاعدة الذهبية | versionCode في اللوحة == versionCode في التطبيق ✓ |
| اللغة/الثيم | عربية · ذهبي `#E8D89A` · بلا أسماء كود في الواجهة |

---

## 2) ملفات كود التطبيق — كلها أساسية (11 ملف Kotlin)

المسار: `RabieTV2-Source/app/src/main/java/com/rabie/tv2/`

| الملف | الحجم | الدور |
|---|---|---|
| **MainActivity.kt** | 323 KB / 2687 سطر | القلب: المشغل الكبير+الصغير، محرك nova9 كامل، بوابات Stalker/Xtream، اللافتات، المفضلة/الترتيب |
| **HomeActivity.kt** | 65 KB | الشاشة الرئيسية، القوائم، تحميل الأصول من Firebase، المصحح |
| **LoginActivity.kt** | 37 KB | الدخول (MAC/Xtream) + **نظام التحديث الذاتي** (23 جزء gzip من اللوحة) |
| **AdminActivity.kt** | 34 KB | لوحة الإدارة المدمجة داخل التطبيق |
| **PrayerManager.kt** | 18 KB | أوقات الصلاة + الأذان |
| **DlnaCastService.kt** | 13 KB | البث إلى الشاشة DLNA (GEANT GN-2500HD PLUS — محمي، id 5150) |
| CrashGuard.kt + CrashReportActivity.kt | 6 KB | حماية الأعطال وتقريرها |
| MyFirebaseMessagingService.kt | 3 KB | إشعارات FCM |
| MemoryManager.kt | 3 KB | إدارة الرام (أجهزة ضعيفة) |
| CastOptionsProvider.kt | 1 KB | تهيئة Cast |

**AndroidManifest.xml:** 4 Activities (Login/Home/Main/CrashReport) + 2 Services (DlnaCast/FCM) + 11 إذناً (INTERNET، REQUEST_INSTALL_PACKAGES للتحديث الذاتي، FOREGROUND_SERVICE_MEDIA_PLAYBACK، WAKE_LOCK، CHANGE_WIFI_MULTICAST_STATE لـDLNA…).

**بنية داخلك تبقى كما هي** — لا نلمس التسميات ولا الأسماء البديلة القديمة.

---

## 3) محرك القنوات الحي (داخل MainActivity) — القواعد النهائية

دورة التشغيل: `playSmart` ← حرس 350ms ← `playStalkerLive` ← `playNovaPlay` ← `novaFetchLink9` (**حرس 60 ثانية** للاتصال القديم) ← `novaBuildQueries9` ← `novaResolve9` (20ث لكل مصدر) ← تشغيل.

| القاعدة | التفصيل |
|---|---|
| حرس 60 ثانية | بوابة واحدة داخل `novaFetchLink9` — السرفر يحرس الاتصال القديم، لا طلب قبل انتهاء الدقيقة |
| النقر الموحد (v108 ✓) | نقرة القائمة الجانبية = نقرة القائمة الرئيسية حرفياً؛ نقرة على القناة العاملة = تكبير فقط، أبداً رابط جديد |
| 429/458/401/403 | اتصالات 3ث/5ث ×2 ثم تجديد جلسة — بلا سباق سريع (يحرم المقعد) |
| تجديد وصلة | كل 12 ثانية، بحد 4 محاولات |
| HD→SD | تبديل تلقائي عند العطل — سليم |
| اللافتات (v109 ✓) | ⏳ جاري تجهيز الرابط ← 📡 السرفر: host ← ⛔ الخطأ — بوبات التقارير الكبيرة حذفت بقرارك |

---

## 4) الخادم (Firebase RTDB) — خريطة اليوم

| المسار | المحتوى | الحالة |
|---|---|---|
| `updates/rabie_tv2/meta` | vc109 · 23 جزء · رسالة v109 | ✓ الحالية |
| `updates/rabie_tv2/part_0..22` | b64 لأجزاء gzip من الحزمة | ✓ إعادة تجميعها اليوم = تطابق بايت-ببايت |
| `updates/rabie_tv2/assets/` | `src_b64` (520,908 حرف = المصدر الكامل المضغوط) + `mosque_bg` + `adhan` + `namemap` + `bg_1/2/3` + `bokeh_bg` | ✓ فكّت وتحققت اليوم |
| `users/` | 7 مشتركين: karim · barendji · yousef · azdine · omar · ahmed · yoyou | ✓ |
| `sessions` · `servers` · `app_apk` · `settings` | موجودة | ✓ |
| `updates/rabie_tv2pro/meta` | **null اليوم** (كان vc2) | ⚠️ لو تحتاج Pro نرفعها من جديد |

**سيرفرات المشتركين (الحقيقة من اللوحة):** omar→server7 (204.52.191.12 · 00:1A:79:75:4D:00) · yousef→server9 · azdine→server14 · barendji→server 4 · سيرفر اختبارك الشخصي: `apksmart.dino.ws:80/c/` + MAC `00:1A:79:C5:BB:C2`.

---

## 5) ملفات مساحة العمل — **الأساسية** (لا تُمس)

| الملف/المجلد | الحجم | لماذا أساسي |
|---|---|---|
| `RabieTV2-Source/` | 2 MB | شجرة vc109 كاملة جاهزة للبناء (استرجعت من Firebase اليوم ✓) |
| `src_backup_v109/` | 1 MB | النسخة الاحتياطية المحلية المرجعية لآخر إصدار |
| `deliverables/RabieTV2-v109-banner.apk` | 11.8 MB | **الحزمة الحالية** — أُعيد بناؤها اليوم من أجزاء Firebase، sha مطابق |
| `deliverables/Rabie-Admin-v1.7.1-apps.apk` | 3 MB | لوحة الإدارة (vc9) الحالية |
| `deliverables/build-rabie-tv2.yml` + `build-rabie-admin.yml` | 527 KB | الـworkflow الخاص بـGitHub Actions للبناء السحابي |
| `setup_env.sh` + `restore_env.sh` | 4 KB | إعادة بناء بيئة JDK17+Android SDK (تنبخر من /var/tmp كل جلسة) |
| `uploads/LiveActivity.kt.txt` | 255 KB | مصدر NovaPlay 8.42.x **الذهبي** — المرجع الذي استنسخنا منه المحرك |
| `build_src/admin_src/` | ~1 MB | مصدر لوحة الأدمن — التعديل عليها هنا فقط |
| `build_logs/tv2_build119b_v109banner.log` | ~3 KB | لوغ آخر بناء ناجح (v109) |
| الدلائل الخمسة: README_التعليمات · دليل_لوحة_الإدارة · دليل_إدارة_المشتركين · دليل_التحديثات_والإشعارات · كيف_ترسل_تحديث | ~80 KB | توثيق تشغيلي يعود إليك |

---

## 6) ملفات مساحة العمل — **غير الأساسية** (مرجعية/قديمة — حذفها بقرارك فقط)

| الملف/المجلد | الحجم | ليه موجود / ليه قابل للحذف |
|---|---|---|
| `src_backup_v62…v108` (32 مجلداً) | ~33 MB | نسخ احتياطية قديمة — المرجع أصبح Firebase + v109 محلياً |
| `uploads/` الصور (لقطات تقارير وأخطاء قديمة 8–12 نوفمبر) | ~47 MB | تقارير عولجت وانتهت قصتها — عدا `LiveActivity.kt.txt` (أساسي) |
| `design_previews/` | 35 MB | تصاميم PNG عرضتها عليك سابقاً |
| `Unselected files/` | 10 MB | صور المقترحات التي لم تخترها |
| `NovaPlay-v4.0-NovaCore.apk` + `NovaPlay_v4_NovaCore.yml` | 12 MB | مرجع النسخة الأصلية — المعلومة المستخرجة منها داخل `LiveActivity.kt.txt` |
| `Rabie-Pro-v138-SmartLoad.apk` + `.yml` | 12 MB | إصدار قديم من المشروع الآخر |
| `NovaKt-Source/` + `NOVAKT_STATUS.md` | 6 MB | مشروع تجريبي متوقف |
| `NovaPlay-Kotlin-Source/` | 4 MB | مصدر مستخرج مكرر (الكافي في LiveActivity.kt.txt) |
| `RabieTV3-Source/` | <1 MB | مشروع آخر غير نشط |
| `flutter_src/` + `Rabie_Flutter_v1.yml` + `gen_flutter_workflow.py` | ~1.2 MB | تجربة Flutter ملغاة |
| `home_preview.html` · `icon_master.png` · `معاينة_الأيقونة_الجديدة.png` | ~1.1 MB | معاينات تصميم قديمة |
| `image-search/` (لقطات ياسين) · `study_ultimate_iptv.md` · `دراسة-تطبيقات-IPTV.md` | ~1 MB | دراسات مقارنة — خفيفة، مرجعية |
| `assets_tv/mosque_bg.jpg` | ~1 MB | موجود أصلاً في Firebase assets |
| `firebase_import_v2.json` · `build_src/MainActivity_full.java` · `MainActivity_v2.java` · `fixkt*.py` · `compress_assets.py` | ~2 MB | سكريبتات ونسخ قديمة من أيام الصيانة |
| `build_logs/` القديمة (v115b/c/d، v116، v116c) | ~15 KB | يكفي لوغ v109 |

---

## 7) ⚠️ حادثة اليوم (مثبتة للقاعدة الدائمة)

مساحة العمل بلغت **143 MB / 1153 ملف — فوق سقف الحفظ 128 MB**، فأوقفت اللقطة: حزمة v109 طاحت من `deliverables/` والشجرة رجعت لحالة قديمة (المرة 12 لنمط الانقطاع). **الاسترجاع تم من Firebase (المصدر الحقيقي):** الشجرة ✓ · src_backup_v109 ✓ · الحزمة أُعيد تجميعها من part_0..22 وشا256 مطابق ✓.

**التوصية:** تنظيف عناصر الجدول رقم 6 يحرر **~120 MB** وينزل المساحة إلى **~23 MB** تحت السقف — ينتهي خطر الانقطاع نهائياً. لا أحذف شيئاً بدون إشارتك.

---

## 8) خط الإصدارات (المحفوظ) — من الأساس إلى اليوم

| الإصدار | الاسم | الصفة |
|---|---|---|
| v55/v57 | الأساس | كان يعمل |
| v62 | — | بدء العطل (مقعد واحد/حرس السرفر) |
| v102 | 5.69-novaengine | محرك NovaPlay كامل — أول نجح مؤكد منك |
| v103–v107 | novaswitch→onegate | سلسلة التشخيص: صبر، حرس 60ث، بوابة واحدة |
| v108 | 5.75-sametap | **النقر الموحد — نجح ✓ (قرارك أنت)** |
| **v109** | **5.76-banner** | **الحالية: حذف بوبات التقارير → لافتات ⏳/📡** |

**ما قبلها:** 4 طلبات — Cast 3xx ✓ · تحديث-اللوحة ✓ · مشغل موحد ✓ · تحميل بأسلوب UltimateIPTV ❓ (بانتظار اختيارك) · Chromecast/الصوت موقوفان بقرارك · رفضت نهائياً (لا نقترحها ثانية): P2P، Termux، Cloudflare، VPS مدفوع، سحب روابط ياسين، «مباريات اليوم»، الرجوع الكامل للسكة القديمة للقنوات.

---

## 9) الخلاصة في سطرين

**التطبيق v109 شاحن ومثبت ومؤكد على Firebase، ومصدره الكامل محفوظ ثلاث مرات** (Firebase src_b64 + شجرة العمل + src_backup_v109). **الأساسي = 11 ملف Kotlin + شجرة vc109 + الحزمتان في deliverables + الأدوات والدلائل — والباقي (~120 MB) أرشيف قابل للتنظيف بقرارك** حتى يبقى الحفظ تحت السقف ولا يعود الانقطاع.
