plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.elodin.meniscus"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.elodin.meniscus"
        minSdk = 26        // oldest supported: Android 8
        targetSdk = 36
        versionCode = 2
        versionName = "0.2"
    }

    // Same key on every build, so a new APK installs over the old one.
    // Test builds only. Never use this key for a real release.
    signingConfigs {
        getByName("debug") {
            storeFile = rootProject.file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.06.00"))
    implementation("androidx.compose.material3:material3")        // UI components
    implementation("androidx.compose.foundation:foundation")      // layouts, insets
    implementation("androidx.activity:activity-compose:1.10.1")   // connects Compose to the app screen
}
