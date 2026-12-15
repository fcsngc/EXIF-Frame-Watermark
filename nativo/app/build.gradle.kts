plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
// Plugins resolvidos via classpath do build.gradle.kts raiz.

import java.io.FileInputStream
import java.util.Properties

// Assinatura oficial (troca 2.0.0): as credenciais vivem FORA do
// projeto, no keystore.properties do app atual
// (~/workspace/android-apk/keystore.properties, mesma chave do
// exif-frame-release.keystore) — nada de segredo neste repositório.
// Caminho alternativo via variável de ambiente
// LENZFRAME_KEYSTORE_PROPERTIES; senhas/alias também aceitam
// LENZFRAME_STORE_PASSWORD / LENZFRAME_KEY_PASSWORD /
// LENZFRAME_KEY_ALIAS / LENZFRAME_STORE_FILE. Sem o arquivo, o
// build release falha na assinatura (nunca assina com debug).
val keystoreProps = Properties()
val keystorePropsFile = System.getenv("LENZFRAME_KEYSTORE_PROPERTIES")
    ?.let { file(it) }
    ?: file("$rootDir/../android-apk/keystore.properties")
if (keystorePropsFile.exists()) {
    FileInputStream(keystorePropsFile).use { keystoreProps.load(it) }
}
fun signingValue(env: String, prop: String): String? =
    System.getenv(env)?.takeIf { it.isNotBlank() }
        ?: keystoreProps.getProperty(prop)?.takeIf { it.isNotBlank() }

android {
    namespace = "com.flavio.exifframe.nativeapp"
    // Android 17 (API 37). ATENÇÃO toolchain: o AGP 8.13.0 da raiz só
    // é testado até compileSdk 36.1 — API 37 pede AGP >= 9.1.1, que por
    // sua vez exige Gradle >= 9.3.1 e Kotlin >= 2.2.10 (Kotlin embutido
    // no AGP 9, sem o plugin org.jetbrains.kotlin.android). Enquanto o
    // Gradle local for o 8.14.3, o build segue no AGP 8.13 com o aviso
    // suprimido em gradle.properties (android.suppressUnsupportedCompileSdk);
    // compila contra o android-37 instalado, mas fora da configuração
    // oficialmente suportada. Ao migrar pro AGP 9, remover a supressão.
    compileSdk = 37

    defaultConfig {
        // Pacote OFICIAL (troca 2.0.0, 2026-12-15): mesmo
        // applicationId e mesma chave do app atual da Play — instala
        // POR CIMA dele, preservando dados do aparelho e o Pro já
        // comprado (produto lenzframe_pro). O pacote de testes
        // .native (0.70.0/72) fica pra trás como app separado.
        applicationId = "com.flavio.exifframe"
        minSdk = 26
        targetSdk = 37
        versionCode = 100
        versionName = "2.0.0"
    }

    signingConfigs {
        // Chave DEBUG fixa do projeto (debug.keystore na raiz, senha
        // padrão "android" — não é segredo de produção): a chave
        // automática do AGP mora em ~/.android e sumiu num restart
        // da VM (2026-12-15), trocando a assinatura e quebrando a
        // instalação por cima. Com a chave no projeto, todo build
        // debug assina igual, em qualquer HOME.
        getByName("debug") {
            storeFile = file("../debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        // Chave oficial de produção (a mesma do app atual/Play,
        // cert SHA-256 15:93:A6:DD…F8:D8): valores só do
        // keystore.properties externo / ambiente (ver topo).
        create("release") {
            val store = signingValue("LENZFRAME_STORE_FILE", "storeFile")
            if (store != null) {
                storeFile = file(store)
            }
            storePassword = signingValue(
                "LENZFRAME_STORE_PASSWORD", "storePassword",
            )
            keyAlias = signingValue("LENZFRAME_KEY_ALIAS", "keyAlias")
            keyPassword = signingValue(
                "LENZFRAME_KEY_PASSWORD", "keyPassword",
            )
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        // Release oficial 2.0.0: R8 (minify + shrink) e assinatura
        // de produção — é o AAB da Play e o APK de instalação por
        // cima do app atual.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        // Variante otimizada = mesmo código/versão/assinatura
        // oficial da release (R8 + shrink, sem debuggable), mantida
        // como APK de medição/instalação direta. Desde a troca
        // 2.0.0 ela NÃO usa mais a chave debug: instala por cima do
        // app oficial, não do antigo pacote .native de testes.
        // Baseline Profile de verdade exige geração em aparelho
        // físico (macrobenchmark) — fora da VM, fica pra depois.
        // Regenerar: gradle assembleOptimized (ver README).
        create("optimized") {
            initWith(getByName("release"))
            // Sem isto, o Gradle casa as variantes das bibliotecas
            // pelo nome "optimized" (que não existe nelas) e resolve
            // versões antigas fora do cache (coroutines 1.7.3).
            matchingFallbacks += listOf("release")
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            // signingConfig herdada da release (chave oficial).
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.06.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    // Play Billing oficial (produto lenzframe_pro, desbloqueio único).
    implementation("com.android.billingclient:billing-ktx:8.3.0")
    // Avaliação na Play após exportar (só instalação da Play, com freio próprio).
    implementation("com.google.android.play:review-ktx:2.0.2")
}
