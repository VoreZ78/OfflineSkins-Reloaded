plugins {
    id("java")
}

group = "vorez.plugins.server"
version = "1.0.0"
description = "An OfflineSkins Reloaded plugin for Share System support"

repositories {
    mavenCentral()
    maven("https://" + "hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://" + "oss.sonatype.org/content/repositories/snapshots/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:1.20.1-R0.1-SNAPSHOT")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
    withSourcesJar()
}

tasks {
    processResources {
        val props = mapOf("version" to version, "description" to project.description)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }
}
