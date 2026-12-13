# R35 — مواءمة حزم Kotlin/Java مع مواقع الميزات (دفعة واحدة، بدون بناء)

> الحالة: **تعديل مصدر ثابت فقط.** لم يُشغَّل Gradle ولا أي مترجم Kotlin/Android (لا شبكة لتنزيل Gradle 8.5/SDK).
> لا يوجد Debug/Release/R8/Lint/JUnit ولا جهاز. لا تعدّ هذه الدفعة مبنية أو مختبرة حتى تُبنى.

## ما تغيّر فعلاً
- 136 ملفاً في `app/src/main/java` كانت تعلن `package com.rabie.tv2` رغم وجودها في `features/…` أو `core/…` أو `compat/…` أو `application/…`
  أصبحت حزمتها = مسار مجلدها. السجل: `docs/generated/PACKAGE-MOVES-191.json`.
- أُضيفت استيرادات صريحة (≈1100) للرموز التي كانت مرئية ضمنياً بحكم الحزمة المشتركة، وأُعيدت كتابة 161 استيراداً/اسماً مؤهلاً قديماً.
  استُبدل `import com.rabie.tv2.*` في ملفات `application/composition/main` الخمسة باستيرادات صريحة.
- 19 ملف Java منقول: وُسِّعت (33 موضعاً) أعضاء/أنواع package-private إلى `public` لأن الحزمة الواحدة لم تعد تجمعها.
  تعديل وصول فقط (أداة تحليل Tree من JDK)، لا تغيير منطق.
- الاختبارات في `app/src/test` بقيت في حزمتها وأُضيفت لها استيرادات.
- 10 مكوّنات بقيت عمداً في `com.rabie.tv2` لأن أسماءها في `AndroidManifest.xml`/`proguard-rules.pro` (واجهات خارجية يعتمد عليها النظام/المستخدم):
  `LoginActivity, HomeActivity, MainActivity, CrashReportActivity, MyFirebaseMessagingService, CastProxyService143,
  CastOptionsProvider, DlnaCastService, OfflineLibraryActivity148, OfflinePlayerActivity148`.
- لم يُمس: `applicationId`, `versionCode`, مفاتيح SharedPreferences، Manifest، proguard، `domain/` و`data/`.
  لا توجد سلسلة Java ولا مفاتيح مشتقة من أسماء الأصناف (`class.java.name` الوحيد في `CastOptionsProvider` يخص `MainActivity` الباقي).
- لم يُشغَّل `generate-scopes.py` ولا `split-home.py`؛ لم تُنشأ وحدات علوية جديدة.

## حراس جديدة
- `tools/verify_package_directory191.py`: الحزمة = المجلد (عدا القائمة المغلقة أعلاه) ويمنع `import com.rabie.tv2.*`.
- `tools/feature_import_edges191.py` + `docs/generated/FEATURE-IMPORT-EDGES-191.json`: سقف (ratchet) لحواف الاستيراد بين الميزات؛ أي حافة جديدة أو متزايدة تُفشل.

## قبل/بعد
| | قبل | بعد |
|---|---|---|
| ملفات حزمتها ≠ مجلدها | 146 / 390 | 10 / 390 (مقصودة) |
| اقتران الميزات الذي تراه الحراس | 0 أزواج متبادلة (يعدّ `import` فقط) | **10 أزواج متبادلة، 32 حافة** (حقيقية الآن) |

**الاعتمادات لم تُزَل في هذه الدفعة؛ صارت مرئية وقابلة للقياس ومحاصَرة من الزيادة.** الأزواج المتبادلة:
cast↔main, cast↔playback, catalogue↔main, catalogue↔sources, dlna↔main, home↔main, main↔offline, main↔playback, main↔sources, playback↔sources.

## ما لم يُنجز بعد (بترتيب الأولوية)
1. **البناء والاختبار** على CI/جهاز: `./gradlew testDebugUnitTest lint assembleDebug assembleRelease`. أي خطأ ترجمة من هذه الدفعة يظهر هنا أولاً (الأرجح: استيراد ناقص لرمز لم يلتقطه الفحص بالأسماء، أو وصول Java/Kotlin بين حزم).
2. فصل Xtream/Stalker عن `data.sources`: `MainXtream.kt` و`MainStalker*.kt` ما زالت تنشئ ناقلات Volley مباشرة (`VolleyCatalogueTransport`, `VolleyStalkerTransport`)؛ المطلوب عقود صغيرة في `domain` وربط في `application/composition`.
3. كسر الأزواج المتبادلة العشرة بدءاً بـ`sources→main` (55 استيراداً) و`playback→main` (38).
4. 22 كتلة `catch` فارغة تحتاج مراجعة وتسجيل بلا بيانات حساسة.
5. أسماء المجلدات `MainPlayer/MainFailover/MainUi` أصبحت مقاطع حزمة بحروف كبيرة (صالحة لكن غير اعتيادية)؛ إعادة تسميتها تكسر الحراس والوثائق، فأُجّلت.
6. اختبارات دورة حياة المشغّل وCast/DLNA على جهاز حقيقي.
