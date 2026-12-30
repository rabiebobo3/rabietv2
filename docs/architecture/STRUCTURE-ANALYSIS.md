# تحليل البنية المتبقية (نسخة مصحَّحة، r3)

القياسات فحص نصي للمصدر بسكربتات محفوظة في `tools/` (أعد تشغيلها من جذر المصدر). لا بناء ولا تشغيل ولا اختبارات في هذا التحليل. وهي تصحّح قياس r2 السابق.

## 1) MainActivity: ماذا تملك فعلًا
`python3 tools/measure_main_activity.py` يعدّ تصريحات `var/val` في العمق الأول من صنف `MainActivity` (358 تصريحًا) ويصنّفها:

| الفئة | العدد | المعنى |
|---|---|---|
| موجّهات (`get()`/`set()`) | 253 | لا حقل خلفي في MainActivity؛ تحيل إلى مالك آخر: `screenViews191` 86، `novaSession191` 41، `recoverySession191` 27، `smartPlayback191` 23، `playbackResources191` 21، `this` 12 (فحوص جاهزية ومشتقات)، `catalogueStore191` 9، `failoverState` 8، `catalogueScreenState` و`stalkerSessionState` 6 لكل منهما، `playbackLinkCache191` 5، `screenPreferences191` 4، `sourceRuntime191` 3، `catalogueRefreshState191` 2 |
| مفوَّضات (`by`) | 10 | منسّقات مستقلة (`screenLifecycle191` وغيرها) |
| `lateinit` | 10 | تُفحَص بـ `::x.isInitialized` (75 فحصًا في app، منها 9 على خصائص MainActivity) |
| **حقول حالة خام (حقل خلفي)** | **79** | تتضمن حالة وموارد ومراجع؛ يلزم تصنيف كل حقل بمستهلكيه قبل اعتباره استخراجًا آمنًا |

لذلك **رقم «73 عضوًا» في r2 غير صحيح** ولا يُعتمد. الحالة التي لا مالك لها بعد: 79 حقلًا خلفيًا و10 `lateinit` (ليست كلها حالة منطقية؛ تتضمن موارد وحقول تنسيق)، موزعة على مجموعات (انظر `docs/history/CLOSURE-PLAN.md`). لا يوجد `@Volatile` في MainActivity نفسها.
- دوال الأعضاء في العمق الأول: 18.
- أصناف متداخلة: 10 (`Ch` و`Server` و`XtreamCallback` و`ServerItem` و`RefreshView156` والمحوّلات الخمسة `FullSideAdapter` و`GroupAdapter` و`ItemAdapter` و`ManageAdapter` و`ServerAdapter`).
- دوال امتداد على MainActivity: 332 دالة وفق القياس الحالي؛ موزعة على ملفات الميزات.

## 2) الاستدعاء المتبادل ≠ دورات اعتماد Gradle
- **رسم اعتماد Gradle غير دائري**: `app → domain`، `app → data`، `data → domain`، و`domain` بلا اعتماد على موديول آخر. حارس `architecture-boundaries.gradle` يمنع `data` من الاعتماد على `app`.
- **الاستدعاء المتبادل** يقع داخل موديول `app` الواحد: دوال امتداد على نفس MainActivity تنادي بعضها عبر الميزات. `python3 tools/feature_coupling.py` يقدّره بمطابقة أسماء الدوال (فريدة وبطول 6 فأكثر)، فهو تقريبي ولا يحلّ رمزيًا كما يفعل المترجم. الأكبر: `main→playback` 40 و`sources→main` 37 و`main→sources` 33 و`playback→main` 27 و`playback→sources` 25 و`main→catalogue` 20. هذه ليست دورة اعتماد بين موديولات، لكنها تعني أن الميزات غير معزولة.

## 3) Media3
`python3 tools/media3_order.py` يولّد `docs/architecture/playback/MEDIA3-ORDER.md`: مواضع `build/setMediaItem/setMediaSource/prepare/play/pause/stop/release/seekTo` في 13 ملفًا بترتيب ظهورها في المصدر (ليس ترتيب التنفيذ الفعلي، وبعض المطابقات قد تخص MediaPlayer أو Cast لا Media3، مثل `PrayerManager` و`MainCast`).
- مواضع بناء/تهيئة اللاعبين تظهر الآن في `MainPlayer.kt` و`Media3Preparation191.kt` و`NovaMedia3Adapter191.kt` و`OfflinePlayerActivity148.kt`.
- لا تفترض أن تكرار `prepare/play` يعني تطابق المسار؛ خريطة `MEDIA3-ORDER.md` هي مواضع ظهور فقط. يلزم تتبع الاستدعاء الفعلي قبل دمج مسار الجودة أو Nova أو الاسترجاع أو failover. لا أوحّد دون اختبارات ترتيب منفصلة.

## 4) تكرار منطق كان مثبتًا في نقطة تاريخية
الامتداد `dlnaStartProxy` المكرر ورد في تحليل سابق ورقعة اختيارية تاريخية. في المصدر الحالي لا يوجد أي تعريف له في ملفات الإنتاج، و`ArchitectureGuardsTest.noExtensionIsShadowedByAMemberOfMainActivity` يفرض قائمة استثناءات فارغة. لا تطبّق الرقعة القديمة مرة أخرى. أسماء حالة DLNA القديمة (`dlnaBusy` وغيرها) غير موجودة في MainActivity؛ انظر `DlnaControlTransport191` و`DlnaDiscovery191` و`DlnaCastService`.

## 5) واجهات التوافق (`app/compat/catalogue`)
- `CatalogueStringRequest135` ما زال في مساحة التوافق القديمة، ويُستدعى من `MainStalkerCatalogue.kt`.
- متابعة الهيكلة اللاحقة أزالت `OrderPolicy156` بعد تحويل `MainBrowseProjection191.kt` و`MainOrder.kt` والاختبار الانحداري إلى `domain.catalogue.OrderPolicy`؛ اختبار التكافؤ الذي اختبر الواجهة المحذوفة فقط أزيل، بينما اختبارات السياسة المستقلة باقية في `tests/unit/domain/java/com/rabie/tv2/domain/catalogue/OrderPolicyTest.java`.
- جرى تحديث فهرس الملكية `docs/generated/PROJECT-FILES.tsv` ليطابق حذف ملف الإنتاج.

## 6) R8 والأعطال
- Release: `minifyEnabled` مع `proguard-android-optimize.txt` وبلا `-dontobfuscate` أو `-repackageclasses`؛ أسماء الأصناف تُعتَّم داخل حزمها.
- اسم الملف حقيقي في آثار `Diag`، واسم الدالة معتَّم ورقم السطر قد يختلف بعد التضمين؛ يلزم `mapping.txt` لنفس البناء. استدعاءات `Log.d` تُحذف في release.
- لم يُتحقق من هذا على APK فعلي.

## 7) ما لم يدخل الإنتاج (فحص ثابت)
لا `org.junit` ولا `androidx.test` ولا mockito في `src/main` لأي موديول، ويحرس ذلك الآن `ArchitectureGuardsTest`. فحص APK نفسه لم يُنفَّذ.
