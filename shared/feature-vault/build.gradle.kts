plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
}

// Only androidMain contains composables. The JVM target tests the plain Kotlin model.
composeCompiler {
    targetKotlinPlatforms.set(setOf(org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.androidJvm))
}

kotlin {
    android {
        namespace = "com.lifeos.feature.vault"
        compileSdk = 36
        minSdk = 26
        androidResources { enable = true }
    }
    // JVM target = fast local/CI test loop for the cipher contract (no emulator needed).
    jvm()

    sourceSets {
        commonMain.dependencies {
            // AppResult/AppError come from core-common through core-domain.
            api(project(":shared:core-domain"))
            // StateFlow is part of VaultController's public API (P5-2m), hence `api`.
            api(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.compose.ui)
            implementation(libs.androidx.compose.material3)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
