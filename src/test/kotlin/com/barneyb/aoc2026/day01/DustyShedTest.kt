package com.barneyb.aoc2026.day01

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals

class DustyShedTest {

    val solver = DustyShed()

    private val ids: Ids = listOf(
        "55",
        "45",
        "78",
        "76",
        "43",
        "57",
    )

    @Test
    @AocdConfigured
    fun parse() {
        val reader = Examples.of(solver)
            .first()
            .input
            .reader()
            .buffered()
        assertEquals(ids, solver.parse(reader))
    }

    @Test
    fun solveA() {
        assertEquals(186276,
                     solver.solveA(ids))
    }

    @Test
    fun solveB() {
        assertEquals(193050,
                     solver.solveB(ids))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
