# ==============================================================================
# ExamSaathi Production R8 / ProGuard Rules
# ==============================================================================

# 1. Firebase Crashlytics & Readable Stack Traces
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault
-renamesourcefileattribute SourceFile

# Preserve @Keep annotated classes & members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# 2. App Data Models, Firestore/RTDB POJOs, Cloud Functions & Room Entities
-keep class com.example.data.model.** { *; }
-keep class com.example.data.firestore.** { *; }
-keep class com.example.data.realtime.** { *; }
-keep class com.example.data.cloud.** { *; }
-keep class com.example.data.network.** { *; }
-keep class com.example.data.local.** { *; }

# Keep Kotlin Metadata for Moshi / Serialization / Reflection
-keep class kotlin.Metadata { *; }

# 3. Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# 4. Gson
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# 5. Moshi & Retrofit / OkHttp
-keepclasseswithmembers class * {
    @com.squareup.moshi.* <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class **JsonAdapter { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# 6. Firebase SDKs (Firestore, Realtime DB, Auth, AI Logic, Messaging, Remote Config, Perf)
-keepattributes Exceptions
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**

# 7. Google Play Billing & AdMob
-keep class com.android.billingclient.api.** { *; }
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.ads.** { *; }

# 8. Jetpack Media3 (ExoPlayer) & Markwon & Vico
-keep class androidx.media3.** { *; }
-keep class io.noties.markwon.** { *; }
-keep class com.patrykandpatrick.vico.** { *; }
-dontwarn org.commonmark.**
-dontwarn io.noties.markwon.**

# 9. Strip verbose debug/verbose logs in Release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
