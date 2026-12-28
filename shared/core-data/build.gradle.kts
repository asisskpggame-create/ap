plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
}

kotlin {
    android {
        namespace = "com.lifeos.core.data"
        compileSdk = 36
        minSdk = 26
    }
    // JVM target = fast local/CI test loop for pure-Kotlin logic (no emulator needed).
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(project(":shared:core-domain"))
            implementation(libs.androidx.room3.runtime)
            // Bundled SQLite reads legacy installations and runs JVM tests.
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain {
            kotlin.srcDir("src/crypto/kotlin")
            dependencies { implementation("net.zetetic:sqlcipher-android:4.22.0@aar") }
        }
        jvmMain { kotlin.srcDir("src/crypto/kotlin") }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspJvm", libs.androidx.room3.compiler)
}

room3 {
    // Required by the Room Gradle plugin; exported schemas are committed to git (ROADMAP P1-3 / DoD).
    schemaDirectory("$rootDir/docs/schemas")
}
