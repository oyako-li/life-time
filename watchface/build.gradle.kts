plugins {
    id("com.android.application")
}

android {
    namespace = "com.oyakoli.countdown2045"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.oyakoli.countdown2045"
        minSdk = 33          // Wear OS 4 (Pixel Watch は WFF v1 対応)
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
}
