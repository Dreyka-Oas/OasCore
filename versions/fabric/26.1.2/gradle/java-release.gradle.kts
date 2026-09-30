val javaRelease = (property("java_version") as String).toInt()
val javaExtension = the<JavaPluginExtension>()
val releaseLauncher = the<JavaToolchainService>().launcherFor(javaExtension.toolchain)

javaExtension.toolchain {
    languageVersion.set(JavaLanguageVersion.of(javaRelease))
    vendor.set(JvmVendorSpec.AZUL)
}
javaExtension.sourceCompatibility = JavaVersion.toVersion(javaRelease)
javaExtension.targetCompatibility = JavaVersion.toVersion(javaRelease)

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaRelease)
}

tasks.withType<JavaExec>().configureEach {
    javaLauncher.set(releaseLauncher)
}

tasks.withType<Test>().configureEach {
    javaLauncher.set(releaseLauncher)
    systemProperty("oascore.javaRelease", javaRelease)
}
