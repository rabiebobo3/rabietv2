# Build and verification

Requires JDK17, Android SDK34/build-tools34.0.0, Gradle8.5 (included wrapper), network access for dependency resolution. Project modules: `:app`, `:data`, `:domain`. Android application ID remains `com.rabie.tv2`; minSdk23/target34 unchanged in this checkpoint.

On Unix, after extracting source:

```sh
chmod +x gradlew
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew :domain:check :data:check :app:testDebugUnitTest
./gradlew :app:testReleaseUnitTest
```

The paths above are local environment examples, not credentials. Android SDK can alternatively be supplied by a local `local.properties`; do not commit machine-specific paths.

For a signed distribution build, set these from the owner's secure signing setup:

- `RABIE_KEYSTORE` — path to the ORIGINAL private keystore
- `RABIE_STORE_PASSWORD`
- `RABIE_KEY_ALIAS`
- `RABIE_KEY_PASSWORD`

Then use `./gradlew :app:assembleRelease`. Signing validation intentionally fails if required variables are absent. The private keystore is NOT included in the source package. Do not generate a replacement key: it would break ordinary updates over the installed app. Historical signing identity is retained for compatibility and is not thereby a Google Play production-signing solution.

On constrained machines, avoid running compiler and test worker at peak memory together: compile test Kotlin/Java tasks first, let the process exit, then execute the test task with a smaller Gradle heap. Use one Gradle worker and in-process Kotlin compilation as needed. These are host-build constraints, not app runtime performance measurements.

Do not publish this source checkpoint or an APK to subscriber updates without explicit owner approval. See ARCHITECTURE.md (و docs/history/REFACTOR-LOG-191.md) for incomplete migration and physical-device gates. Do not attempt a lower-version rollback by uninstalling the app or clearing user data; a compatible rollback build requires the original key and a higher version code after review.

## مفتاح TMDB
لم يعد المفتاح داخل ملفات Kotlin. وُضع في `local.properties` (مُتجاهَل في git) بنفس قيمته السابقة فلا يتغير السلوك. يمكن تغييره هناك أو عبر المتغير `RABIE_TMDB_KEY`.

## البناء التلقائي على GitHub
الملف `.github/workflows/android.yml` يبني التطبيق ويشغّل الاختبارات عند كل `push`. يوقّع نسخة الـ debug بمفتاح مؤقت خاص بالـ CI (ليس مفتاحك الأصلي)، فلا تصلح هذه النسخة لتحديث تطبيق مثبّت بمفتاحك. النتائج في تبويب Actions: ملف APK وتقارير الاختبار.

## البناء التلقائي على GitHub (CI)
`.github/workflows/android.yml`: اختبارات domain وdata وapp (debug وrelease)، ثم APK debug وrelease مع `mapping.txt` الخاص بـ R8، ثم Lint بتقريره.
- **Lint**: تُرفع المخرجات حتى لو فشل، لكن الخطوة الأخيرة تُفشل الـ job. لا يُعدّ البناء ناجحًا مع Lint فاشل.
- **توقيع CI مؤقت**: المفتاح يُولَّد داخل CI لكل تشغيل. المخرجات تحمل في اسمها `CI-SIGNED-not-an-update` ولا تصلح لتحديث تطبيق مثبّت بمفتاحك الأصلي. التوقيع الأصلي يُستعمل خارج الأرشيف وCI فقط.
- **مفتاح TMDB**: السر `RABIE_TMDB_KEY` مفضّل، والاسم القديم `TMDB_API_KEY` ما زال مقبولًا.
- لفك أثر عطل release استعمل `retrace` مع `mapping.txt` المطابق لنفس البناء.
