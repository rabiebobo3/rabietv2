# حدود المشروع الحالية — RabieTV2 / 191

> هذا المرجع يصف حدود المصدر الحالية، لا خط أساس r3 التاريخي. قائمة وحدات Gradle الكاملة في [`STRUCTURE-4-CURRENT-STATUS-AR.md`](STRUCTURE-4-CURRENT-STATUS-AR.md) والرسم المصدري في `docs/generated/GRADLE-MODULE-DEPENDENCIES.md`.

- `:domain`: سياسات ونماذج Kotlin/JVM؛ لا يعتمد على Android أو App أو Data أو Firebase أو UI. حراس الوحدة وحدود الإنتاج موصوفة في `domain/build.gradle` و`gradle/architecture-boundaries.gradle`.
- `:data`: محولات الشبكة وفك الاستجابات والتخزين؛ يعتمد إنتاجيًا على `:domain` و`:core:network`، ولا يعتمد على `:app`.
- `:core`, `:core:lifecycle`, `:core:network`, `:core:screen-state`: عقود ومرافق مشتركة بحدود Gradle منفصلة؛ لا تجعل Core مالكًا لتدفقات ميزة كاملة.
- `:playback` و`:feature:playback`: ملكية جلسة التشغيل المشتركة وتكامل الميزة؛ حافظ على مالك اللاعب والأسطح ولا تنشئ مشغلًا ثانيًا عند التنقل.
- `:feature:*`: وحدات فعلية تسجلها `settings.gradle`. كل وحدة تعلن تبعياتها واختباراتها في `build.gradle` الخاص بها؛ لا تستنتج استقلالها من اسمها، ولا تضف اعتمادًا بين ميزتين دون عقد واتجاه ملكية مبرر.
- `:app`: مضيف Android وComposition Root لربط الوحدات والـadapters؛ يمكنه استهلاك واجهة ميزة عامة ضيقة مثل `PersonalLibraryAccess191`، لكن لا يستورد تنفيذات الميزة الشقيقة مباشرة. لا يُسمح لـDomain أو Data بالاعتماد عليه.
- `verifyProjectOrganization` يراجع ملكية ملفات الإنتاج وجردها. جرد `docs/generated/PROJECT-FILES.tsv` لا يثبت وحده صحة compilation أو السلوك.

آخر تحليل لمصدر إعداد Gradle في 2026-12-20 سجل 23 وحدة و54 تصريح اعتماد مشروع مباشر، بلا دورات أو حواف إنتاجية ممنوعة. هذا تحليل ساكن للتصريحات وليس resolved Gradle graph ولا نتيجة build. لا توجد أوامر Java/JDK أو `kotlinc` في بيئة التنفيذ الحالية، لذلك لم يُجرَ Android build أو JVM test.

الحراس المصدرية تكمل compilation والاختبارات ولا تستبدلها. يبقى قبول الهاتف وAndroid TV والريموت وCast وDLNA شرطًا منفصلًا قبل إعلان النسخة النهائية.

## Catalogue search snapshot ownership (r3 repair)

`presentation/catalogue/CatalogueScreenState<T>` now owns the search-active flag and the one-time pre-search item snapshot. `MainSearch` starts/restores the snapshot, while `MainNavigation` clears it when changing catalogue mode and `MainOrder` reads the owner flag to avoid persisting filtered order. The Activity no longer stores `isSearchActive` or `originalItemsForSearch`. The search coordinator, voice request identity, filtering rules, delayed playback, and Android rendering remain in their existing owners. Verification is partial: the state class and an isolated contract harness compiled/executed with `kotlinc`; Android/Gradle integration remains blocked by the unavailable Gradle 8.5 distribution and Android SDK.
