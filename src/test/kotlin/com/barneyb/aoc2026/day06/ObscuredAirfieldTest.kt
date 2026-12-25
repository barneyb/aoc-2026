package com.barneyb.aoc2026.day06

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.UndiGraph
import com.barneyb.aoc2026.day06.ObscuredAirfield.Pt
import org.junit.jupiter.api.TestFactory
import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertEquals

class ObscuredAirfieldTest {
    private val solver = ObscuredAirfield()

    private val INPUT = """7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
"""

    private val MODEL = UndiGraph<Int, Int>().apply {
        addEdge(7, 8, 1)
        addEdge(6, 9, 1)
        addEdge(6, 8, 1)
        addEdge(1, 4, 1)
        addEdge(1, 6, 1)
        addEdge(5, 7, 1)
        addEdge(5, 6, 1)
        addEdge(5, 2, 1)
        addEdge(9, 2, 1)
        addEdge(9, 4, 1)
        addEdge(3, 1, 1)
        addEdge(8, 3, 1)
    }

    @Test
    fun parse() {
        assertEquals(MODEL,
                     solver.parse(INPUT.reader().buffered()))
    }

    @Test
    fun solveA() {
        assertEquals(6,
                     solver.solveA(MODEL))
    }

    @Test
    fun solveB() {
        assertEquals(Pt(12, 22),
                     solver.solveB(
                         MODEL,
                         Pt(11, 20),
                         Pt(10, 22),
                         Pt(12, 20),
                         7
                     ))
    }

    @Ignore("requires extra data")
    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
