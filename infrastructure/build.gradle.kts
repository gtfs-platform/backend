plugins {
    alias(libs.plugins.jooq.codegen)
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":common"))

    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.jooq)
    implementation(libs.flyway.core)
    runtimeOnly(libs.flyway.postgresql)
    implementation(libs.postgresql.jdbc)

    jooqGenerator(libs.postgresql.jdbc)

    testImplementation(testFixtures(project(":domain")))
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

tasks.named<nu.studer.gradle.jooq.JooqGenerate>("generateJooq") {
    notCompatibleWithConfigurationCache("Uses Testcontainers at execution time")

    inputs.files(fileTree("src/main/resources/db/migration"))

    doFirst {
        val container =
            org.testcontainers.postgresql.PostgreSQLContainer(
                org.testcontainers.utility.DockerImageName.parse("postgres:17-alpine")
            ).apply {
                start()
            }
        extra["codegenContainer"] = container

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

    doLast {
        (extra.properties["codegenContainer"] as org.testcontainers.postgresql.PostgreSQLContainer).stop()
    }
}
