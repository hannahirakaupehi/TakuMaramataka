// build.gradle.kts (Project-level)

buildscript {

    val agpVersion by extra("8.1.2") // Use stable AGP version
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:$agpVersion")
        // Add other classpaths if needed
    }
}

plugins {
    // Use either direct versioned plugins OR aliases — not both
    // This version uses aliases only, assuming your libs.versions.toml is set up

    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}