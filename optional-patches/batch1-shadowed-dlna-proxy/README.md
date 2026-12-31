# الدفعة 1 (غير مُطبَّقة): إزالة امتداد `dlnaStartProxy` المظلَّل

## الدليل
- `MainActivity.kt:908` يعرّف العضو `dlnaStartProxy()`، و`MainDlna.kt:78` يعرّف الامتداد `MainActivity.dlnaStartProxy()` بجسم **مطابق** حرفيًا (قارنتهما بعد توحيد المستقبِل).
- في Kotlin يسبق العضو الامتداد عند تطابق الاسم والتوقيع، فالامتداد لا يُستدعى أبدًا. المستدعي الوحيد `MainDlna.kt:143`، ولا مراجع في Java أو الاختبارات أو `MainDlnaKt`.
- النتيجة: حذف الامتداد لا يغيّر ما يُنفَّذ. ولا يحذف ميزة.

## ما تفعله الرقعة
1. تحذف الامتداد (20 سطرًا) من `MainDlna.kt`.
2. تُفرغ قائمة الاستثناءات `KNOWN_SHADOWED_EXTENSIONS` في `ArchitectureGuardsTest` فيصبح الحارس صارمًا.

## لماذا لا تُطبَّق تلقائيًا
تعديل Kotlin لم أستطع ترجمته هنا. جرّبت منطق الحارس على نسخة مطبَّقة فيها الرقعة (تمر)، لكن الترجمة والاختبارات الكاملة وتجربة DLNA على جهاز يجب أن تتم عندك.

## التطبيق والتراجع
```
git apply optional-patches/batch1-shadowed-dlna-proxy/batch1.patch
./gradlew :app:testDebugUnitTest :app:testReleaseUnitTest :app:assembleRelease :app:lintDebug
git apply -R optional-patches/batch1-shadowed-dlna-proxy/batch1.patch   # للتراجع
```
نقل منطق البروكسي نفسه إلى ميزة DLNA بندٌ منفصل (انظر `docs/history/CLOSURE-PLAN.md` بند 1): `@Synchronized` على العضو يقفل `this` (MainActivity)، أما الدالة العلوية فتقفل صنف الملف، فيلزم `synchronized(this)` للحفاظ على هوية القفل.
