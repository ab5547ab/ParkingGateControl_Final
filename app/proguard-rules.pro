# Kotlin
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# Android
-keepattributes *Annotation*
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.app.Fragment
-keep public class * extends androidx.fragment.app.Fragment

# Our application
-keep class com.parking.gate.control.** { *; }
