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

rootProject.name = "AppleMusicAndroid"

include(":app")
include(":core:model")
include(":core:designsystem")
include(":core:network")
include(":core:auth")
include(":core:playback")
include(":core:data")
include(":feature:home")
include(":feature:newtab")
include(":feature:radio")
include(":feature:library")
include(":feature:search")
include(":feature:nowplaying")
