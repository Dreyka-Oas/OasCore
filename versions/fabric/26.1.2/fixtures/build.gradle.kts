plugins {
    java
}

repositories {
    maven("https://maven.fabricmc.net/") { name = "Fabric" }
    mavenCentral()
}

val javaRelease = (project.property("java_version") as String).toInt()

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaRelease))
        vendor.set(JvmVendorSpec.AZUL)
    }
    sourceCompatibility = JavaVersion.toVersion(javaRelease)
    targetCompatibility = JavaVersion.toVersion(javaRelease)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaRelease)
}

val api = sourceSets.create("api")
val consumer = sourceSets.create("consumer") {
    compileClasspath += api.output
}

dependencies {
    "consumerCompileOnly"("net.fabricmc:fabric-loader:0.19.5")
    "consumerCompileOnly"("net.fabricmc:sponge-mixin:0.17.4+mixin.0.8.7")
    "consumerCompileOnly"("org.slf4j:slf4j-api:2.0.17")
}

fun apiJar(taskName: String, apiVersion: String) = tasks.register<Jar>(taskName) {
    archiveBaseName.set("oascore-fixture-api")
    archiveVersion.set(apiVersion)
    from(api.output.classesDirs)
    from("src/api/template") {
        expand("version" to apiVersion)
    }
}

val javaAboveFloor = javaRelease + 1

fun consumerJar(taskName: String, fixture: String) = tasks.register<Jar>(taskName) {
    inputs.property("javaAboveFloor", javaAboveFloor)
    archiveBaseName.set("oascore-fixture-$fixture")
    archiveVersion.set("1.0.0")
    from(consumer.output.classesDirs) {
        include("oas/dreyka/oascore/fixture/$fixture/**")
    }
    from("src/consumer/mods/$fixture") {
        expand("javaAboveFloor" to javaAboveFloor)
    }
}

val oascoreJar = rootProject.tasks.named<Jar>("jar")

val oascoreJar101 = tasks.register<Jar>("oascoreJar101") {
    archiveBaseName.set("oascore")
    archiveVersion.set("1.0.1")
    destinationDirectory.set(layout.buildDirectory.dir("nested"))
    manifest {
        from(oascoreJar.map { zipTree(it.archiveFile).matching { include("META-INF/MANIFEST.MF") }.singleFile })
    }
    from(oascoreJar.map { zipTree(it.archiveFile) }) {
        exclude("fabric.mod.json")
    }
    from(rootProject.file("src/main/resources/fabric.mod.json")) {
        expand("version" to "1.0.1")
    }
}

fun nestingJar(taskName: String, fixture: String, oascore: TaskProvider<Jar>) = consumerJar(taskName, fixture).also { jar ->
    jar.configure {
        into("META-INF/jars") {
            from(oascore)
        }
        filesMatching("fabric.mod.json") {
            expand("oascoreJar" to oascore.get().archiveFileName.get())
        }
    }
}

val fixtureJars = listOf(
    apiJar("apiJar100", "1.0.0"),
    apiJar("apiJar200", "2.0.0"),
    consumerJar("consumerAJar", "a"),
    consumerJar("consumerBJar", "b"),
    consumerJar("consumerJavaJar", "javaneed"),
    nestingJar("consumerNestedJar", "nested", oascoreJar),
    nestingJar("consumerNewerJar", "newer", oascoreJar101),
)

tasks.assemble {
    dependsOn(fixtureJars)
}
