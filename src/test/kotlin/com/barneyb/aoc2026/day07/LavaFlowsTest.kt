package com.barneyb.aoc2026.day07

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.day07.LavaFlows.At
import com.barneyb.aoc2026.day07.LavaFlows.Between
import com.barneyb.aoc2026.day07.LavaFlows.From
import com.barneyb.aoc2026.day07.LavaFlows.Pt
import org.junit.jupiter.api.TestFactory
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

    private fun parse(input: String, augment: Boolean = true) = solver.parse(input.reader().buffered(), augment)

    @Test
    fun parse() {
        assertEquals(model,
                     parse(input, false))
    }

    @Test
    fun solveA() {
        assertEquals(Pt(10185, 13797),
                     solver.solve(model, "SHOVEL"))
    }

    @Test
    fun betweenTwoOverlappingPairs() {
        // If MID is between A and B, as well as between A and C, then B and C
        // are necessarily at the same location (both MID+(MID-A)). That
        // means D can be equivalently computed from B (instead of C).
        val model = parse("""
            B is at 5,5
            MID is between A and B
            MID is between A and C
            D is +1,+1 from C
        """.trimIndent())
        assertEquals(Pt(6, 6),
                     solver.solve(model, "D"))
    }

    @Test
    fun betweenSameAsAnother() {
        // if ONE is between A and B, and TWO is also between A and B, ONE and
        // TWO are necessarily at the same location.
        val model = parse("""
            ONE is between A and B
            TWO is between A and B
            ONE is at 5,5
        """.trimIndent())
        assertEquals(Pt(5, 5),
                     solver.solve(model, "TWO"))
    }

    @Test
    fun betweenSameAsAnother_reverse() {
        val model = parse("""
            FBTJSJ is between SWKTWT and FR
            FBTJSJ is between SWKTWT and RS
            RS is at 5,5
        """.trimIndent())
        model.forEach { k, v -> println("$k : $v") }
        assertEquals(Pt(5, 5),
                     solver.solve(model, "FR"))
    }

    @Test
    fun diamond() {
        // If ONE is between A and B, and AP and BP are "from" A and B
        // respectively, and TWO is between AP and BP, then TWO can be computed
        // from ONE via the average of the deltas.
        val model = parse("""
            ONE is between A and B
            AP is +1,-1 from A
            BP is -3,+3 from B
            TWO is between AP and BP
            ONE is at 5,7
        """.trimIndent())
        assertEquals(Pt(4, 8),
                     solver.solve(model, "TWO"))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
