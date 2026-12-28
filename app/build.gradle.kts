plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.azayn.standby"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.azayn.standby"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "0.1-probe"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
