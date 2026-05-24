plugins {
    alias(libs.plugins.spring.boot)
}

val integrationTest: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.getByName("main").output
    runtimeClasspath += output + compileClasspath
}

configurations[integrationTest.implementationConfigurationName]
    .extendsFrom(configurations[sourceSets.getByName("test").implementationConfigurationName])
configurations[integrationTest.runtimeOnlyConfigurationName]
    .extendsFrom(configurations[sourceSets.getByName("test").runtimeOnlyConfigurationName])

tasks.register("integrationTest", Test::class.java) {
    group = "verification"
    testClassesDirs = integrationTest.output.classesDirs
    classpath = integrationTest.runtimeClasspath
    useJUnitPlatform()
    shouldRunAfter(tasks.named("test"))
}

dependencies {
    implementation(project(":service"))
    implementation(project(":common"))

    implementation(libs.spring.boot.web)
    implementation(libs.spring.boot.validation)
    implementation(libs.springdoc.openapi)

    runtimeOnly(libs.postgresql.jdbc)
    runtimeOnly(libs.flyway.core)
    runtimeOnly(libs.flyway.postgresql)

    testImplementation(libs.spring.boot.test.mvc)
    testImplementation(libs.spock.spring)

    "integrationTestImplementation"(libs.testcontainers.postgresql)
    "integrationTestImplementation"(libs.spring.boot.testcontainers)
}
