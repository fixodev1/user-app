-repackageclasses 'com.fixo.obf'
-allowaccessmodification
-optimizationpasses 5
-keep class com.fixo.gpt.** { *; }
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
}