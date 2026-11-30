-keep class net.sqlcipher.** { *; }
-keep class net.zetetic.** { *; }
-keep class org.bouncycastle.crypto.generators.Argon2BytesGenerator { *; }
-keep class org.bouncycastle.crypto.generators.HKDFBytesGenerator { *; }
-keep class org.bouncycastle.crypto.params.** { *; }
-keep class org.bouncycastle.crypto.digests.SHA256Digest { *; }
-dontwarn org.bouncycastle.**
-dontwarn javax.naming.**
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class com.papic.vault.core.model.** { *; }
-keep class com.papic.vault.core.backup.** { *; }

# Strip verbose/debug logs in release builds to prevent accidental secret leakage
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
