pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.2"
    id("dev.kikugie.loom-back-compat") version "0.4.3"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Phase 1: full 1.21 -> 1.21.11 coverage (1.21/1.21.1, 1.21.2/1.21.3, 1.21.4, 1.21.5, 1.21.6-1.21.8, 1.21.9-1.21.10, 1.21.11)
        // Phase 2 will add 26.1 -> 26.4.1 on Java 25.
        versions("1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11")
        vcsVersion = "1.21.1"
    }
}

rootProject.name = "Fuyuki Client"
