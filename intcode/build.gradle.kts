plugins {
    kotlin("jvm")
    application
    id("com.gradleup.shadow") version "9.6.1"
}

group = "com.barneyb.aoc-2026"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // The kotlin compiler uses annotations from a newer version than it bundles
    compileOnly("org.jetbrains:annotations")

    implementation(platform(project(":platform")))
    implementation(project(":intcode-vm"))
    implementation(project(":lib"))
    implementation("com.github.ajalt.clikt:clikt-core")

    testImplementation(platform(project(":platform-test")))
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("com.barneyb.aoc2026.intcode.IntcodeKt")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
}

tasks.register("standalone") {
    dependsOn("shadowJar")
    doLast {
        val jarFile = tasks.shadowJar.get().archiveFile.get().asFile
        val outFile = layout.buildDirectory.file("bin/${project.name}").get().asFile
        outFile.parentFile.mkdirs()

        val stub = "#!/bin/sh\nexec java -jar \"\$0\" \"\$@\"\nexit 0\n"
        outFile.writeBytes(stub.toByteArray() + jarFile.readBytes())
        outFile.setExecutable(true)
    }
}
