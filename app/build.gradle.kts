plugins {
    id("gtfs.spring-conventions")
    id("gtfs.spock-conventions")
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.protobuf)
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
}

dependencies {
    implementation(project(":gtfs-db"))

    implementation(libs.spring.boot.web)
    implementation(libs.spring.boot.validation)
    implementation(libs.spring.boot.jooq)
    implementation(libs.spring.modulith.api)
    implementation(libs.springdoc.openapi)
    implementation(libs.jooq)
    implementation(libs.flyway.core)
    implementation(libs.postgresql.jdbc)
    implementation(libs.caffeine)
    implementation(libs.commons.csv)
    implementation(libs.protobuf.java)
    implementation(libs.protobuf.utils)
    runtimeOnly(libs.flyway.postgresql)
    annotationProcessor(libs.spring.boot.configuration.processor)

    testImplementation(libs.spock.spring)
    testImplementation(libs.spring.boot.test.mvc)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.spring.modulith.core)
    testImplementation(libs.archunit)
}
