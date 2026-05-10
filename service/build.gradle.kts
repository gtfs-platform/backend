dependencies {
    implementation(project(":domain"))
    implementation(project(":infrastructure"))
    implementation(project(":external-service"))
    implementation(project(":common"))

    testImplementation(testFixtures(project(":domain")))
    testImplementation(testFixtures(project(":infrastructure")))
}
