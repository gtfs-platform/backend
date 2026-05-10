plugins {
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
    alias(libs.plugins.jooq.codegen) apply false
}

allprojects {
    group = "korzeniowski.mateusz.dev"
    version = "0.0.1-SNAPSHOT"
}

val spockCore = libs.spock.core
val junitLauncher = libs.junit.platform.launcher

subprojects {
    apply(plugin = "groovy")
    apply(plugin = "jacoco")
    apply(plugin = "java-test-fixtures")

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    repositories {
        mavenCentral()
    }

    dependencies {
        "testImplementation"(spockCore)
        "testRuntimeOnly"(junitLauncher)
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
