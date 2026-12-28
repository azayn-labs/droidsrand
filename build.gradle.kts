buildscript {
    dependencies {
        // Keeps the Android plugin's built-in Kotlin on the same version as the Compose compiler.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
