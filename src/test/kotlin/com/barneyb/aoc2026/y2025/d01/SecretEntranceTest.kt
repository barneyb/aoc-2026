package com.barneyb.aoc2026.y2025.d01

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.assertEquals

class SecretEntranceTest {

    private val solver = SecretEntrance()

    @ParameterizedTest
    @CsvSource("'50', 1",
               "'1000', 10",
               "'-1050', 11",
               "'-1051', 11",
               "'-50', 1",
               "'75', 1",
               "'-75', 1",
               "'50,1', 1",
               "'50,1,-1', 2",
               "'50,1,-1,100', 3",
               "'50,1,-1,100,-100', 4")
    fun solveB(spins: String, clicks: Int) {
        assertEquals(clicks,
                     solver.solveB(spins.split(",").map { it.toInt() }))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
