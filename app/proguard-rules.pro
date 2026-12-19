-optimizationpasses 3
-allowaccessmodification
-repackageclasses 'nx'
-keep class com.nexora.launcher.connect.** { *; }
-keepclassmembers class com.nexora.launcher.model.** { *; }
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}
