# Add project specific ProGuard rules here.

# SQLCipher
-keep class net.sqlcipher.** { *; }
-keep class androidx.sqlite.db.** { *; }

# Google API Client
-keep class com.google.api.client.json.gson.** { *; }
-keepclassmembers class * extends com.google.api.client.util.GenericData {
    java.lang.Object get(java.lang.String);
}
-keep class * implements com.google.api.client.util.Data

# Data models for Gson/Room
-keep class com.user.taskquest.data.models.** { *; }

# Keep all data classes
-keep class kotlin.Metadata { *; }