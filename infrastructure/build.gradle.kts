buildscript {
    repositories { mavenCentral() }
    val props = java.util.Properties().apply {
        java.io.FileInputStream(project.rootDir.resolve("gradle.properties")).use { load(it) }
    }
    dependencies {
        classpath("org.testcontainers:testcontainers-postgresql:${props["testcontainersVersion"]}")
        classpath("org.flywaydb:flyway-core:${props["flywayVersion"]}")
        classpath("org.flywaydb:flyway-database-postgresql:${props["flywayVersion"]}")
        classpath("org.postgresql:postgresql:${props["postgresqlVersion"]}")
    }
}

plugins {
    alias(libs.plugins.jooq.codegen)
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":common"))

    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.jooq)
    implementation(libs.caffeine)
    implementation(libs.flyway.core)
    runtimeOnly(libs.flyway.postgresql)
    implementation(libs.postgresql.jdbc)

    jooqGenerator(libs.postgresql.jdbc)

    testImplementation(testFixtures(project(":domain")))
    testImplementation(libs.testcontainers.postgresql)
}

jooq {
    configurations {
        create("main") {
            jooqConfiguration.apply {
                generator.apply {
                    name = "org.jooq.codegen.JavaGenerator"
                    database.apply {
                        name = "org.jooq.meta.postgres.PostgresDatabase"
                        inputSchema = "public"
                        excludes = "flyway_schema_history"
                    }
                    generate.apply {
                        isRecords = true
                        isImmutablePojos = false
                        isFluentSetters = false
                        isPojos = false
                    }
                    target.apply {
                        packageName = "korzeniowski.mateusz.dev.infrastructure.gtfs.jooq"
                        directory = "${layout.buildDirectory.get().asFile}/generated-src/jooq/main"
                    }
                }
            }
        }
    }
}

val codegenConfig: org.jooq.meta.jaxb.Configuration = extensions.getByType<nu.studer.gradle.jooq.JooqExtension>()
    .configurations.getByName("main")
    .jooqConfiguration

var pgContainer: org.testcontainers.postgresql.PostgreSQLContainer? = null

val stopPostgres by tasks.registering {
    notCompatibleWithConfigurationCache("Stops Testcontainers PostgreSQL after generateJooq")
    doLast {
        pgContainer?.stop()
        pgContainer = null
    }
}

tasks.named<nu.studer.gradle.jooq.JooqGenerate>("generateJooq") {
    notCompatibleWithConfigurationCache("Uses Testcontainers at execution time")
    inputs.files(fileTree("src/main/resources/db/migration"))
    finalizedBy(stopPostgres)

    doFirst {
        val container = org.testcontainers.postgresql.PostgreSQLContainer(
            org.testcontainers.utility.DockerImageName.parse("postgres:17-alpine")
        ).also { it.start() }
        pgContainer = container

        org.flywaydb.core.Flyway.configure()
            .dataSource(container.jdbcUrl, container.username, container.password)
            .locations("filesystem:${projectDir}/src/main/resources/db/migration")
            .load()
            .migrate()

        codegenConfig.jdbc = org.jooq.meta.jaxb.Jdbc().apply {
            driver = "org.postgresql.Driver"
            url = container.jdbcUrl
            user = container.username
            password = container.password
        }
    }
}
