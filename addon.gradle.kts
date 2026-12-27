// Project-specific Gradle customizations belong here.

tasks.withType<Test>().configureEach {
    useJUnit()
}

// Behavioral game tests (the giraffe) live in their own source set, so they never ship in the mod's jar.
val sourceSets = the<SourceSetContainer>()
val gameTest = sourceSets.create("gametest") {
    compileClasspath += sourceSets["main"].output + sourceSets["main"].compileClasspath
    runtimeClasspath += output + compileClasspath
}
// Jabel and the rest of the main compile's javac plugins.
configurations[gameTest.annotationProcessorConfigurationName].extendsFrom(configurations["annotationProcessor"])

tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("runServer")) {
        // -PgameTests[=pattern] runs Behavioral's game tests headless in a fresh flat world, with the giraffe on, and
        // exits with their result. -PgameTestPort=N when another mod's game tests hold the default port.
        val gameTests = providers.gradleProperty("gameTests").orNull
        val gameTestDir = layout.projectDirectory.dir("run/gametest").asFile
        val gameTestPort = providers.gradleProperty("gameTestPort").getOrElse("25569")
        if (gameTests != null) {
            systemProperty("behavioral.gametest", gameTests.ifEmpty { "all" })
            dependsOn(gameTest.classesTaskName)
            classpath(gameTest.output)
        }
        doFirst("prepareGameTestServer") {
            if (gameTests != null) {
                gameTestDir.mkdirs()
                java.io.File(gameTestDir, "world").deleteRecursively()
                java.io.File(gameTestDir, "eula.txt").writeText("eula=true\n")
                java.io.File(gameTestDir, "server.properties").writeText(
                    listOf(
                        "online-mode=false",
                        "server-ip=127.0.0.1",
                        "server-port=$gameTestPort",
                        "level-type=FLAT",
                        "generate-structures=false",
                    ).joinToString("\n", postfix = "\n")
                )
                val config = java.io.File(gameTestDir, "config")
                config.mkdirs()
                java.io.File(config, "adventuraarcanacore.cfg").writeText("mobs {\n    B:giraffe=true\n}\n")
                workingDir = gameTestDir
            }
        }
    }
}

