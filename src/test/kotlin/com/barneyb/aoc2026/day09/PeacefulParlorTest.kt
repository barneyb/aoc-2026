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
        val board = solver.parse(map.reader().buffered())
        solver.solveIt(board, true)
        assertEquals(0, board.damaged)
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
