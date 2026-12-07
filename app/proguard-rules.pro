# R8 / ProGuard surgical keep rules for IronRack (io.appfactory.ironrack)
# Keep only attributes required by runtime reflection/serialization (avoid wildcard *Annotation*).
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

-dontwarn kotlin.annotations.jvm.**
-dontwarn kotlinx.coroutines.debug.**
-dontwarn kotlinx.serialization.**

# kotlinx.serialization models serialized at runtime (ActiveWorkoutDraft & IronRackBackupPayload)
-keep,includedescriptorclasses class io.appfactory.ironrack.domain.model.**$$serializer { *; }
-keep,includedescriptorclasses class io.appfactory.ironrack.domain.engine.**$$serializer { *; }
-keep,includedescriptorclasses class io.appfactory.ironrack.ui.ActiveWorkoutDraft$$serializer { *; }
-keepclassmembers class io.appfactory.ironrack.domain.model.** {
    *** Companion;
}
-keepclassmembers class io.appfactory.ironrack.domain.engine.** {
    *** Companion;
}
-keepclassmembers class io.appfactory.ironrack.ui.ActiveWorkoutDraft {
    *** Companion;
}

# Room Database: keep subclass names + no-arg constructor for Room.getGeneratedImplementation Class.forName(*_Impl)
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}

# Glance AppWidget, Quick Settings Tile & BroadcastReceivers (keep <init> only)
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    <init>();
}
-keep class io.appfactory.ironrack.platform.QuickRestTimerTileService {
    <init>();
}
-keep class io.appfactory.ironrack.platform.RestTimerActionReceiver {
    <init>();
}

# Firebase / Play Billing / Guava R8 guards
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn com.android.billingclient.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn javax.lang.model.**
-dontwarn com.google.auto.value.**
-dontwarn autovalue.shaded.**
