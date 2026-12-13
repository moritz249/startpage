# R8 rules for the native app (release and preview builds). Libraries bring their own rules
# (kotlinx.serialization, coroutines, Compose, zxing); these cover the rest.

# WebImport: the hidden WebView calls these methods by name through the JavaScript bridge
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Ktor (CIO engine) and its optional logging refer to classes that don't exist on Android
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
-dontwarn io.ktor.util.debug.**
