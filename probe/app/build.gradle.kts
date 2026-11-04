plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "app.lendsafe.probe"
    compileSdk = 34

    defaultConfig {
        applicationId = "app.lendsafe.probe"
        minSdk = 30
        targetSdk = 33
        versionCode = 1
        versionName = "0.0.1-probe"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

// No third-party dependencies on purpose. The Kotlin plugin adds the Kotlin standard library itself.
