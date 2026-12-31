# تعديل اختياري: android:tint ← app:tint (غير مُطبَّق)

منفصل عن الهيكلة عمدًا ولا يدخل في المصدر الرئيسي. يعالج تحذير Lint من نوع `UseAppTint` في 3 ملفات layout (12 موضعًا).

## فحص التوافق (ثابت، من الشيفرة)
- الشاشات التي تنفخ الـ layouts الثلاث كلها `AppCompatActivity`: `HomeActivity` و`MainActivity` (عبر `MainBootstrap191`) و`OfflinePlayerActivity148`، فالـ ImageView/ImageButton تتحوّل إلى `AppCompatImageView/ImageButton` التي تدعم `app:tint`.
- هذا ليس بديلًا عن تجربة بصرية: لم أشغّل التطبيق. تحقق على هاتف وتلفاز من ألوان الأيقونات (الشاشة الرئيسية، زر مسح البحث، أزرار المشغّل).

## التطبيق
من جذر المصدر: `git apply optional-patches/app-tint/app-tint.patch` ثم شغّل `:app:lintDebug`. إن ظهر فرق بصري فارجع عنه بـ `git apply -R`.
