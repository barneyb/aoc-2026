plugins {
    id("java-platform")
}

dependencies {
    constraints {
        // The kotlin compiler uses annotations from a newer version than it bundles
        api("org.jetbrains:annotations:26.0.2")

        api("com.github.ajalt.clikt:clikt-core:5.2.1")
        api("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.5.2")
        api("org.reflections:reflections:0.10.2")
        api("org.slf4j:slf4j-jdk14:2.0.20")
    }
}
