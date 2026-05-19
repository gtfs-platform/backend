import java.util.Properties

plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

val rootProps = Properties().apply {
    file("../gradle.properties").inputStream().use {
        load(it)
    }
}

dependencies {
    implementation(
        "org.testcontainers:testcontainers-postgresql:${
            rootProps.getProperty("testcontainersVersion")
        }"
    )

    implementation(
        "org.flywaydb:flyway-core:${
            rootProps.getProperty("flywayVersion")
        }"
    )

    implementation(
        "org.flywaydb:flyway-database-postgresql:${
            rootProps.getProperty("flywayVersion")
        }"
    )

    implementation(
        "org.postgresql:postgresql:${rootProps.getProperty("postgresqlVersion")}"
    )
}
