# tools — أدوات الفحص (Python 3، بلا اعتماديات)

تُشغَّل من جذر المشروع. الأدوات «نصّية» تفحص المصدر ولا تُغني عن Gradle أو الاختبارات على الجهاز.

## التشغيل الموحّد
```bash
bash tools/verify_r5_integrated_source.sh   # يشغّل جرد المشروع + رسم الاعتماديات + كل verify_*191.py
```
يُعيد توليد `docs/generated/PROJECT-FILES.tsv` ورسم الاعتماديات. شغّله بعد إضافة أو نقل أي ملف إنتاج، وإلا ستفشل مهمة `verifyProjectOrganization`.

## الجرد والقياس
| الأداة | الغرض |
|---|---|
| `audit_project.py` | يجرد كل ملفات `app/data/domain` الإنتاجية ويفشل عند ملف بلا مالك أو استيراد ممنوع بين الموديولات. |
| `verify_architecture_contracts191.py` | 39 تحققاً ثابتاً لهوية الإصدار 191، اتجاه Gradle modules، عزل Domain/Data، منافذ M3U/Xtream/Stalker، ملاك الجلسات، وقائمة التسعة legacy Data references خارج Composition. |
| `r5_architecture_inventory.py` | جرد معماري للقراءة فقط لتخطيط الترحيل. |
| `r5_feature_dependency_graph.py` | رسم اعتماديات الميزات (مخرجاته في `docs/generated/`). |
| `feature_coupling.py`، `measure_main_activity.py` | قياسات اقتران الميزات وحجم `MainActivity`. |
| `media3_order.py` | تقرير ترتيب استدعاءات Media3 (`> docs/architecture/playback/MEDIA3-ORDER.md`). |
| `organize-imports.py` | إزالة الاستيرادات الصريحة غير المستخدمة بحذر. |

## حراس الملكية (`verify_*.py`)
`verify_cast_*`، `verify_catalogue_*`، `verify_dlna_*`، `verify_m3u_*`، `verify_playback_*`، `verify_source_*`، `verify_feature_binding_ownership_r5.py`:
كل أداة تتحقق أن مورد/جلسة/منفذ معيّن مملوك لجهة واحدة وأن الميزات لا تتجاوز عقودها (Ports/Sessions). هذه فحوص مصدرية وليست بديلاً عن بناء Android أو اختبار الأجهزة؛ قائمة الديون التقنية غير المرحّلة موثقة في خطة الهيكلة الرئيسية.

- `python3 tools/verify_search_multi_source_ownership191.py` — checks Search multi-source request ownership, cancellation wiring, generation admission, and regression-test presence for continuation 48. It is a source/wiring verifier, not a substitute for Gradle/JUnit execution.
