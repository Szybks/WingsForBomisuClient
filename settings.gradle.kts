// © 2026 Tadeusz Stagraczyński (Szybka) · Bomisu.pl — wszelkie prawa zastrzeżone; zob. LICENSE.md.

pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "WingsForBomisuClient"

include("legacy-1.21")
include("modern-26")
