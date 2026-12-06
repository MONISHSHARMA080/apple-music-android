# Keep MusicKit SDK & Kotlinx Serialization classes intact in release builds
-keep class com.apple.android.music.** { *; }
-keep class com.apple.android.sdk.authentication.** { *; }
-keepattributes *Annotation*, InnerClasses
-dontwarn com.apple.android.music.**
