# ──────────────────────────────────────────────
# BBLauncher ProGuard / R8 rules
# ──────────────────────────────────────────────

# ── Room ──────────────────────────────────────
# Room uses reflection to access entity classes and DAOs; keep them all.
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    abstract ** *Dao();
}

# ── Jetpack Compose ────────────────────────────
# R8 handles most of Compose fine; keep Composable function metadata for tooling.
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
-keep class androidx.compose.runtime.** { *; }

# ── Firebase ───────────────────────────────────
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ── Crashlytics ────────────────────────────────
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception
-keep class com.google.firebase.crashlytics.** { *; }

# ── Our own data / model classes ───────────────
# Kotlin data classes used in Room and JSON serialisation must survive shrinking.
-keep class com.ghostpixel.torchlightlauncher.data.** { *; }
-keep class com.ghostpixel.torchlightlauncher.notifications.** { *; }

# ── Kotlin ─────────────────────────────────────
-keep class kotlin.** { *; }
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**

# ── Android system classes ─────────────────────
-keep class android.service.notification.NotificationListenerService { *; }
-keep class * extends android.service.notification.NotificationListenerService { *; }

# ── Serialisation reflection ───────────────────
# org.json is used for known-packages persistence.
-dontwarn org.json.**

# ── Suppress noisy warnings from deps ──────────
-dontwarn javax.annotation.**
-dontwarn com.sun.jna.**
