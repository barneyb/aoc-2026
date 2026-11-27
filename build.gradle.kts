plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "com.barneyb.aoc-2026"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(platform(project(":platform")))
    // The kotlin compiler uses annotations from a newer version than it bundles
    compileOnly("org.jetbrains:annotations")

    implementation(platform(project(":platform")))
    implementation(project(":intcode-vm"))
    implementation(project(":lib"))
    implementation("com.github.ajalt.clikt:clikt-core")
    implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable")
    implementation("org.reflections:reflections")
    implementation("org.slf4j:slf4j-jdk14")

    testImplementation(platform(project(":platform-test")))
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("com.barneyb.aoc2026.MainKt")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
}
