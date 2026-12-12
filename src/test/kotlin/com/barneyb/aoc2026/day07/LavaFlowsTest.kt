package com.barneyb.aoc2026.day07

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.day07.LavaFlows.At
import com.barneyb.aoc2026.day07.LavaFlows.Between
import com.barneyb.aoc2026.day07.LavaFlows.From
import com.barneyb.aoc2026.day07.LavaFlows.Pt
import kotlin.test.Test
import kotlin.test.assertEquals

class LavaFlowsTest {

    private val solver = LavaFlows()

    private val input = """A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B
"""

    private val model = mapOf(
        "A" to listOf(At(Pt(10606, 13707))),
        "B" to listOf(From(Pt(+17, -161), "A")),
        "C" to listOf(From(Pt(-91, +60), "D")),
        "E" to listOf(At(Pt(10379, 13888))),
        "G" to listOf(From(Pt(+0, -0), "H")),
        "SHOVEL" to listOf(Between("F", "C")),
        "F" to listOf(At(Pt(9960, 13817))),
        "D" to listOf(Between("E", "B")),
    )

    @Test
    fun parse() {
        assertEquals(model,
                     solver.parse(input.reader().buffered()))
    }

    @Test
    fun solveA() {
        assertEquals(Pt(10185, 13797),
                     solver.solveA(model))
    }

//    fun solveB() {
//        assertEquals(4,
//                     solver.solveB("goat"))
//    }

    @Test
    @AocdConfigured
    fun examples() {
        Examples.of(solver).asTest()
    }
}
