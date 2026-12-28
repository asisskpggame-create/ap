plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.lifeos.feature.dashboard"
        compileSdk = 36
        minSdk = 26
    }
    // JVM target = fast local/CI test loop for the pure-Kotlin card logic (no emulator needed).
    jvm()

    sourceSets {
        commonMain.dependencies {
            // Cards are derived from core-domain rules only; no dependency on other feature-* modules.
            api(project(":shared:core-domain"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
