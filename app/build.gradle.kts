plugins {
    id("com.android.application")
}

android {
    namespace = "com.aodtile.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aodtile.app"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
