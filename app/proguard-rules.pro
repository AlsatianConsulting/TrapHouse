# Preserve stack traces in crash reports
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# CameraX uses reflection to load Camera2 implementation
-keep class androidx.camera.** { *; }

# Compose runtime requires lambdas to be kept for recomposition
-keep class androidx.compose.runtime.** { *; }
