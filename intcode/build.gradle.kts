plugins {
    id("java-common-conventions")
    kotlin("jvm")
    application
    id("com.gradleup.shadow") version "9.6.1"
}

dependencies {
    implementation(project(":intcode-vm"))
    implementation(project(":lib"))
    implementation("com.github.ajalt.clikt:clikt-core")
}

application {
    mainClass.set("com.barneyb.aoc2026.intcode.IntcodeKt")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.register("standalone") {
    // todo: figure out how to dedupe this with buildSrc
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
