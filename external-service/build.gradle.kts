dependencies {
    implementation(project(":domain"))
    implementation(project(":common"))

    implementation(libs.spring.boot.web)

    annotationProcessor(libs.spring.boot.configuration.processor)
}
