import org.gradle.kotlin.dsl.named

plugins {
    id("shared-postgres")
    `java-library`
}

val sharedPostgres = SharedPostgresService.register(project)

val integrationTestSourceSet: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.getByName("main").output
    runtimeClasspath += output + compileClasspath
}

configurations[integrationTestSourceSet.implementationConfigurationName]
    .extendsFrom(configurations[sourceSets.getByName("test").implementationConfigurationName])
configurations[integrationTestSourceSet.runtimeOnlyConfigurationName]
    .extendsFrom(configurations[sourceSets.getByName("test").runtimeOnlyConfigurationName])

tasks.register("integrationTest", Test::class.java) {
    val testTask = this
    group = "verification"
    testClassesDirs = integrationTestSourceSet.output.classesDirs
    classpath = integrationTestSourceSet.runtimeClasspath
    useJUnitPlatform()
    shouldRunAfter(tasks.named("test"))
    notCompatibleWithConfigurationCache("Uses shared Testcontainers service")
    usesService(sharedPostgres)
    doFirst {
        val service = sharedPostgres.get()
        testTask.systemProperty("spring.profiles.active", "test")
        testTask.systemProperty("spring.datasource.url", service.jdbcUrl)
        testTask.systemProperty("spring.datasource.username", service.username)
        testTask.systemProperty("spring.datasource.password", service.password)
    }
}
