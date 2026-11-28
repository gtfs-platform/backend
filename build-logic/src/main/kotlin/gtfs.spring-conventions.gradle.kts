plugins {
    id("gtfs.java-conventions")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val springBom = dependencies.platform(libs.findLibrary("spring-boot-bom").get())
val lombok = libs.findLibrary("lombok").get()

dependencies {
    implementation(springBom)
    annotationProcessor(springBom)
    testImplementation(springBom)

    compileOnly(lombok)
    annotationProcessor(lombok)
}

pluginManager.withPlugin("java-test-fixtures") {
    dependencies.add("testFixturesImplementation", springBom)
}
