plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.lifeos.core.domain"
        compileSdk = 36
        minSdk = 26
    }
    // JVM target = fast local/CI test loop for pure-Kotlin logic (no emulator needed).
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(project(":shared:core-common"))
            implementation(libs.okio)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
