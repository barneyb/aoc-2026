package com.barneyb.aoc2026.day06

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.TestFactory

class ObscuredAirfieldTest {
    private val solver = ObscuredAirfield()

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
