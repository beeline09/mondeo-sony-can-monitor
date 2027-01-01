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
        gradlePluginPortal {
            content {
                includeGroupByRegex("org\\.gradle\\.toolchains.*")
            }
        }
    }
}

plugins {
    // Lets Gradle download JDK 17 automatically where it is not installed
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        // Libraries that are published on JitPack only
        maven("https://jitpack.io") {
            content {
                includeGroup("com.github.mik3y")
            }
        }
    }
}

rootProject.name = "MondeoSonyCAN"

include(":app")
include(":modmenu")
