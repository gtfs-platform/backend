pluginManagement {
    includeBuild("build-logic")
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "mpk-lodz-api"

include(
    "app",
    "gtfs-db",
)
