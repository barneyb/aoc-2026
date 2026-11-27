plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "aoc-2026"

include("intcode")
include("intcode-vm")
include("lib")
include("platform")
include("platform-test")
