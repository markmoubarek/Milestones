plugins {
    id("com.android.application")
}

android {
    namespace = "com.mark.milestones"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mark.milestones"
        minSdk = 26          // java.time is built in from Android 8.0
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
