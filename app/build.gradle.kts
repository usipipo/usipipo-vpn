plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Firma de la release. Las cuatro variables de entorno las inyecta GitHub Actions al
// publicar una release (ver .github/workflows/release.yml); el keystore viaja en base64
// dentro de un secreto y nunca se commitea. Si las variables no existen (build local, PR,
// disparo manual del workflow), la variante release se compila SIN firmar.
private data class ReleaseSigning(
    val keystoreFile: String,
    val keystorePassword: String,
    val keyAlias: String,
    val keyPassword: String,
)

private val releaseSigning: ReleaseSigning? = run {
    val store = System.getenv("ANDROID_KEYSTORE_FILE")
    val storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
    val alias = System.getenv("ANDROID_KEY_ALIAS")
    val keyPass = System.getenv("ANDROID_KEY_PASSWORD")
    if (!store.isNullOrEmpty() && !storePassword.isNullOrEmpty() &&
        !alias.isNullOrEmpty() && !keyPass.isNullOrEmpty()
    ) {
        ReleaseSigning(store, storePassword, alias, keyPass)
    } else {
        null
    }
}

// Token de IPinfo Lite (proveedor principal de geolocalización). Lo inyecta
// GitHub Actions desde el secret IPINFO_TOKEN. Si no está, el build NO falla:
// el proveedor principal se salta y el de respaldo da el país.
private val ipinfoToken: String = (System.getenv("IPINFO_TOKEN") ?: "").replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.usipipo.vpn"
    compileSdk = 37

    signingConfigs {
        releaseSigning?.let { signing ->
            create("release") {
                storeFile = file(signing.keystoreFile)
                storePassword = signing.keystorePassword
                keyAlias = signing.keyAlias
                keyPassword = signing.keyPassword
            }
        }
    }

    defaultConfig {
        applicationId = "com.usipipo.vpn"
        minSdk = 26
        targetSdk = 36
        // La release derivada de una etiqueta inyecta -PVERSION_NAME / -PVERSION_CODE;
        // sin etiqueta se mantienen los valores por defecto de la fase 0.
        versionCode = (project.findProperty("VERSION_CODE") as? String)?.toIntOrNull() ?: 1
        versionName = (project.findProperty("VERSION_NAME") as? String) ?: "0.1.0"
        // Token del proveedor principal de geolocalización. Vacío si el secret no
        // está disponible: la app sigue funcionando (sin país, o con el respaldo).
        buildConfigField("String", "IPINFO_TOKEN", "\"$ipinfoToken\"")

        // Base URL de la API de control plane usipipo-ctrl. Se inyecta por build;
        // el cliente lee BuildConfig con fallback al endpoint de produccion.
        buildConfigField("String", "USIPIPO_API_BASE_URL", "\"https://api.usipipo.dpdns.org\"")
    }

    buildTypes {
        release {
            if (releaseSigning != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            // Fase 4: minificación y reducción de recursos activas. Las reglas
            // que lo necesitan están en proguard-rules.pro (WireGuard usa JNI y
            // ZXing se construye por reflexión).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // La librería tunnel de WireGuard pide desugaring de la librería central.
        isCoreLibraryDesugaringEnabled = true
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.kotlinx.coroutines.android)

    // Cliente HTTP de la API de usipipo-ctrl: Ktor con JSON (serialización de Kotlin).
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.json)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.client.cio)
    implementation(libs.kotlinx.serialization.json)

    // Motor del túnel (librería oficial de WireGuard para Android)
    implementation(libs.wireguard.tunnel)

    // Desbloqueo biométrico (BiometricPrompt, con respaldo de credencial de dispositivo)
    implementation(libs.biometric)

    // BiometricPrompt cuelga de un FragmentManager: hace falta FragmentActivity. La
    // versión se fija a mano porque biometric 1.1.0 arrastra fragment 1.2.5, demasiado
    // antigua para registerForActivityResult (lint lo exige >= 1.3.0).
    implementation(libs.androidx.fragment)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // Escáner QR offline (no depende de Google Play Services)
    implementation(libs.zxing.embedded)
    implementation(libs.zxing.core)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.json)
    testImplementation(libs.ktor.client.mock)
}
