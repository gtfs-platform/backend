plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    implementation(platform(libs.spring.boot.bom))

    implementation(project(":service"))
    implementation(project(":common"))

    implementation(libs.spring.boot.web)
    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spock.spring)
}
