enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS") // Bu kalabilir, başka bir özellik için

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SpecialNote2Kmm"
include(":androidApp")
include(":shared")