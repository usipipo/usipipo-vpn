# Minificación activa en release desde la fase 4 (ver app/build.gradle.kts).
# Lo que no aparece aquí lo resuelven las consumer rules de las propias librerías
# (Compose, kotlinx.coroutines, androidx.lifecycle).

# La librería de WireGuard usa JNI: sin esto, R8 elimina las clases nativas.
-keep class com.wireguard.** { *; }

# ZXing embebido: el launcher de intents y DecoratedBarcodeView se construyen
# por reflexión; sin esto, R8 puede eliminar la activity de captura.
-keep class com.journeyapps.** { *; }
-dontwarn com.google.zxing.**

# Metadatos que Compose y las librerías leen en runtime.
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

# Anotaciones JSR-305 referenciadas por WireGuard (javax.annotation.Nonnull y
# javax.annotation.meta.TypeQualifierDefault). No están en el classpath y su
# retención es CLASS: no se leen en runtime, así que se silencian.
-dontwarn javax.annotation.**

# slf4j-api llega como dependencia transitiva de Ktor client, pero la app no
# trae ningún binding de slf4j (slf4j-simple, logback…). Al hacer minify en
# release, R8 falla porque LoggerFactory.bind() referencia
# org.slf4j.impl.StaticLoggerBinder y no lo encuentra en el classpath. Sin
# binding, slf4j usa su logger NOP y la app funciona igual, así que solo se
# silencia la advertencia de R8 en lugar de agregar una librería al APK.
-dontwarn org.slf4j.impl.**
