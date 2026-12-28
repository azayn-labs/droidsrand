plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.azayn.standby"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.azayn.standby"
        minSdk = 31
        targetSdk = 37
        versionCode = 3
        versionName = "0.2"
    }

    // Puts the license texts inside the app, as the fonts' license requires.
    sourceSets["main"].assets.directories.add("../docs/licenses")

    // The release key comes from the environment. Without it, release builds are unsigned.
    val keystore = System.getenv("RELEASE_KEYSTORE")
    if (keystore != null) {
        signingConfigs.create("release") {
            storeFile = file(keystore)
            storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
            keyAlias = "release"
            keyPassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.core.ktx)
    testImplementation(libs.junit)
    // The Android stubs of org.json do nothing in unit tests.
    testImplementation(libs.json)
}
