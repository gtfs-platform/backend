import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.jooq.codegen) apply false
}

allprojects {
    group = "korzeniowski.mateusz.dev"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

val spockCore = libs.spock.core
val junitLauncher = libs.junit.platform.launcher
val springBom = libs.spring.boot.bom
val lombok = libs.lombok

val springModules = setOf("app", "service", "infrastructure", "external-service")

subprojects {

    apply(plugin = "java-library")
    apply(plugin = "groovy")
    apply(plugin = "jacoco")
    apply(plugin = "java-test-fixtures")

    tasks.named("check") {
        dependsOn(tasks.withType<Test>())
    }

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    dependencies {
        add("testImplementation", spockCore)
        add("testFixturesImplementation", spockCore)
        add("testRuntimeOnly", junitLauncher)
    }

    tasks.withType<JavaCompile> {
        options.compilerArgs.add("--enable-preview")
    }

    tasks.withType<JavaExec> {
        jvmArgs("--enable-preview")
    }

    tasks.withType<Test> {
        jvmArgs("--enable-preview")
        useJUnitPlatform()

        testLogging {
            events("passed", "failed", "skipped")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showCauses = true
            showExceptions = true
            showStackTraces = false
        }
    }
}

configure(subprojects.filter { it.name in springModules }) {
    dependencies {
        add("implementation", platform(springBom))
        add("annotationProcessor", platform(springBom))
        add("testImplementation", platform(springBom))
        add("compileOnly", lombok)
        add("annotationProcessor", lombok)
    }
}
