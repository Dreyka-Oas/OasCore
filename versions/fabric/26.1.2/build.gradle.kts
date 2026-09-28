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

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

tasks.test {
    useJUnitPlatform()
    testLogging.events("failed")
}

val headlessWayland = providers.gradleProperty("headlessWayland")

loom {
    runs {
        named("client") {
            runDir("run")
            vmArgs("-Xms1G", "-Xmx3G")
        }
        named("server") {
            runDir("run/server")
            vmArgs("-Xms1G", "-Xmx2G")
        }
        configureEach {
            if (headlessWayland.isPresent) {
                environmentVariable("WAYLAND_DISPLAY", headlessWayland.get())
            }
        }
    }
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
