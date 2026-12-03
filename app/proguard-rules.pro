# kotlinx.serialization: @Serializable sınıfların serializer'larını koru
-keepattributes *Annotation*, InnerClasses
-keepclassmembers class io.github.enessen.cepelektrik.core.data.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class io.github.enessen.cepelektrik.core.data.**$$serializer { *; }
# JSON veri dosyaları core jar kaynaklarından okunur
-keepnames class io.github.enessen.cepelektrik.core.data.OfflineData
