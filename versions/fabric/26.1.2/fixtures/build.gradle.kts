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

val fixtureJars = listOf(
    apiJar("apiJar100", "1.0.0"),
    apiJar("apiJar200", "2.0.0"),
    consumerJar("consumerAJar", "a"),
    consumerJar("consumerBJar", "b"),
    consumerJar("consumerJavaJar", "javaneed"),
)

tasks.assemble {
    dependsOn(fixtureJars)
}
