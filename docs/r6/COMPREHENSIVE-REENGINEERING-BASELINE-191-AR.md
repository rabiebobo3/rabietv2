# RabieTV2 191 — خط أساس إعادة الهندسة الشاملة (R6)

الحالة: **مرحلة التشخيص المعماري، وليست إعادة الهندسة المنفذة أو المكتملة.**

هذا المستند مبني على فحص المصدر الموجود في `RabieTV2-191-R34-Continued-All-Source-Final.zip`. لم يُشغّل Gradle أو Android build أو APK أو اختبارات الأجهزة.

## 1. ثوابت لا يجوز كسرها

- `applicationId` و`namespace`: `com.rabie.tv2`.
- `versionCode`: `191`، و`versionName`: `10.9-mac148-complete-191` في المصدر المفحوص.
- عدم تغيير شهادة التوقيع أو مفاتيح التخزين/التفضيلات أو قواعد البيانات أو مخططات serialization.
- الحفاظ على وظائف الهاتف وAndroid TV والريموت وMedia3، وCast وDLNA وM3U وXtream وStalker وFailover والتنزيل دون اتصال.
- لا حذف سلوكي أو استبدال بروتوكول أو تغيير ترتيب lifecycle/requests دون اختبارات تكافؤ.
- لا OTA ولا نشر ولا APK ضمن هذه المهمة.

## 2. القياس الفعلي لخط الأساس

نتائج الأدوات المصدرية:

- ملفات الإنتاج في `app/src`: **266**.
- الملفات المفحوصة في graph عبر app/data/domain: **401**.
- رموز الأنواع المعلنة: **450**.
- حواف الاعتماد العابرة للمالكين التي رصدها المحلل المعجمي: **96**.
- `MainActivity`: **229 سطراً** في ملف التركيب الحالي، 12 دالة عضو، ولا حقول `lateinit`.
- توجد ثلاثة Gradle modules فقط: `:app`, `:data`, `:domain`.
- اختبارات مرصودة: 116 ملفاً في app و72 في domain؛ لم يظهر مجلد `data/src/test` في الجرد.

المحلل المعجمي تقريبي وليس Kotlin compiler؛ قد يفوّت مراجع ويحسب مراجع غير مؤثرة. لذلك الأرقام مؤشرات لتحديد مواضع المراجعة، وليست إثباتاً نهائياً لكل اعتماد runtime.

## 3. الاختناقات التي تمنع وصف المشروع بأنه مفصول بالكامل

أبرز العلاقات المرصودة:

| المصدر | الهدف | مراجع رمزية |
|---|---|---:|
| `feature:sources` | `domain` | 442 |
| `feature:playback` | `domain` | 299 |
| `feature:main` | `core` | 275 |
| `feature:playback` | `core` | 270 |
| `feature:main` | `domain` | 249 |
| `application` | `domain` | 225 |
| `application` | `feature:sources` | 100 |
| `application` | `feature:main` | 72 |
| `application` | `feature:playback` | 61 |
| `feature:playback` | `feature:main` | 11 |
| `feature:sources` | `feature:main` | 10 |
| `feature:playback` | `feature:sources` | 9 |

القراءة المعمارية: هناك Composition Root وعقود Binding ومالكو جلسات، لكنها لا تكفي وحدها لإثبات استقلال الميزات. ما زالت Main/Sources/Playback تتبادل أنواعاً وسلوكاً، كما أن `application` يعرف تفاصيل ميزات كثيرة. المطلوب إزالة الاعتماد المتبادل عبر Ports مملوكة لحدود واضحة، لا مجرد نقل الملفات أو تغيير أسماء الحزم.

## 4. البنية المستهدفة

```text
Android App / Presentation
  ├── Home, Login, Catalogue, Guide, Offline UI
  ├── Main Screen Host + Navigation
  └── Composition Root (wiring only)
          │ depends on feature APIs
          ▼
Feature APIs (contracts only)
  ├── Sources API       ──► Source domain contracts
  ├── Playback API      ──► Playback domain contracts
  ├── Cast API          ──► Playback/Cast contracts
  ├── DLNA API          ──► Playback/DLNA contracts
  └── Catalogue API     ──► Catalogue contracts
          ▲
          │ implementations
Data / Infrastructure
  ├── M3U, Xtream, Stalker transports + parsers
  ├── persistence and preferences adapters
  ├── Cast receiver/service adapters
  └── DLNA discovery/SOAP/relay adapters
          │
          ▼
Domain (Kotlin/JDK only)
  ├── source selection + activation policy
  ├── playback state + player ownership policies
  ├── catalogue models + filtering/order
  ├── session/request generations + cancellation
  └── ports with no Android, Volley, JSON or Media3 types
```

قواعد الاعتماد المستهدفة:

1. Domain لا يعرف Android أو Volley أو `org.json` أو Gson أو Firebase أو Media3.
2. Data ينفذ Ports ويعتمد على Domain فقط؛ لا يستورد Activity أو View أو feature UI.
3. كل Feature لا يستورد Feature أخرى مباشرة. التواصل عبر API contracts أو events/use cases مشتركة في Domain/Application API.
4. Composition Root وحده يربط implementations بالعقود؛ لا يعيد تقديم كل الدوال كـ service locator عام.
5. Player implementation واحدة تملك ExoPlayer؛ الواجهات تتعامل مع PlayerSession/commands لا مع تفاصيل الإنشاء والإغلاق.
6. Failover use case ينسق القرار والانتقال عبر Ports؛ لا يعتمد على MainActivity أو View أو كائنات شاشة.
7. Cast وDLNA يستهلكان Playback contract، ولا يمتلكان أو يحرران المشغل الرئيسي مباشرة.
8. كل عملية شبكة تحمل source/session generation أو cancellation token، وتُرفض الاستجابات القديمة.

## 5. مراحل إعادة الهندسة المطلوبة

### R6-A — تثبيت العقود والاعتماديات
- رسم API لكل ميزة وتحديد مالك كل نموذج/حالة/عملية.
- إنشاء اختبارات architecture تمنع feature-to-feature imports والدورات.
- توحيد عقود الأحداث والأخطاء والإلغاء ونتائج العمليات.
- لا نقل جماعي للملفات في هذه المرحلة.

### R6-B — Sources كاملة
- M3U وXtream وStalker عبر `SourceProvider` موحد مع adapters منفصلة.
- Ports مستقلة للـ transport، authentication/session، parsing، catalogue mapping.
- نقل Volley و`RequestQueue` و`org.json` إلى data/infrastructure.
- توحيد cancellation/generation ownership مع عدم تغيير headers أو URLs أو retries أو pagination.
- اختبار contract مشترك لكل provider واختبارات parity للـ parsers.

### R6-C — Playback وFailover
- فصل `PlaybackSession` عن Android Views وعن ExoPlayer concrete type.
- مالك وحيد للـ active/pending player، surface attachment، release، recovery.
- Failover policy منفصلة عن executor؛ التبديل ذري مع rollback/selection guard.
- اختبارات ترتيب trace وتبديل mini/full وعدم إعادة إنشاء المشغل.

### R6-D — Cast وDLNA
- واجهات مستقلة لـ receiver discovery, session, command, relay, SOAP transport.
- ملكية موارد واضحة لكل generation: sockets, streams, executors, callbacks, service.
- Cast/DLNA لا يلمسان ExoPlayer مباشرة؛ يرسلان أوامر عبر Playback port.
- اختبارات JVM/Robolectric ومحاكاة SOAP/HTTP، ثم قبول فعلي على مستقبل Cast وجهاز DLNA.

### R6-E — Main/UI وباقي الميزات
- Main screen host ينسق navigation فقط؛ لا يملك مصادر أو player أو catalogue state.
- تقسيم ملفات Graph الكبيرة إلى composition slices خاصة بالميزة.
- فصل UI state عن Android rendering وعن use cases.
- جعل Home/Login/Updates/Guide/Library/Offline ميزات مستقلة بعقود واضحة.

### R6-F — Gradle modules والحزم والاختبارات
- بعد استقرار العقود، فصل Gradle modules حسب الحدود الفعلية، لا حسب أسماء المجلدات فقط.
- نقل اختبارات data إلى data، وتنظيم اختبارات app/domain حسب الميزة.
- توحيد dependencies عبر Version Catalog، ثم تنظيم الحزم وإعادة تسمية الأصناف تدريجياً.
- CI gates: architecture, unit, Robolectric, lint, R8/release، ثم device matrix.

## 6. بوابات القبول النهائية

- لا دورات اعتماد بين الميزات في graph المعتمد.
- لا Android/Volley/JSON/Media3/Firebase في Domain.
- لا feature UI imports في Data.
- لا Feature-to-Feature direct imports؛ الاستثناءات موثقة ومحدودة في Composition Root.
- كل طلب قابل للإلغاء ومحمول على generation؛ لا callback قديم بعد تبديل المصدر أو إغلاق الجلسة.
- اختبارات تكافؤ M3U/Xtream/Stalker، ترتيب Failover، ملكية Player/Surface، Cast/DLNA SOAP/relay.
- اختبارات Robolectric لدورة حياة الشاشات والريموت وAndroid TV focus.
- `:app:test`, `:data:test`, `:domain:test`, Lint، Release/R8، فحص Manifest وmapping/signing.
- قبول فعلي على هاتف Android وعلى Android TV، مع مستقبل Cast وجهاز DLNA حقيقي.
- إثبات عدم تغير package/version/signature/persisted keys/schema.

## 7. حدود هذه الدفعة

هذه الدفعة أضافت تقرير خط أساس وخريطة اعتماد مولّدة فقط. **لم تُنفذ بعد إعادة الهندسة المصدرية R6-A إلى R6-F**. لا تُعامل هذه الوثيقة أو الرسم المعجمي على أنهما تنفيذ أو اجتياز اختبارات. لا بناء ولا APK ولا اختبارات Gradle في هذه الدفعة.
