# Stage-two R8 optimization & targeted keep rules.
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
# أسماء الملفات الحقيقية وأرقام الأسطر تبقى في آثار الأخطاء (Diag/CrashReport)؛ mapping.txt يعيد أسماء الأصناف والدوال الأصلية

# Manifest-referenced providers
-keep class com.rabie.tv2.features.cast.service.CastOptionsProvider { *; }

# Gson serialized models and TypeTokens
-keep class com.rabie.tv2.features.main.MainActivity$Ch { *; }
-keep class com.rabie.tv2.features.main.MainActivity$Server { *; }
-keep class com.rabie.tv2.domain.model.** { *; }
-keep class com.rabie.tv2.domain.catalogue.M3uRecord { *; }
-keep class com.rabie.tv2.domain.catalogue.SmartCacheSnapshot { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Strip debug/verbose logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
