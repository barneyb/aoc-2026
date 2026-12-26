plugins {
    id("java-common-conventions")
    application
}

dependencies {
    implementation(project(":intcode-vm"))
    implementation(project(":lib"))
    implementation("com.github.ajalt.clikt:clikt-core")
    implementation("com.google.code.gson:gson:2.15.0")
    implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable")
    implementation("org.reflections:reflections")
    implementation("org.slf4j:slf4j-jdk14")
}

application {
    mainClass.set("com.barneyb.aoc2026.MainKt")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
