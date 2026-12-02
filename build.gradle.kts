// © 2026 Tadeusz Stagraczyński (Szybka) · Bomisu.pl — wszelkie prawa zastrzeżone; zob. LICENSE.md.

plugins {
    base
}

val collectJars = tasks.register<Copy>("collectJars") {
    dependsOn(":legacy-1.21:remapJar", ":modern-26:jar")
    from(project(":legacy-1.21").layout.buildDirectory.dir("libs")) {
        include("WingsForBomisuClient-*.jar")
        exclude("*-dev.jar", "*-sources.jar")
    }
    from(project(":modern-26").layout.buildDirectory.dir("libs")) {
        include("WingsForBomisuClient-*.jar")
        exclude("*-dev.jar", "*-sources.jar")
    }
    into(layout.buildDirectory.dir("libs"))
}

tasks.named("assemble") {
    dependsOn(collectJars)
}
