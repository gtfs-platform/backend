plugins {
    alias(libs.plugins.protobuf)
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":common"))

    implementation(libs.spring.boot.web)
    implementation(libs.protobuf.java)

    annotationProcessor(libs.spring.boot.configuration.processor)
}
