# Preserve Room, Kotlinx Serialization, and reflective annotations under R8 release shrinking.
-keepattributes *Annotation*,InnerClasses,Signature,EnclosingMethod

# Kotlinx Serialization generated serializers
-keep,allowobfuscation,allowshrinking interface kotlinx.serialization.KSerializer
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# Room entities and DAOs
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
-keep @androidx.room.Entity class * { *; }

# Keep our release metadata / backup DTOs intact
-keep class com.trcalled.linknotes.core.backup.** { *; }
-keep class com.trcalled.linknotes.core.updates.** { *; }
