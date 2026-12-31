# RabieTV2

تطبيق Android (هاتف + Android TV) لعرض القنوات والأفلام والمسلسلات مع Cast وDLNA والمشاهدة دون اتصال.
`applicationId = com.rabie.tv2` — `minSdk 23` / `targetSdk 34`.

## بنية المشروع

يحتوي `settings.gradle` على 23 وحدة Gradle فعلية: `:app`, `:core` وفروعه، `:domain`, `:data`, `:playback`، و15 وحدة `:feature:*`. آخر رسم ساكن يسجل 54 اعتمادًا مباشرًا بلا دورات أو حواف إنتاج ممنوعة؛ راجع التقرير المولّد بدل نسخ الأرقام يدويًا. وجود بعض المجلدات داخل `app/src` يعبر عن ملكية مصدرية داخل المضيف، ولا يعني وحده وجود Gradle module مستقل.

| المجموعة | المحتوى |
|---|---|
| `app/` | مضيف Android وواجهات المنصة وComposition Root الذي يركب الميزات والبيانات. |
| `core/`, `core/*/` | عقود ومرافق مشتركة، بما فيها lifecycle وnetwork وscreen-state. |
| `domain/` | قواعد وسياسات ونماذج Kotlin/JVM مستقلة عن Android. |
| `data/` | الشبكة وفك الاستجابات والتخزين ومستودعات البيانات؛ اعتماد الإنتاج على Domain وCore Network. |
| `playback/`, `feature/*/` | ملكية وتشغيل المشاهدة، ووحدات Gradle لمجالات الميزات. |
| `gradle/architecture-boundaries.gradle` | حراس حدود الموديولات وملكية الملفات. |
| `tools/` | أدوات تحقق ساكنة — انظر [tools/README.md](tools/README.md). |
| `docs/` | التوثيق؛ ابدأ من [docs/README.md](docs/README.md). |
| `optional-patches/` | رقع اختيارية غير مطبقة. |

المرجع المعماري الحالي: [ARCHITECTURE.md](ARCHITECTURE.md) و[حالة الهيكلة الحالية](docs/architecture/STRUCTURE-4-CURRENT-STATUS-AR.md). الرسم المصدري: [GRADLE-MODULE-DEPENDENCIES.md](docs/generated/GRADLE-MODULE-DEPENDENCIES.md).

## الإعداد المحلي

1. انسخ `local.properties.example` إلى `local.properties` وعدّل `sdk.dir` و`TMDB_API_KEY` (أو استخدم المتغير `RABIE_TMDB_KEY`).
2. ضع ملف Firebase الخاص بك في `app/google-services.json` (قالب: `app/google-services.json.example`). الملف مُتجاهَل في git.
3. التوقيع يتم عبر متغيرات البيئة `RABIE_KEYSTORE` و`RABIE_STORE_PASSWORD` و`RABIE_KEY_ALIAS` و`RABIE_KEY_PASSWORD`؛ بدونها تفشل مهام التوقيع عمدًا (لا يُنتَج APK بتوقيع مختلف بصمت).

## أوامر شائعة

```bash
# فحوص ثابتة بلا Gradle (بايثون فقط)
bash tools/verify_r5_integrated_source.sh
python3 tools/verify_architecture_contracts191.py

# اختبارات الوحدات وحدود الموديولات
./gradlew :domain:check :data:check :app:testDebugUnitTest :app:testReleaseUnitTest

# بناء
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

تفاصيل البناء واستكشاف الأخطاء: [docs/guides/BUILDING.md](docs/guides/BUILDING.md) و[docs/guides/TROUBLESHOOTING.md](docs/guides/TROUBLESHOOTING.md).

### Current architecture baseline

The authoritative ownership map, module boundaries, compatibility invariants, and remaining validation requirements are in `docs/architecture/REORGANIZATION-MASTER-191-AR.md`. The archive's historical recovery notes are retained separately and do not override the production application ID pinned in `app/build.gradle`. Static source checks do not certify a signed production APK.
