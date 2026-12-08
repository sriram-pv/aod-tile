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
        versionCode = 2
        versionName = "2.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
