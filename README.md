# Rabie TV2 — v184 PRIVATE / rebuilt

**نسخة184 مُعاد بناؤها وموقّعة للتجربة الخاصة. ليست OTA للمشتركين.**

أُعيدت من مصدر183 الموثق مع جميع وظائف184 الموثقة: endpoint/session ownership، تمريرAPI لكل أنواع الجلب والتشغيل، direct-vs-create_link، صفحات metadata، كاشVOD/series مستقل، صلاحيةindex مستقلة، حمايةsnapshot وrollback، رؤوسMAG، واختبارات الانحدار. ليست مطابقة بالبايت لملف184 المفقود؛ البصمات الجديدة أدناه.

## التنزيل
- [APK184 الموقّع](deliverables/RabieTV2-v184-PRIVATE-release.apk)
- [المصدر الكامل —399ملفاً](deliverables/RabieTV2-v184-PRIVATE-source.zip)
- [تقرير التنفيذ وحدود التحقق](docs/v184-report.md)
- [بيان البصمات والتحقق](deliverables/v184-verification.json)
- [الفروق الكاملة عن183](docs/v184-implementation.patch)

## التحقق الذي نُفّذ من جديد
| الفحص | النتيجة |
|---|---|
| اختبارات التطبيق |571 PASS|
| اختبارات المجال |209 PASS|
| مجموع JUnit |780 PASS /0إخفاق|
| ترجمةKotlin1.9.22/JVM17 وJava |PASS|
| R8 وlintVitalRelease وassembleRelease |PASS|
| apksigner v1/v2 |PASS|
| مطابقة توقيع183 |PASS|
| اختبار Android مع سيرفر المستخدم |لم يُنفّذ بعد|

فحوصات العمارة14fixture و28ملفdata منفصلة عن عددJUnit. موارد الواجهة130ملفاً وCast7 وDLNA10 وoffline6 وcastproxy2 مطابقة بالبايت لـ183؛ سياسة إنقاذ الست ثواني لم تُعدّل.

## الهوية والبصمات
- package:`com.rabie.tv2`، versionCode:`184`.
- versionName:`10.2-portal-cache-private-trial-rebuilt`، minSdk23 / targetSdk34.
- APK:6,513,152بايت، SHA-256:`2262168c7a7830ec85922723ebb53cd8e6da2541f4a672c253b016ded6fa3215`.
- المصدر:2,080,878بايت، SHA-256:`181247c0b1ee2986f415a18de950e08d93b9efdb043bc373022a399710cbcb87`.
- شهادة التوقيع SHA-256:`51b6a7ea651605cc3e46fa74dd581e9250e9c2853ec6a5291ffbd84f2f4cd622`، نفس183.

يُثبّت كتحديث فوق183 دون حذف التطبيق أو مسح البيانات. افتح روابطGit وأنت مسجل بحسابك لأن المستودع خاص. لا تغيير لخادم التحديث أوفرعmain أوworkflows.

## إعادة البناء
أرشيف المصدر مشروعGradle كامل، دون مفاتيح توقيع أوكلمات مرور. معJDK17 وSDK34 وGradle8.5، تُمرّر إعدادات توقيعك عبرRABIE_KEYSTORE/RABIE_STORE_PASSWORD/RABIE_KEY_ALIAS/RABIE_KEY_PASSWORD وفقapp/build.gradle. لا تُستبدل شهادة التطبيق بشهادة جديدة.

لحد ذاكرة البيئة2GB، استُخدم المترجم خارجGradle ثم أُعيدت مخرجاته بعد فحصhash لكل مصدرKotlin. أدوات هذا المسار فيbuild-support، وسجل البناء الكامل فيdocs؛ R8 وJava وlint والتوقيع والتغليف نُفّذت فعلياً بـGradle.
