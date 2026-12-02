// © 2026 Tadeusz Stagraczyński (Szybka) · Bomisu.pl — wszelkie prawa zastrzeżone; zob. LICENSE.md.

plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.18.4"
}

val modVersion = providers.gradleProperty("mod_version").get()
version = "$modVersion+mc1.21.4-1.21.11"
group = providers.gradleProperty("maven_group").get()

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get())
}

repositories {
    maven("https://maven.fabricmc.net/") {
        name = "Fabric"
    }
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${providers.gradleProperty("mc_legacy_version").get()}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fapi_legacy_version").get()}")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.processResources {
    inputs.property("version", project.version.toString())
    filesMatching("fabric.mod.json") {
        expand("version" to project.version.toString())
    }
}
