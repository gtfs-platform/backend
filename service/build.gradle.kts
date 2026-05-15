dependencies {
    implementation(project(":domain"))
    implementation(project(":infrastructure"))
    implementation(project(":external-service"))
    implementation(project(":common"))

    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.jooq)
    implementation(libs.commons.csv)
    implementation(libs.spring.tx)
    implementation(libs.postgresql.jdbc)

    testImplementation(testFixtures(project(":domain")))
    testImplementation(testFixtures(project(":infrastructure")))
}
