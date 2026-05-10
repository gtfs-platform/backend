plugins {
    alias(libs.plugins.spring.boot)
}

dependencies {
    implementation(project(":service"))
    implementation(project(":common"))

    implementation(libs.spring.boot.web)

    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spock.spring)
}
