# تقرير تحليل وتنظيم الهيكلة المدقّق — Rabie24

**التاريخ:** 2026-12-18
**المصدر:** `Rabie24.zip` (`Rabie23-Architecture-Source/`)
**بيان النقل وسلامة الملفات:** [`../generated/RABIE24-ORGANIZATION-MANIFEST.tsv`](../generated/RABIE24-ORGANIZATION-MANIFEST.tsv) (تحقق SHA-256 لكل ملف منقول).

## 1. ملخص ما قبل التنظيم وما بعده

| المؤشر | قبل التنظيم | بعد التنظيم | الملاحظة |
|---|---:|---:|---|
| الملفات المبعثرة في جذر المشروع | **19** | **9** | تبقّت فقط ملفات البناء والدخول الأساسية (`.editorconfig`, `.gitignore`, `ARCHITECTURE.md`, `README.md`, `gradle.properties`, `gradlew`, `gradlew.bat`, `local.properties.example`, `settings.gradle`) |
| الملفات المبعثرة في جذر `docs/` | **84** | **1** (`README.md`) | نُقلت جميع ملفات المتابعة الـ 77 وباقي التقارير إلى `docs/history/` مصنفة حسب المجال |
| تضارب الأسماء بين الجذر و`docs/` | **2** (`REENGINEERING-CONTINUATION-191-CHANGELOG.md`, `REENGINEERING-STATUS-191.md`) | **0** | حُفظت النسختان الكاملتان والنسختان المختصرتان (`docs-stubs/`) دون أي حذف أو استبدال |
| ملفات منقولة بتحقق SHA-256 | — | **93** | تطابق البصمة 100% بعد النقل |
| فهرسة أدوات `tools/` | لا يوجد فهرس شامل | [`../../tools/INDEX.md`](../../tools/INDEX.md) | 105 أداة/ملف مُصنّفة في 9 فئات دون كسر مسارات CI أو Gradle |

## 2. نتائج الفحص المعماري الثابت (بعد التنظيم)

- **`tools/audit_project.py`:** `PROJECT_ORGANIZATION_PASS: 611 production files/resources assigned; no unknown source owners`
- **`tools/r5_feature_dependency_graph.py`:** `R5_DEPENDENCY_GRAPH_PASS files=472 symbols=532 edges=92 ambiguous=0`
- **`tools/verify_*191.py`:** **93/93 PASSED** (`FAILED=0`)
- **تطابق الحزم مع المجلدات (`package` vs directory):** **0 عدم تطابق** في `app` و`data` و`domain` (main وtest).
- **تغطية `README.md` للميزات الـ 12:** **12/12** (`cast, catalogue, dlna, guide, home, library, login, main, offline, playback, sources, updates`).

## 3. توزيع الكود المصدري الحالي

| الموديول | `src/main` | `src/test` | ملاحظات |
|---|---:|---:|---|
| `domain` | 132 | 122 | 115 `.kt` في `kotlin/` + 15 `.java` و2 `.kt` في `java/` |
| `data` | 52 | **0** (غير موجود) | اختبارات `data` لا تزال تعيش داخل `tests/unit/app` |
| `app` | 288 | 119 | 110 اختبار مسطّح في `com.rabie.tv2` |

## 4. الديون الهيكلية المتبقية (تحتاج بيئة Android SDK / Gradle / IDE)

لم تُنفّذ هذه التعديلات داخل هذه الدفعة حتى لا تنكسر مراجع Kotlin/Java أو Gradle أو الاختبارات في غياب Android SDK:

1. **إنشاء `data/src/test` ونقل اختبارات طبقة البيانات** من `tests/unit/app` مع إضافة `testImplementation` في `data/build.gradle`.
2. **تنظيم الاختبارات المسطّحة في `tests/unit/app/com/rabie/tv2` (110 ملف)** إلى حزم فرعية مطابقة للميزات، وفصل ملفات المرجعية القديمة `Legacy*` (**22 ملفًا** في المشروع).
3. **إزالة اللواحق الرقمية من أسماء الملفات** (`340 / 472` ملف إنتاج يحتوي رقمًا من 2–4 أرقام، و`136` ملفًا في `app/main` يبدأ بـ `Main`).
4. **توحيد لغة المصدر في `domain`**: نقل ملفي Kotlin الموجودين داخل `domain/src/main/java` (`ServerReachabilityProbe191.kt` المرتبط بـ `tools/verify_failover_probe_boundary191.py`، و`ChannelNameCleaner191.kt`) إلى `domain/src/main/kotlin` مع تحديث سكريبت التحقق.
