import org.gradle.api.publish.maven.MavenPublication

val versions = mapOf(
    "avroVersion" to "1.12.1"
)

plugins {
    idea
    java
    id("maven-publish")
    id("java-library")
    id("com.github.davidmc24.gradle.plugin.avro") version "1.9.1"
}

group = "net.iotplatform"
version = "1.0-SNAPSHOT"
description = "avro-schemas"

java {
    withSourcesJar()
}

repositories {
    mavenCentral()
}

configurations.all { resolutionStrategy.cacheChangingModulesFor(0, "seconds") }

dependencies {

    implementation("org.apache.avro:avro:${versions["avroVersion"]}")
}

/*
──────────────────────────────────────────────────────
============== Resolve NEXUS credentials ==============
──────────────────────────────────────────────────────
*/
file(".env").takeIf { it.exists() }?.readLines()?.forEach {
    val (k, v) = it.split("=", limit = 2)
    System.setProperty(k.trim(), v.trim())
    logger.lifecycle("${k.trim()}=${v.trim()}")
}

val nexusUrl = System.getenv("NEXUS_URL") ?: System.getProperty("NEXUS_URL")
val nexusUser = System.getenv("NEXUS_USERNAME") ?: System.getProperty("NEXUS_USERNAME")
val nexusPassword = System.getenv("NEXUS_PASSWORD") ?: System.getProperty("NEXUS_PASSWORD")

if (nexusUrl.isNullOrBlank() || nexusUser.isNullOrBlank() || nexusPassword.isNullOrBlank()) {
    throw GradleException(
        "NEXUS details are not set. Create a .env file with correct properties: " +
                "NEXUS_URL, NEXUS_USERNAME, NEXUS_PASSWORD"
    )
}

/*
──────────────────────────────────────────────────────
============== Nexus Publishing ==============
──────────────────────────────────────────────────────
*/
publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            groupId = "net.iotplatform"
            artifactId = project.name
            version = project.version.toString()

            pom {
                name.set("Avro Schemas Library")
                description.set("Shared Avro schemas for all services")
            }
        }
    }

    repositories {
        maven {
            name = "nexus"
            url = uri(nexusUrl)
            isAllowInsecureProtocol = true
            credentials {
                username = nexusUser
                password = nexusPassword
            }
        }
    }
}
