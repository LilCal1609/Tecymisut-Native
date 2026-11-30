# Giữ nguyên các lớp cần cho Media3 / OkHttp / Coroutines khi R8 thu gọn
-keepattributes *Annotation*
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
