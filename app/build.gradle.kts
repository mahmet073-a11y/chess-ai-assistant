plugins {
    id("com.android.application")
}

android {
    namespace = "com.chessassistant.training"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.chessassistant.training"
        minSdk = 26
        targetSdk = 28
        versionCode = 4
        versionName = "0.4"
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
