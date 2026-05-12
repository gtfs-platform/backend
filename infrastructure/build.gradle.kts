dependencies {
    implementation(project(":domain"))
    implementation(project(":common"))

    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.jdbc)
    implementation(libs.flyway.core)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql.jdbc)

    testImplementation(testFixtures(project(":domain")))
}
