package com.barneyb.aoc2026.day09

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test

class PeacefulParlorTest {

    private val solver = PeacefulParlor()

    @Test
    fun noLoop() {
        val map = """
            ####F...
            F--..##.
            .##..-.J
            L.-J####
            
        """.trimIndent()
        val mainboard = solver.parse(map.reader().buffered())
        solver.solveIt(mainboard, true)
        assertEquals(0, mainboard.damagedTraces().count())
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
