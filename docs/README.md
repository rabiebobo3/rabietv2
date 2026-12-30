# فهرس التوثيق

| المجلد | المحتوى | الحالة |
|---|---|---|
| [`architecture/`](architecture/) | المرجع المعماري الحالي: حدود الشاشة والميزات، تحليل البنية، التدقيق، مراجعة الهيكلة، وثائق التشغيل (`playback/`) وجداول القدرات والحدود (`*.tsv`). | **حالي** |
| [`guides/`](guides/) | البناء، استكشاف الأخطاء، قائمة قبول الجهاز. | **حالي** |
| [`r5/`](r5/) | سجل دفعات R5 (الخط الأساسي، الدفعات 1–4، التقدم، حالة التسليم). | سجل مرحلة |
| [`generated/`](generated/) | ملفات تُولَّد بالأدوات ولا تُحرَّر يدويًا: `PROJECT-FILES.tsv` (`tools/audit_project.py`) ورسم الاعتماديات (`tools/r5_feature_dependency_graph.py`). | مُولَّد |
| [`history/`](history/) | سجلات تاريخية (r3 وما قبلها، تجارب خاصة، نقل الملفات، موارد قديمة). أرقامها توثيق لزمنها وليست قياسًا حيًا. | **تاريخي** |

## نقاط البدء
- **حالة الهيكلة الحالية ووحدات Gradle الفعلية:** [architecture/STRUCTURE-4-CURRENT-STATUS-AR.md](architecture/STRUCTURE-4-CURRENT-STATUS-AR.md)
- رسم الاعتماديات المولّد من `settings.gradle` وتبعيات الوحدات: [generated/GRADLE-MODULE-DEPENDENCIES.md](generated/GRADLE-MODULE-DEPENDENCIES.md)
- خطة الهيكلة والملكية والحدود التنفيذية (خط أساس سابق، راجع تنبيه الحالة في أولها): [architecture/REORGANIZATION-MASTER-191-AR.md](architecture/REORGANIZATION-MASTER-191-AR.md)
- المرجع الحالي للشاشة الرئيسية: [architecture/COMPLETE-SCREEN-ARCHITECTURE-191-AR.md](architecture/COMPLETE-SCREEN-ARCHITECTURE-191-AR.md)
- مراجعة تنظيم الهيكلة (إيجابيات/سلبيات/ما عُدِّل/المتبقي): [architecture/STRUCTURE-REVIEW-R6-AR.md](architecture/STRUCTURE-REVIEW-R6-AR.md)
- الحدود المفروضة آليًا: [architecture/BOUNDARIES.md](architecture/BOUNDARIES.md)
- البناء: [guides/BUILDING.md](guides/BUILDING.md)

## قاعدة الصيانة
- ملفات `generated/` تُعاد توليدها بتشغيل `bash tools/verify_r5_integrated_source.sh`؛ مهمة `verifyProjectOrganization` في Gradle تقرأ `generated/PROJECT-FILES.tsv` وتفشل إن وُجد ملف إنتاج غير مُدرَج فيه.
- أي وثيقة تصف حالة لحظية تُنقل إلى `history/` عند استبدالها بوثيقة أحدث.
- إعادة الهندسة الشاملة R6: `r6/COMPREHENSIVE-REENGINEERING-BASELINE-191-AR.md` (خط أساس وخطة قبول، وليست تنفيذًا مكتملًا).
