pluginManagement {
    repositories {
        google()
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
if (providers.gradleProperty("fixtureMode").orNull.toBoolean()) gradle.startParameter.isOffline = true

rootProject.name = "star-sling"
include(":app")
include(":game-services")
project(":game-services").projectDir = file("vendor/game-services")
