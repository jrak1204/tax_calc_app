plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("com.google.devtools.ksp") version "2.0.21-1.0.28"
}

android {
    namespace = "taxcalc.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "taxcalc.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // Every build is signed with one fixed key (kept as GitHub secrets), so a new version installs
    // over the old one and keeps saved receipts. Without the key, Gradle's own debug key is used.
    val keystore = System.getenv("TAXCALC_KEYSTORE")
    signingConfigs {
        if (keystore != null) create("fixed") {
            storeFile = file(keystore)
            storePassword = System.getenv("TAXCALC_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("TAXCALC_KEY_ALIAS")
            keyPassword = System.getenv("TAXCALC_KEY_PASSWORD")
        }
    }
    buildTypes {
        getByName("debug") {
            if (keystore != null) signingConfig = signingConfigs.getByName("fixed")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":core"))
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.room:room-runtime:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
}
