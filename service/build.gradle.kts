dependencies {
    implementation(project(":domain"))
    implementation(project(":infrastructure"))
    implementation(project(":external-service"))
    implementation(project(":common"))

    implementation(libs.spring.boot.starter)
    implementation(libs.caffeine)
    implementation(libs.commons.csv)
    implementation(libs.protobuf.java)
    implementation(libs.spring.tx)
    compileOnly(libs.swagger.annotations)

    testFixturesImplementation(testFixtures(project(":domain")))
    testImplementation(testFixtures(project(":domain")))
    testImplementation(testFixtures(project(":infrastructure")))
    testImplementation(testFixtures(project(":external-service")))
}
