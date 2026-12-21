# تسليم متابعة الهيكلة — RabieTV2

## الحالة التنفيذية

تُستكمل الهيكلة على الفرع النشط `arena/c2a1f0c0-rabietv2` انطلاقاً من الأساس `c31dd9f`. أدوات البناء وسير GitHub Actions محفوظة. كل نقل ملكية يُرفق بتحديث الجرد وحواجز التحقق، ولا يُنقل أي اعتماد Android إلى Domain لمجرد إكمال شكل الوحدة.

أصبحت وحدات Gradle التالية معرّفة ومتصلة بمالكيها:

- المضيف: `:app`
- الأساس: `:core`, `:core:network`, `:core:lifecycle`
- المجال والبيانات: `:domain`, `:data`
- التشغيل: `:playback`
- الميزات ذات وحدات Gradle: `:feature:live`, `:feature:movies`, `:feature:series`, `:feature:guide`, `:feature:catalogue`, `:feature:sources`, `:feature:cast`, `:feature:player`, `:feature:favorites`, `:feature:search`, `:feature:downloads`, و`:feature:dlna`.

## ما تغيّر في هذه المتابعة

1. أُزيلت مجلدات Playback الخارجية من `app/build.gradle`; لم يعد App يجمع ملفات من source roots تابعة لـPlayback.
2. بقيت وصلات Android التي تعتمد على الشاشات والموارد والتركيب داخل `app/features/player`. ونُقلت مُحضّرة Media3 العامة `Media3Preparation191` إلى مصدر Playback ليُبنى ضمن `:playback`.
3. أُنشئت `:feature:player` ونُقلت إليها جلسة ميزة المشغل `PlaybackFeatureSession191` واختبار ملكيتها لكل شاشة؛ صار App يعتمد على هذه الوحدة عند تركيب الشاشة.
4. أُنشئت `:core:lifecycle` لعقود مضيف Android العامة التي تستخدمها طبقة العرض والتركيب. بقيت محولات Activity والـContext المرتبطة مباشرة بمضيف التطبيق في App.
5. أُنشئت `:core:network` لسياسة تطبيع مهلات الشبكة، وربطت بها أداة فحص الوصول HTTP في Data. لا تنقل هذه السياسة تنفيذ Volley أو بروتوكولات M3U/Xtream/Stalker خارج مالكها في Data.
6. أُضيف حارس Gradle `verifyFinalModuleLayout191` لمنع رجوع مصدر Playback إلى source set الخاص بـApp، والتحقق من ملكية player/network/lifecycle والاختبارات.
7. حُدّثت جردات المشروع وحواجز التحقق لتشمل الوحدات الجديدة. جرد المصدر الحالي يعيّن 630 ملف إنتاج/مورد، ولا توجد ملفات إنتاج متبقية في جذر `feature/src/main` القديم.
8. نُقلت حالة الفهرس والعرض والـdispatch الخاصة بـCatalogue إلى `:feature:catalogue`، وتُنقل اختبارات dispatch والملكية معه؛ تبقى موائمات Activity وواجهات binding في App.
9. أُنشئت `:feature:sources` لملكية حالة البروتوكولات وتفعيل المصدر، وأُبقيت طوابير Volley وحوارات Android في موائمات App. ونُقل مالك جلسة Cast SDK وجلسة الميزة إلى `:feature:cast`، مع إبقاء جسور الشاشة والخدمة ضمن App.
10. أُنشئت `:feature:guide` كمالك Android UI لصفّ مباريات Guide المشترك، ونُقل إليه `PremiumMatchRow152` ومورده؛ يعتمد على Domain للتنسيق فقط، ويُركّبه App دون ربط الميزة بموارد المضيف.

## حدود المطابقة

هذا لا يعني اكتمال العزل لكل ميزة. ما يزال `:app` يملك التركيب وواجهات Main، ونحو 45 موائماً للمصادر، و30 موائماً للمشغل، و11 للكتالوج، إضافة إلى home/login/guide/updates وموائمات Cast. وحدات catalogue/sources/cast تملك الآن الحالات والسياسات/الجلسات المستقلة، لا جميع شاشاتها. المتبقي هو استخراج واجهات الميزات المتوافقة تدريجياً خلف عقود واضحة، ثم مراجعة اعتماد composition graph على Main. لا تُنقل ملفات Activity أو الموارد شكلياً إلى مكتبة مع إبقاء اعتماد عكسي على App.

## التحقق

اجتازت هذه الدفعة فحوص الملكية الثابتة، ثم نجح GitHub Actions run `50802340994` على commit `deeb464`: بناء Debug وRelease/R8، اختبارات الوحدة بما فيها وحدات catalogue/sources/cast، وAndroid Lint. رفع CI ملفي `RabieTV2-debug-CI-standalone` و`RabieTV2-release-CI-SIGNED-not-an-update` مع تقارير الاختبار وLint. توقيع Release مؤقت للاختبار وليس مفتاح الإنتاج. هذا تحقق بناء/اختبارات آلي؛ لا يدّعي تحققاً على جهاز فعلي. أدوات البناء محفوظة، ولم يُثبّت JDK أو SDK محلياً.
