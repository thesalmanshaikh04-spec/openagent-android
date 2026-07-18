# Add project specific ProGuard rules here.

# Keep annotations and source info for stack traces.
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# ── kotlinx.serialization ───────────────────────────────────────────────────
# Generated serializers reference the @Serializable classes by name; without
# these rules R8 strips them and serialization crashes at runtime.
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# All @Serializable data classes in our modules. Keep the class itself and
# its no-arg constructor (kotlinx.serialization generates one).
-keep, includedescriptorclasses @kotlinx.serialization.Serializable class * {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

# ── Room entities ───────────────────────────────────────────────────────────
# Room generates reflection-based DAO impls at compile time (KSP), so the
# entities don't strictly need to be kept, but their column types must be.
# Keep all classes under our entity packages to be safe.
-keep class com.tanvirts.turja.openagent.core.database.entity.** { *; }

# ── Hilt ────────────────────────────────────────────────────────────────────
# Hilt generates classes with names like Hilt_* and *_Impl; the @HiltAndroidApp
# entry point must be kept.
-keep class com.tanvirts.turja.openagent.OpenAgentApp { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel { *; }
-keep @dagger.hilt.android.HiltAndroidApp class *
-keep @dagger.hilt.android.AndroidEntryPoint class *

# ── Jsoup ───────────────────────────────────────────────────────────────────
# Jsoup reflectively accesses some members; the default consumer rules cover
# most of it but we add explicit safety for our HTML fetcher.
-keep class org.jsoup.nodes.** { *; }
-keep class org.jsoup.select.** { *; }
-dontwarn org.jsoup.**
-dontwarn org.jsoup.helper.W3CDom

# ── OkHttp / Retrofit ───────────────────────────────────────────────────────
# Default consumer rules are good; these are belt-and-braces.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ── MCP / Research DTOs ─────────────────────────────────────────────────────
# All serialization payloads for MCP JSON-RPC, research findings, etc.
-keep class com.tanvirts.turja.openagent.core.mcp.model.** { *; }
-keep class com.tanvirts.turja.openagent.core.research.model.** { *; }  # Phase 4b
-keep class com.tanvirts.turja.openagent.search.duckduckgo.dto.** { *; }

# ── Compose ─────────────────────────────────────────────────────────────────
# Compose ships with its own consumer rules; nothing to add here.

# ── Kotlin coroutines ───────────────────────────────────────────────────────
# Keep stack recovery metadata.
-keepclassmembernames class kotlinx.coroutines.** {
    volatile <fields>;
}
