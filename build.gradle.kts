plugins {
    base
}

// A module's packages are its own: Java's module system, which NeoForge loads libraries through on Minecraft 1.21.1,
// refuses two modules that hold the same one. And an application reaches a -common module only through the module that
// wires it, so none passes one on.
val verifyModules = tasks.register("verifyModules") {
    description = "Fails when two modules hold the same package, or a module passes a -common module on."
    group = "verification"

    val sources = subprojects.associate { it.path to it.fileTree("src/main/java") { include("**/*.java") } }
    inputs.files(sources.values).withPathSensitivity(PathSensitivity.RELATIVE)
    val passedOn = provider {
        subprojects.flatMap { module ->
            module.configurations.findByName("api")?.dependencies.orEmpty()
                .filter { it.name.endsWith("-common") }
                .map { "${module.path} passes ${it.name} on" }
        }
    }
    inputs.property("passedOn", passedOn)

    doLast {
        val shared = sources
            .flatMap { (module, files) ->
                val packages = mutableSetOf<String>()
                files.visit { if (!isDirectory) packages.add(relativePath.parent!!.pathString.replace('/', '.')) }
                packages.map { it to module }
            }
            .groupBy({ it.first }, { it.second })
            .filterValues { it.size > 1 }
            .map { (name, modules) -> "$name is in ${modules.sorted().joinToString(" and ")}" }

        val wrong = shared + passedOn.get()
        if (wrong.isNotEmpty()) throw GradleException(wrong.sorted().joinToString("\n"))
    }
}

tasks.named("check") {
    dependsOn(verifyModules)
}
