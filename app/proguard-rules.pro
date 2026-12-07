# Kotlin stdlib & Coroutines
-keep class kotlin.** { *; }
-keepclassmembers class kotlin.** { *; }
-keep class kotlinx.** { *; }
-keepclassmembers class kotlinx.** { *; }

# AndroidX Startup & Emoji2
-keep class androidx.startup.** { *; }
-keep class androidx.emoji2.** { *; }

# WebView & JS Interface
-keepclassmembers class com.azdownl.oaderapp.MainActivity$WebAppInterface {
    @android.webkit.JavascriptInterface <methods>;
}
-keep public class com.azdownl.oaderapp.MainActivity$WebAppInterface { *; }
-keepattributes *JavascriptInterface*
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# YoutubeDL and FFmpeg libraries & native JNI bindings
-keep class com.yausername.youtubedl_android.** { *; }
-keepclassmembers class com.yausername.youtubedl_android.** { *; }

-keep class com.yausername.ffmpeg.** { *; }
-keepclassmembers class com.yausername.ffmpeg.** { *; }

-keep class com.yausername.youtubedl_common.** { *; }
-keepclassmembers class com.yausername.youtubedl_common.** { *; }

# Jackson JSON mapper & deserialization
-keep class com.fasterxml.jackson.** { *; }
-dontwarn com.fasterxml.jackson.**

# Apache Commons IO
-keep class org.apache.commons.io.** { *; }
-dontwarn org.apache.commons.io.**

# Keep JSON mapped fields
-keepclassmembers class * {
    @com.fasterxml.jackson.annotation.* <fields>;
    @com.fasterxml.jackson.annotation.* <methods>;
}
