dependencies {
    implementation(project(":domain"))
    implementation(project(":common"))

    testImplementation(testFixtures(project(":domain")))
}
