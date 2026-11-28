import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    id("gtfs.java-conventions")
    groovy
    jacoco
    `java-test-fixtures`
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val spockCore = libs.findLibrary("spock-core").get()

dependencies {
    testImplementation(spockCore)
    testFixturesImplementation(spockCore)
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()

    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = TestExceptionFormat.FULL
        showCauses = true
        showExceptions = true
        showStackTraces = false
    }
}
