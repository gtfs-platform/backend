plugins {
    alias(libs.plugins.jooq.codegen)
}

val dbUrl = property("codegen.db.url") as String
val dbUser = property("codegen.db.user") as String
val dbPassword = property("codegen.db.password") as String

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
                jdbc.apply {
                    driver = "org.postgresql.Driver"
                    url = dbUrl
                    user = dbUser
                    password = dbPassword
                }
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

tasks.named<nu.studer.gradle.jooq.JooqGenerate>("generateJooq") {
    inputs.files(fileTree("src/main/resources/db/migration"))
}
