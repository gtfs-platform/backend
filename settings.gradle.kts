rootProject.name = "mpk-lodz-api"

include(
    "app",
    "common",
    "domain",
    "external-service",
    "infrastructure",
    "service",
)

val flywayVersion: String = providers.gradleProperty("flywayVersion").get()
val testcontainersVersion: String = providers.gradleProperty("testcontainersVersion").get()
val postgresqlVersion: String = providers.gradleProperty("postgresqlVersion").get()

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            version("spring-boot", "4.0.6")
            version("lombok", "1.18.36")
            version("jooq", "3.21.1")
            version("jooq-plugin", "10.1")
            version("flyway", flywayVersion)
            version("caffeine", "3.1.8")
            version("commons-csv", "1.11.0")
            version("spock", "2.4-groovy-5.0")
            version("testcontainers", testcontainersVersion)
            version("postgresql", postgresqlVersion)

            plugin("spring-boot", "org.springframework.boot").versionRef("spring-boot")
            plugin("jooq-codegen", "nu.studer.jooq").versionRef("jooq-plugin")
            plugin("flyway", "org.flywaydb.flyway").versionRef("flyway")

            // Spring Boot starters — version managed by BOM
            library("spring-boot-starter", "org.springframework.boot", "spring-boot-starter").withoutVersion()
            library("spring-boot-web", "org.springframework.boot", "spring-boot-starter-web").withoutVersion()
            library("spring-boot-configuration-processor", "org.springframework.boot", "spring-boot-configuration-processor").withoutVersion()
            library("spring-boot-jooq", "org.springframework.boot", "spring-boot-starter-jooq").withoutVersion()
            library("spring-boot-cache", "org.springframework.boot", "spring-boot-starter-cache").withoutVersion()
            library("spring-boot-test", "org.springframework.boot", "spring-boot-starter-test").withoutVersion()
            library("spring-boot-test-mvc", "org.springframework.boot", "spring-boot-webmvc-test").withoutVersion()

            // Database
            library("jooq-codegen", "org.jooq", "jooq-codegen").versionRef("jooq")
            library("flyway-core", "org.flywaydb", "flyway-core").versionRef("flyway")
            library("flyway-postgresql", "org.flywaydb", "flyway-database-postgresql").versionRef("flyway")
            library("postgresql-jdbc", "org.postgresql", "postgresql").versionRef("postgresql")

            // Lombok
            library("lombok", "org.projectlombok", "lombok").versionRef("lombok")

            // Cache
            library("caffeine", "com.github.ben-manes.caffeine", "caffeine").versionRef("caffeine")

            // CSV parsing
            library("commons-csv", "org.apache.commons", "commons-csv").versionRef("commons-csv")

            // Transactions — version managed by BOM
            library("spring-tx", "org.springframework", "spring-tx").withoutVersion()

            // Testing
            library("spock-core", "org.spockframework", "spock-core").versionRef("spock")
            library("spock-spring", "org.spockframework", "spock-spring").versionRef("spock")
            library("testcontainers-core", "org.testcontainers", "testcontainers").versionRef("testcontainers")
            library("testcontainers-postgresql", "org.testcontainers", "testcontainers-postgresql").versionRef("testcontainers")
            library("junit-platform-launcher", "org.junit.platform", "junit-platform-launcher").withoutVersion()

            // BOM
            library("spring-boot-bom", "org.springframework.boot", "spring-boot-dependencies").versionRef("spring-boot")
        }
    }
}

gradle.beforeProject {
    buildscript.repositories.mavenCentral()
    if (name == "infrastructure") {
        buildscript.dependencies.add("classpath", "org.testcontainers:testcontainers-postgresql:$testcontainersVersion")
        buildscript.dependencies.add("classpath", "org.flywaydb:flyway-core:$flywayVersion")
        buildscript.dependencies.add("classpath", "org.flywaydb:flyway-database-postgresql:$flywayVersion")
        buildscript.dependencies.add("classpath", "org.postgresql:postgresql:$postgresqlVersion")
    }
}
