package com.barneyb.aoc2026.day02

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.assertEquals

class FulminatingFarmlandTest {

    private val solver = FulminatingFarmland()

    @ParameterizedTest
    @CsvSource(
        "obbvb, 16",
        "roygbv, 11",
        "vbgyor, 30",
        "vvvvvv, 35")
    fun solveA(prog: String, len: Long) {
        assertEquals(len,
                     solver.solveA(solver.parse(prog)))
    }

    @ParameterizedTest
    @CsvSource(
        "rybryb, 32",
        "vrvbvg, 33",
        "groovyyoyo, 55",
        "roygbvroygbvroygbv, 103")
    fun solveB(prog: String, len: Long) {
        assertEquals(len,
                     solver.solveB(solver.parse(prog)))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
