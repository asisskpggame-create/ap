plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.lifeos.feature.sms"
        compileSdk = 36
        minSdk = 26
    }
    // JVM target = fast local/CI test loop for pure-Kotlin logic (no emulator needed).
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(project(":shared:core-domain"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
