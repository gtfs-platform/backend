import nu.studer.gradle.jooq.JooqGenerate
import org.jooq.meta.jaxb.Jdbc

plugins {
    id("gtfs.java-conventions")
    id("nu.studer.jooq")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val migrations = layout.projectDirectory.dir("src/main/resources/db/migration")
val codegenDatabase = gradle.sharedServices.registerIfAbsent("codegenDatabase", CodegenDatabase::class) {}

dependencies {
    jooqGenerator(libs.findLibrary("postgresql-jdbc").get())
}

jooq {
    version = libs.findVersion("jooq").get().requiredVersion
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
                }
            }
        }
    }
}

tasks.named<JooqGenerate>("generateJooq") {
    notCompatibleWithConfigurationCache("Points the jOOQ JDBC connection at a Testcontainers database at execution time")
    usesService(codegenDatabase)
    inputs.dir(migrations).withPathSensitivity(PathSensitivity.RELATIVE)
    allInputsDeclared = true

    val jooqConfiguration = jooq.configurations.getByName("main").jooqConfiguration
    doFirst {
        val database = codegenDatabase.get().migrated(migrations.asFile)
        jooqConfiguration.jdbc = Jdbc()
            .withDriver("org.postgresql.Driver")
            .withUrl(database.jdbcUrl)
            .withUser(database.username)
            .withPassword(database.password)
    }
}
