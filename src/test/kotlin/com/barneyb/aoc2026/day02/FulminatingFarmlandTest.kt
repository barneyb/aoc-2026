package com.barneyb.aoc2026.day02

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
                     solver.solveA(prog))
    }
}
