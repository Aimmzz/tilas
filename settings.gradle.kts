pluginManagement {
    includeBuild("build-logic")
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
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "tilas"

include(":androidApp")
include(":shared")

include(":core:model")
include(":core:common")
include(":core:domain")
include(":core:database")
include(":core:datastore")
include(":core:storage")
include(":core:scanner")
include(":core:data")
include(":core:i18n")
include(":core:billing")
include(":core:designsystem")

include(":feature:documents")
include(":feature:scan")
include(":feature:editor")
include(":feature:export")
include(":feature:settings")
