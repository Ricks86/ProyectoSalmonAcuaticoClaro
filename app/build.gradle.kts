import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Carga segura y dinámica de credenciales de firma digital (ignorado por Git)
val keystorePropertiesFile = rootProject.file("keystore.properties").takeIf { it.exists() }
    ?: project.file("keystore.properties").takeIf { it.exists() }

val keystoreProperties = Properties().apply {
    keystorePropertiesFile?.let { load(FileInputStream(it)) }
}

android {
    namespace = "com.example.aquacheck"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.aquacheck"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    /**
     * GUÍA DE FIRMA DIGITAL DE APK RELEASE (EVALUACIÓN PARCIAL 4):
     * 1. Generar la llave en Android Studio: Build > Generate Signed Bundle / APK > APK > Create new...
     *    o por consola: keytool -genkey -v -keystore aquacheck-release.jks -alias aquacheck -keyalg RSA -keysize 2048 -validity 10000
     * 2. Crear 'keystore.properties' en la raíz (usando 'keystore.properties.template').
     * 3. Completar STORE_FILE, STORE_PASSWORD, KEY_ALIAS y KEY_PASSWORD en keystore.properties.
     * 4. Compilar con: ./gradlew assembleRelease
     * NOTA: 'keystore.properties' y '*.jks' están protegidos en .gitignore para evitar fugas a GitHub.
     */
    signingConfigs {
        create("release") {
            if (keystorePropertiesFile != null) {
                val storeFilePath = keystoreProperties.getProperty("STORE_FILE")
                if (!storeFilePath.isNullOrBlank()) {
                    storeFile = rootProject.file(storeFilePath).takeIf { it.exists() }
                        ?: project.file(storeFilePath)
                }
                storePassword = keystoreProperties.getProperty("STORE_PASSWORD")
                keyAlias = keystoreProperties.getProperty("KEY_ALIAS")
                keyPassword = keystoreProperties.getProperty("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            optimization {
                enable = false
            }
            if (keystorePropertiesFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    
    // ViewModel
    implementation(libs.lifecycle.viewmodel.compose)
    
    // Navigation
    implementation(libs.navigation.compose)
    
    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // DataStore (Preferences)
    implementation(libs.androidx.datastore.preferences)

    // WorkManager (Background Sync)
    implementation(libs.androidx.work.runtime.ktx)

    // Retrofit & OkHttp (Networking & REST API)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}