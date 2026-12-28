plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.lifeos.core.common"
        compileSdk = 36
        minSdk = 26
    }
    // JVM target = fast local/CI test loop for pure-Kotlin logic (no emulator needed).
    jvm()

    sourceSets {
        commonMain.dependencies {
            // api: LocalDate/TimeZone appear in this module's public API (JalaliDate, CalendarDateEngine).
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
