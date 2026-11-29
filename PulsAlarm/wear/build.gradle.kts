plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "de.vitali.pulsalarm.wear"
    compileSdk = 35

    defaultConfig {
        // Muss identisch mit der Handy-App sein, sonst finden sich die Apps nicht
        applicationId = "de.vitali.pulsalarm"
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    // Fester Schlüssel: Uhr- und Handy-App müssen gleich signiert sein
    signingConfigs {
        getByName("debug") {
            storeFile = rootProject.file("pulsalarm.jks")
            storePassword = "pulsalarm"
            keyAlias = "pulsalarm"
            keyPassword = "pulsalarm"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("com.google.android.gms:play-services-wearable:19.0.0")
}
