plugins {
    kotlin("jvm")
    application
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
