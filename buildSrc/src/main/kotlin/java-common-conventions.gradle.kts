plugins {
    kotlin("jvm")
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

    testImplementation(platform(project(":platform-test")))
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}
