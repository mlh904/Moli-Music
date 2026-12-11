# Keep source file and line numbers for readable stack traces.
-keepattributes SourceFile,LineNumberTable,Signature,InnerClasses,EnclosingMethod,*Annotation*

# kotlinx.serialization: protocol DTOs, plugin manifests, Room-adjacent backup models,
# and metadata/recommendation/playlist cache envelopes use generated serializers.
# Keep only this annotated/generated model surface, not the entire app package.
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.songguomusic.app.**$$serializer { *; }
-keepclassmembers class com.songguomusic.app.** { *** Companion; }
-keepclasseswithmembers class com.songguomusic.app.** { kotlinx.serialization.KSerializer serializer(...); }
-keep @kotlinx.serialization.Serializable class com.songguomusic.app.** { *; }
-keepclassmembers enum com.songguomusic.app.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# WebView @JavascriptInterface bridges (Emily stage, Daily CD, Plugin runtime, Qishui login)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class com.songguomusic.app.data.plugins.MusicPluginRuntime$Bridge { *; }
-keepclassmembers class com.songguomusic.app.ui.screens.home.DailyCdSceneView$Bridge { *; }
-keepclassmembers class com.songguomusic.app.visual.emily.EmilySceneView$Bridge { *; }
-keepclassmembers class com.songguomusic.app.data.remote.QishuiPassportWebRuntime** { *; }

# Retrofit API interfaces. Retrofit 3 also supplies conditional consumer rules for
# dynamic Proxy interfaces, suspend Continuation signatures and annotation defaults.
-keep,allowobfuscation,allowshrinking interface com.songguomusic.app.data.remote.** { *; }
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Room databases & generated implementations (loaded from their generated names).
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class com.songguomusic.app.data.**_Impl { *; }

# OpenCC4j loads conversion tables via classpath reflection
-keep class com.github.houbb.opencc4j.** { *; }
-keep class com.github.houbb.heaven.** { *; }
-dontwarn com.github.houbb.**

# Kyant Backdrop runtime shader & shapes
-keep class com.kyant.backdrop.** { *; }
-keep class com.kyant.shapes.** { *; }

# OkHttp / Okio / Conscrypt optional platform references
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**
-dontwarn java.lang.invoke.StringConcatFactory

# Applies to every shrunk build, including delivery Debug. Operation logs use
# their own local file writer, so this rule cannot remove their saved records.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
