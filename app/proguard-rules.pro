# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.bunkguru.app.**$$serializer { *; }
-keepclassmembers class com.bunkguru.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.bunkguru.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
