import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    // NB : AGP 9.x embarque le support Kotlin ; on n'applique PAS « kotlin.android » (conflit
    // d'extension « kotlin »). Les plugins compilateur Kotlin ci-dessous restent nécessaires.
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
}

// Propriétés de ligne de commande (voir docs/FIREBASE.md) :
//   -PuseFakeAuth=false       → injecte FirebaseAuthRepository (le vrai Firebase).
//   -PuseAuthEmulator=true    → Firebase Auth pointe vers l'émulateur local.
//   -PauthEmulatorHost=host:port (défaut 10.0.2.2:9099, l'hôte vu depuis l'émulateur Android).
//
// Par DÉFAUT on branche `FakeAuthRepository` : l'app tourne sans réseau ni projet Firebase, comme
// la version iOS (`AppDependencies` y injecte `FakeAuthService` par défaut). Le `google-services.json`
// versionné ne contient que des valeurs factices ; il faut le remplacer pour passer en Firebase réel.
val useFakeAuth = (project.findProperty("useFakeAuth") as String?)?.toBoolean() ?: true
val useAuthEmulator = (project.findProperty("useAuthEmulator") as String?)?.toBoolean() ?: false
val authEmulatorHost = (project.findProperty("authEmulatorHost") as String?) ?: "10.0.2.2:9099"

android {
    namespace = "com.cachecrout.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.cachecrout.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("boolean", "USE_FAKE_AUTH", useFakeAuth.toString())
        buildConfigField("boolean", "USE_AUTH_EMULATOR", useAuthEmulator.toString())
        buildConfigField("String", "AUTH_EMULATOR_HOST", "\"$authEmulatorHost\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        // firebase-auth (BoM 35) est compilé avec une version de métadonnées Kotlin plus récente
        // que le Kotlin intégré d'AGP 9.4.1. On ignore le contrôle de version des métadonnées.
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

dependencies {
    // AndroidX de base + splash + appcompat (locales / night mode)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)

    // Lifecycle (ViewModel + collectAsStateWithLifecycle)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Navigation (routes typées)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Coroutines (+ await() sur les Task Firebase)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)

    // Tests unitaires
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    // Tests instrumentés / Compose UI
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
