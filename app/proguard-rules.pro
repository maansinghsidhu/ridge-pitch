# RidgePitch R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.ridgepitch.**$$serializer { *; }
-keepclassmembers class com.northfield.ridgepitch.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.ridgepitch.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable enum com.northfield.ridgepitch.** { *; }

# Room Entities & Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing v8
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# Firebase AI Logic & Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# CameraX & Glance
-keep class androidx.camera.** { *; }
-keep class androidx.glance.** { *; }
