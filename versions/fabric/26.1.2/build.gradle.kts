plugins {
    id("net.fabricmc.fabric-loom") version "1.18.2"
    `maven-publish`
}

version = project.property("mod_version") as String
group = project.property("maven_group") as String

base {
    archivesName.set(project.property("archives_base_name") as String)
}

repositories {
    mavenCentral()
    maven("https://maven.terraformersmc.com/releases/") { name = "TerraformersMC" }
}

dependencies {
    minecraft("com.mojang:minecraft:${project.property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${project.property("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${project.property("fabric_version")}")
    compileOnly("com.terraformersmc:modmenu:${project.property("modmenu_version")}") {
        isTransitive = false
    }
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

apply(from = "gradle/java-release.gradle.kts")

java {
    withSourcesJar()
}

val modVersion = project.version

tasks.processResources {
    inputs.property("version", modVersion)
    filesMatching("fabric.mod.json") {
        expand("version" to modVersion)
    }
}

tasks.test {
    useJUnitPlatform()
    testLogging.events("failed")
}

val headlessWayland = providers.gradleProperty("headlessWayland")

loom {
    mods {
        register("oascore") {
            sourceSet(sourceSets.main.get())
        }
    }
    runs {
        named("client") {
            runDirectory.set(layout.projectDirectory.dir("run"))
            jvmArguments.addAll("-Xms1G", "-Xmx3G")
        }
        named("server") {
            runDirectory.set(layout.projectDirectory.dir("run/server"))
            jvmArguments.addAll("-Xms1G", "-Xmx2G")
        }
        configureEach {
            if (headlessWayland.isPresent) {
                environmentVars.put("WAYLAND_DISPLAY", headlessWayland.get())
            }
        }
    }
}

val bootScenario = providers.gradleProperty("oascoreBootScenario")
val scenarioFixtures = mapOf(
    "absent" to listOf("consumerAJar"),
    "too-old" to listOf("apiJar100", "consumerBJar"),
    "two-minimums" to listOf("apiJar100", "consumerAJar", "consumerBJar"),
    "java" to listOf("consumerJavaJar"),
    "all-good" to listOf("apiJar200", "consumerAJar", "consumerBJar"),
    "nested" to listOf("consumerNestedJar"),
    "nested-two" to listOf("consumerNestedJar", "consumerNewerJar"),
)

if (bootScenario.isPresent) {
    evaluationDependsOn(":fixtures")
    val scenario = bootScenario.get()
    val jarNames = scenarioFixtures[scenario] ?: error("oascoreBootScenario $scenario, expected one of ${scenarioFixtures.keys}")
    val jarTasks = jarNames.map { project(":fixtures").tasks.named<Jar>(it) }
    val addMods = jarTasks.joinToString(File.pathSeparator) { it.get().archiveFile.get().asFile.absolutePath }
    loom.runs.matching { it.name == "client" || it.name == "server" }.configureEach { jvmArguments.add("-Dfabric.addMods=$addMods") }
    tasks.matching { it.name == "runClient" || it.name == "runServer" }.configureEach { dependsOn(jarTasks) }
    if (scenario == "absent") {
        configurations.named("runtimeClasspath") { exclude(group = "net.fabricmc.fabric-api") }
        loom.enableTransitiveAccessWideners.set(false)
    }
    if (scenario.startsWith("nested")) {
        val main = sourceSets.main.get()
        val withoutTopLevelOasCore = sourceSets.create("withoutTopLevelOasCore") {
            runtimeClasspath = main.runtimeClasspath.minus(main.output)
        }
        loom.runs.matching { it.name == "client" || it.name == "server" }.configureEach { source(withoutTopLevelOasCore) }
    }
}

val loaderOverrides = file("run/config/fabric_loader_dependencies.json")
tasks.matching { it.name == "runClient" }.configureEach {
    doFirst {
        if (bootScenario.orNull == "absent") {
            loaderOverrides.parentFile.mkdirs()
            loaderOverrides.writeText("{\"version\": 1, \"overrides\": {\"waygl\": {\"-depends\": {\"fabric-api\": \"*\"}}}}\n")
        } else {
            loaderOverrides.delete()
        }
    }
}

val extraMods = providers.gradleProperty("oascoreExtraMods")
loom.runs.matching { it.name == "clientGameTest" }.configureEach {
    vmArgs("-Xms1G", "-Xmx3G")
    val runMods = fileTree("run/mods") { include("*.jar") }.files.map { it.absolutePath }
    vmArg("-Dfabric.addMods=" + (runMods + listOfNotNull(extraMods.orNull)).joinToString(File.pathSeparator))
}

fabricApi {
    configureTests {
        createSourceSet = true
        modId = "oascore-gametest"
        enableGameTests = true
        enableClientGameTests = true
        eula = true
    }
}

tasks.register<Jar>("demoJar") {
    archiveBaseName.set("oascore-demo")
    archiveVersion.set(project.property("mod_version") as String)
    destinationDirectory.set(layout.buildDirectory.dir("demo"))
    from(sourceSets.named("gametest").map { it.output })
}

dependencies {
    "gametestCompileOnly"("com.terraformersmc:modmenu:${project.property("modmenu_version")}") {
        isTransitive = false
    }
}

tasks.check {
    dependsOn(tasks.named("compileGametestJava"))
}

tasks.jar {
    from("../../../LICENSE")
}

publishing {
    publications {
        create<MavenPublication>("mod") {
            artifactId = project.property("archives_base_name") as String
            from(components["java"])
        }
    }
}
