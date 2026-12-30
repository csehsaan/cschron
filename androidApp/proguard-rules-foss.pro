# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Keep the no-argument constructor for WorkManager InputMergers,
# which are instantiated via reflection. This fixes widgets being broken.
-keep class androidx.work.OverwritingInputMerger {
    public <init>();
}

# Keep Glance ActionCallbacks which are instantiated via reflection
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Keep Room database, generated implementations, DAOs, and entities
-keep class * extends androidx.room3.RoomDatabase
-keep class * extends androidx.room.RoomDatabase
-keep class **_Impl { *; }
-keep class org.nsh07.pomodoro.data.** { *; }

# Keep Koin modules & ViewModels
-keep class org.nsh07.pomodoro.di.** { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep app UI & navigation screens (for Compose Navigation3 / serialization)
-keep class org.nsh07.pomodoro.ui.Screen { *; }
-keep class org.nsh07.pomodoro.ui.Screen$** { *; }
-keep class org.nsh07.pomodoro.utils.UpdateInfo { *; }
-keep class org.nsh07.pomodoro.utils.UpdateChecker { *; }
-keep class org.nsh07.pomodoro.utils.PlatformBackupHooks { *; }
-keep class org.nsh07.pomodoro.service.AutoBackupWorker { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, SourceFile, LineNumberTable

-dontobfuscate