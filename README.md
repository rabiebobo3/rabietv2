# RabieTV2

تطبيق Android (هاتف + Android TV) لعرض القنوات والأفلام والمسلسلات مع Cast وDLNA والمشاهدة دون اتصال.
`applicationId = com.rabie.tv2` — `minSdk 23` / `targetSdk 34`.

## بنية المشروع

| المسار | المحتوى |
|---|---|
| `domain/` | قواعد وسياسات ونماذج Kotlin/JDK فقط (بلا Android). |
| `data/` | الشبكة وفك الاستجابات والتخزين وتحويل بيانات المزوّد؛ يعتمد على `domain` فقط. |
| `app/` | الشاشات وجسور Android ودورة الحياة وجذر التركيب؛ مُنظَّم حسب الميزة (`features/*`). |
| `gradle/architecture-boundaries.gradle` | مهام تحقق من حدود الموديولات وملكية الملفات (تعمل قبل البناء وفي `check`). |
| `tools/` | أدوات فحص بايثون بلا اعتماديات — انظر [tools/README.md](tools/README.md). |
| `docs/` | التوثيق — ابدأ من [docs/README.md](docs/README.md). |
| `optional-patches/` | رقع اختيارية غير مطبّقة (كل رقعة بمجلدها وREADME). |

المرجع المعماري الحالي: [ARCHITECTURE.md](ARCHITECTURE.md) و[خطة الهيكلة الشاملة 191](docs/architecture/REORGANIZATION-MASTER-191-AR.md).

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
