rootProject.name = "base-kmp"

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":base-ui")
include(":catalog:shared")
include(":catalog:androidApp")
include(":catalog:benchmark")
