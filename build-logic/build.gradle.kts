plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(plugin(libs.plugins.jooq.codegen))

    // Used by the jOOQ codegen convention to migrate a throwaway database before generating sources
    implementation(libs.testcontainers.postgresql)
    implementation(libs.flyway.core)
    implementation(libs.flyway.postgresql)
    implementation(libs.postgresql.jdbc)
}

fun plugin(plugin: Provider<PluginDependency>): Provider<String> =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }
