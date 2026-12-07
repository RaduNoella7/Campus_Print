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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "exam_24rp02385"
include(":app")

// The complete Campus Print Centre app is kept in the android/ folder.
// Include it here so Android Studio can open this repository root and run
// the finished app alongside the backend and project documentation.
include(":printcentre")
project(":printcentre").projectDir = file("android/app")
 
