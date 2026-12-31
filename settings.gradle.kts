pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Reweath"
include(":app")
include(":core:model")
include(":core:network")
include(":core:storage")
include(":core:liquid-glass")
include(":core:design-system")
include(":core:atmosphere")
include(":weather:radar")
include(":weather:alerts")
include(":weather:forecast")
include(":weather:spatial")
include(":weather:intelligence")
include(":wear-sync")
if (file("wear/build.gradle.kts").exists()) {
    include(":wear")
}
