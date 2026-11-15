rootProject.name = "recomposition-lens"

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

include(":recomposition-lens")
include(":recomposition-lens-noop")
include(":recomposition-lens-test")
include(":sample")
