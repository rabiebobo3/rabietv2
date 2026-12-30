# تسليم متابعة الهيكلة — RabieTV2

## متابعة الحدود بعد التسليم السابق

- أصبحت بوابة Settings المشتركة و`KidsModeDefaults191` في `:core` واختباراتها في Core؛ أزيلت وحدة `:feature:settings` التي كانت مجرد بوابة مشتركة، لا ميزة مستقلة.
- انتقلت `HomePicksPreferences191` إلى Favorites، وانتقل توجيه live/movie/series إلى App composition؛ أزيلت تبعيات Catalogue المباشرة على وحدات المحتوى.
- Main يستهلك عقد مكتبة Favorites المحلي عبر واجهة Main ضيقة، وApp composition يربط التنفيذ؛ لم يعد Main يعتمد على نوع المفضلة مباشرة.
- فحص الرسم الحالي لا يجد حواف اعتماد مباشرة بين ميزات App-host الشقيقة أو بين وحدات Feature المختلفة. هذا إثبات ساكن فقط؛ لا يُغني عن بناء Android.

## الحالة التنفيذية

تُستكمل الهيكلة على الفرع النشط `arena/c2a1f0c0-rabietv2` انطلاقاً من الأساس `c31dd9f`. أدوات البناء وسير GitHub Actions محفوظة. كل نقل ملكية يُرفق بتحديث الجرد وحواجز التحقق، ولا يُنقل أي اعتماد Android إلى Domain لمجرد إكمال شكل الوحدة.

أصبحت وحدات Gradle التالية معرّفة ومتصلة بمالكيها:

- المضيف: `:app`
- الأساس: `:core`, `:core:network`, `:core:lifecycle`
- المجال والبيانات: `:domain`, `:data`
- التشغيل: `:playback`
- الميزات ذات وحدات Gradle: `:feature:live`, `:feature:movies`, `:feature:series`, `:feature:home`, `:feature:login`, `:feature:guide`, `:feature:catalogue`, `:feature:sources`, `:feature:cast`, `:feature:playback`, `:feature:history`, `:feature:favorites`, `:feature:search`, `:feature:downloads`, و`:feature:dlna`.

## ما تغيّر في هذه المتابعة

1. أُزيلت مجلدات Playback الخارجية من `app/build.gradle`; لم يعد App يجمع ملفات من source roots تابعة لـPlayback.
2. بقيت وصلات Android التي تعتمد على الشاشات والموارد والتركيب داخل `app/features/player`. ونُقلت مُحضّرة Media3 العامة `Media3Preparation191` إلى مصدر Playback ليُبنى ضمن `:playback`.
3. أُنشئت `:feature:playback` ونُقلت إليها جلسة ميزة المشغل `PlaybackFeatureSession191` واختبار ملكيتها لكل شاشة؛ صار App يعتمد على هذه الوحدة عند تركيب الشاشة.
4. أُنشئت `:core:lifecycle` لعقود مضيف Android العامة التي تستخدمها طبقة العرض والتركيب. بقيت محولات Activity والـContext المرتبطة مباشرة بمضيف التطبيق في App.
5. أُنشئت `:core:network` لسياسة تطبيع مهلات الشبكة، وربطت بها أداة فحص الوصول HTTP في Data. لا تنقل هذه السياسة تنفيذ Volley أو بروتوكولات M3U/Xtream/Stalker خارج مالكها في Data.
6. أُضيف حارس Gradle `verifyFinalModuleLayout191` لمنع رجوع مصدر Playback إلى source set الخاص بـApp، والتحقق من ملكية player/network/lifecycle والاختبارات.
7. حُدّثت جردات المشروع وحواجز التحقق لتشمل الوحدات الجديدة. جرد المصدر الحالي يعيّن 638 ملف إنتاج/مورد، ولا توجد ملفات إنتاج متبقية في جذر `feature/src/main` القديم.
8. نُقلت حالة الفهرس والعرض إلى `:feature:catalogue`؛ توجيه live/movie/series العابر للميزات يملكه App composition مع اختباره، ولا يعتمد Catalogue مباشرة على وحدات المحتوى.
9. أُنشئت `:feature:sources` لملكية حالة البروتوكولات وتفعيل المصدر، وأُبقيت طوابير Volley وحوارات Android في موائمات App. ونُقل مالك جلسة Cast SDK وجلسة الميزة إلى `:feature:cast`، مع إبقاء جسور الشاشة والخدمة ضمن App.
10. أُنشئت `:feature:guide` لسياسات عرض الصلاة والموقع والطقس. صفّ `PremiumMatchRow152` نُقل إلى `:feature:home` لأنه مستهلك Home الوحيد، وسياسة التنسيق بقيت في Domain؛ أما مورد `premium_tile152` المشترك فنُقل إلى Core UI.
11. أُنشئت `:feature:home` لنقل تفضيلات Home ولقطة الحساب مع اختبارات Robolectric؛ وأُنشئت `:feature:login` لنقل تفضيلات جلسة Login واختبار حفظها ومسحها. إدارة Home picks تخدم Favorites وتملكها الآن وحدة Favorites؛ تبقى الواجهات ومتكاملات Firebase/Activity في App.
12. أزيلت وحدة Updates المستقلة بعد نقل حالة Home وربط نافذتها إلى `:feature:home`، وحالة Login وعقد الاستمرار إلى `:feature:login`. بقيت واجهات التنزيل/التثبيت المضيفة في App وقرارات التحديث المشتركة في Domain؛ لا توجد وحدة Updates فارغة أو اعتماد sibling بين وحدات الميزات.
13. جُمعت إصدارات اعتماديات التطبيق والوحدات في `gradle/libs.versions.toml` بدل تكرار أرقامها داخل ملفات Gradle؛ بقيت إصدارات Gradle وAndroid/Kotlin plugins الحالية دون استبدال.
14. نُقلت ملفات Kotlin الأربعة التي كانت موضوعة تحت `domain/src/main/java` إلى جذر Kotlin المطابق، وأُضيف حاجز يمنع عودة خلط Java/Kotlin.
15. نُقل مخطط رابط Cast الحي مع اختبارات الانحدار إلى `:feature:cast`؛ نُقل نموذجا `RefreshView156` و`ServerItem` إلى `:feature:catalogue` و`:feature:sources` مع اختبارات مملوكة للوحدات.
16. نُقلت واجهتا القدرات `HomeBackgroundAccess191` و`LoginAuthUi191` إلى الوحدات المالكة؛ نقلت متابعةً لاحقة `LoginAuthController191` وحالة المصادقة إلى `:feature:login` مع قارئ قيم Firebase محقون، وبقي ربط الواجهة ومصدر Firebase في App.
17. نُقلت طبقة فتح وسائط DLNA وإعادة التوجيه مع اختبارات HTTP إلى `:feature:dlna`، وأصبحت الوحدة تعتمد على سياسة Domain وسياسة رؤوس Data؛ بقي ربط الشاشة/الجلسة في App.
18. وُسعت `:feature:sources` لتملك مضيف Portal المحايد للوجهة ومنفذ الشاشة، مع اختبار جلسة مستقل. بقيت طوابير Volley وموارد Android وربط مشغل التطبيق في App.
19. اكتملت ملكية DLNA في `:feature:dlna` بنقل تنسيق إرسال الأفلام، مرحّلتي HTTP، جلسة المرحّل، ومحوّل XML واختبار ملكية موارد المرحّل؛ يحتفظ App بربط Activity والشاشة والخدمة.

## حدود المطابقة

هذا لا يعني إزالة `:app` من المعمارية؛ فما يزال يملك 168 موائماً وواجهة مرتبطة بمضيف Android (منها 43 للمصادر، و30 للمشغل، و10 للكتالوج، و9 للـDLNA) إضافة إلى التركيب الرئيسي. هذه الأعداد ليست كلها قابلة للنقل: موائمات Activity والموارد وFirebase وAndroid تبقى في App حسب الحاجة. على سبيل المثال، `SourceRequests191` يحتفظ بطوابير Volley و`ConnectivityManager.NetworkCallback`، بينما `SourceFeatureSession191` يجمع موارد Sources داخل `:feature:sources` ويتلقى مجس Data وcallback التغيير من App composition؛ وتبقى موائمات Android/Volley عند الحد المضيف. كما تبقى واجهة إرسال DLNA وخدمة البث وربط الشاشات والتركيب في App. جميع مجموعات الميزات الـ17 لها وحدة Gradle مالكة، وقد زاد عدد نماذج/عقود/سياسات الميزات المنقولة والمختبرة؛ لكن الشاشات والتكاملات المضيفة تظل في App. ما بقي هو مراجعة أي منطق أعمال غير مستقل مختلط بهذه الموائمات وفصل منافذه قبل نقله، لا نقل bindings آلياً أو لمجرد تقليل عدد ملفات App.

## التحقق

اجتازت الحواجز الثابتة (`verify_architecture_contracts191.py`: 187 عقداً، وجرد الملكية: 638 ملف إنتاج/مورد بلا مالك مجهول، ومدققات Sources وCast وDLNA والمشروع). نجح GitHub Actions run `50871525568` على commit `d1057a6` بعد نقل مضيف Portal وطبقة أفلام DLNA إلى وحدتيهما؛ وشمل بناء Debug كحزمة standalone، اختبارات Debug/Release، بناء Release مع R8، وAndroid Lint. رُفعت APKs وتقارير الاختبارات وLint كـartifacts. حزمة Release باسم `RabieTV2-release-CI-SIGNED-not-an-update` (artifact ID `17469652622`) متاحة من [صفحة تشغيل CI](https://github.com/rabiebobo3/rabietv2/actions/runs/50871525568). تعذّر تنزيلها إلى مساحة العمل لأن رابط التخزين الذي أعاده GitHub انتهى بخطأ EOF؛ لم أُنشئ ZIP بديلاً أو أقدّمه على أنه ملف APK. APK الـRelease موقّع بمفتاح CI مؤقت وليس بمفتاح الإنتاج، لذلك يصلح للتحقق والتجربة وليس كتحديث منشور. لم يُجر اختبار على جهاز فعلي.
