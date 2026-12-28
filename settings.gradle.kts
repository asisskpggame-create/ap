pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "life-os"

include(":androidApp")
include(":shared:core-common")
include(":shared:core-domain")
include(":shared:core-data")
include(":shared:feature-sms")
include(":shared:feature-finance")
include(":shared:feature-tasks")
include(":shared:feature-dashboard")
include(":shared:feature-vault")
