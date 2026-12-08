import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

val secretsFile = rootProject.file("secrets.properties")
val secrets = Properties().apply { if (secretsFile.exists()) secretsFile.inputStream().use { load(it) } }
fun secret(key: String): String = secrets.getProperty(key) ?: System.getenv(key)
    ?: throw GradleException("Missing secret '$key'. Copy secrets.properties.example to secrets.properties or set env var $key.")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.aleksekhhin.lovence"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.aleksekhhin.lovence"
        minSdk = 26            // Android 8.0, confirmed 2026-10-02
        targetSdk = 37
        versionCode = 3
        versionName = "1.1"
        buildConfigField("String", "SKARB_CLIENT_ID", "\"${secret("SKARB_CLIENT_ID")}\"")
        buildConfigField("String", "APPSFLYER_DEV_KEY", "\"${secret("APPSFLYER_DEV_KEY")}\"")
        buildConfigField("String", "ADAPTY_PUBLIC_KEY", "\"${secret("ADAPTY_PUBLIC_KEY")}\"")
        buildConfigField("String", "AMPLITUDE_API_KEY", "\"${secret("AMPLITUDE_API_KEY")}\"")
    }

    // Upload key for Google Play. The keystore and its passwords live in secrets.properties (git-ignored);
    // without them the release build type is simply unsigned, so debug/releaseCheck builds never need them.
    signingConfigs {
        if (secrets.getProperty("KEYSTORE_PATH") != null) create("upload") {
            storeFile = file(secret("KEYSTORE_PATH")); storePassword = secret("KEYSTORE_PASSWORD")
            keyAlias = secret("KEY_ALIAS"); keyPassword = secret("KEY_PASSWORD")
        }
    }

    buildTypes {
        debug { isPseudoLocalesEnabled = true }
        release {
            signingConfig = signingConfigs.findByName("upload")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("releaseCheck") {           // release + debug signing, for on-device checks of R8 behaviour
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }

    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }
    buildFeatures { compose = true; buildConfig = true }
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation.compose)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.navigation)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.serialization.json)
    implementation(libs.core.ktx)
    implementation(libs.core.splashscreen)
    implementation(libs.work.runtime)
    implementation(platform(libs.adapty.bom))
    implementation(libs.adapty.sdk)
    implementation(libs.adapty.ui)
    implementation(libs.billing)   // Adapty declares Billing 7; Play requires 8+
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.auth)   // anonymous sign-in: the AI proxy wants a Firebase ID token
    implementation(libs.appsflyer)
    implementation(libs.amplitude)
    implementation(libs.play.services.auth.blockstore)   // web2app: the buyer's link survives a reinstall
    implementation(libs.installreferrer)
    implementation(libs.skarb)   // no protobuf-javalite exclude: no Firestore in this app

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.koin.test)
    testImplementation(libs.koin.test.junit4)
}
