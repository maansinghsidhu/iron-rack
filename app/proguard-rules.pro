# R8 / ProGuard keep rules for IronRack (io.appfactory.ironrack)
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-dontwarn kotlin.annotations.jvm.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn javax.annotation.**

# kotlinx.serialization
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-dontwarn kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.appfactory.ironrack.**.**$$serializer { *; }
-keepclassmembers class io.appfactory.ironrack.**.** {
    *** Companion;
}
-keepclasseswithmembers class io.appfactory.ironrack.**.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Domain models & pure-Kotlin engines
-keep class io.appfactory.ironrack.domain.model.** { *; }
-keep class io.appfactory.ironrack.domain.engine.** { *; }

# Room entities, DAOs & Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Glance AppWidget, Quick Settings Tile, BroadcastReceivers & Application
-keep class io.appfactory.ironrack.IronRackApplication { *; }
-keep class io.appfactory.ironrack.platform.IronRackWidgetReceiver { *; }
-keep class io.appfactory.ironrack.platform.IronRackGlanceWidget { *; }
-keep class io.appfactory.ironrack.platform.QuickRestTimerTileService { *; }
-keep class io.appfactory.ironrack.platform.RestTimerActionReceiver { *; }

# Coroutines
-dontwarn kotlinx.coroutines.debug.**
