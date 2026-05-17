plugins {
    alias(libs.plugins.spring.boot)
}

dependencies {
    implementation(project(":service"))
    implementation(project(":common"))

    implementation(libs.spring.boot.web)

    runtimeOnly(libs.postgresql.jdbc)
    runtimeOnly(libs.flyway.core)
    runtimeOnly(libs.flyway.postgresql)

    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spring.boot.test.mvc)
    testImplementation(libs.spock.spring)
}
