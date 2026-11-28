plugins {
    id("gtfs.jooq-codegen")
}

dependencies {
    api(libs.jooq)
}

jooq {
    configurations {
        named("main") {
            jooqConfiguration.generator.target.packageName = "korzeniowski.mateusz.dev.gtfsdb.jooq"
        }
    }
}
