
val versions = mapOf(
    "mapstructVersion" to "1.5.5.Final",
    "kafkaAvroSerializerVersion" to "8.0.0",
    "mapstructBindingVersion" to "0.2.0",
    "logbackClassicVersion" to "1.5.18",
    "reactorTestVersion" to "3.7.12",
    "shardingsphereVersion" to "5.5.2",
    "avroSchemasVersion" to "1.0-SNAPSHOT"
)

plugins {
    idea
    java
    id("org.springframework.boot") version "3.5.7"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "net.iotplatform"
version = "0.0.1-SNAPSHOT"
description = "device-collector"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(24)
    }
}

dependencyManagement {
    imports {
        mavenBom("io.opentelemetry.instrumentation:opentelemetry-instrumentation-bom:2.15.0")
    }
}

configurations.all {
    exclude(group = "com.sun.xml.bind", module = "jaxb-core")
    resolutionStrategy.cacheChangingModulesFor(0, "seconds")
}

dependencies {

    implementation("net.iotplatform:avro-schemas:${versions["avroSchemasVersion"]}")

    // SPRING
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // KAFKA
    implementation("io.confluent:kafka-avro-serializer:${versions["kafkaAvroSerializerVersion"]}")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("io.projectreactor:reactor-core")

    // OBSERVABILITY
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("io.opentelemetry:opentelemetry-exporter-otlp")
    implementation("io.micrometer:micrometer-observation")
    implementation("io.micrometer:micrometer-tracing")
    implementation("io.micrometer:micrometer-tracing-bridge-otel")
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")
    implementation("io.opentelemetry.instrumentation:opentelemetry-spring-boot-starter")
    implementation("ch.qos.logback:logback-classic:${versions["logbackClassicVersion"]}")

    // PERSISTENCE
    runtimeOnly("org.postgresql:postgresql")
    implementation("org.apache.shardingsphere:shardingsphere-jdbc:${versions["shardingsphereVersion"]}")

    // HELPERS
    compileOnly("org.projectlombok:lombok")
    compileOnly("org.mapstruct:mapstruct:${versions["mapstructVersion"]}")
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor("org.mapstruct:mapstruct-processor:${versions["mapstructVersion"]}")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:${versions["mapstructBindingVersion"]}")
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // TEST
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:kafka")
    testImplementation("org.springframework.kafka:spring-kafka-test")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("io.projectreactor:reactor-test:${versions["reactorTestVersion"]}")
}


tasks.withType<Test> {
    useJUnitPlatform()
    filter {
        includeTestsMatching("net.iotplatform.devicecollector.spec.unit.*") // только unit-тесты в пакете unit
    }
}

/*
──────────────────────────────────────────────────────
============== Resolve NEXUS credentials =============
──────────────────────────────────────────────────────
*/

file(".env").takeIf { it.exists() }?.readLines()
    ?.filter{ it.isNotBlank() && !it.trimStart().startsWith("#") && it.contains("=")}
    ?.forEach {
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

repositories {
    mavenLocal()
    mavenCentral()
    maven {
        url = uri("https://packages.confluent.io/maven/")
    }
    maven {
        url = uri(nexusUrl)
        isAllowInsecureProtocol = true
        credentials {
            username = nexusUser
            password = nexusPassword
        }
    }
}
