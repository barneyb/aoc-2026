package com.barneyb.aoc2026.day06

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.day06.ObscuredAirfield.Pt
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

    private val MODEL = mapOf(
        1 to setOf(3, 4, 6),
        2 to setOf(9, 5),
        3 to setOf(8, 1),
        4 to setOf(9, 1),
        5 to setOf(7, 6, 2),
        6 to setOf(5, 1, 9, 8),
        7 to setOf(5, 8),
        8 to setOf(7, 6, 3),
        9 to setOf(6, 2, 4),
    )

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
    fun coords() {
        assertEquals(mapOf(
            2 to Pt(0, 0),
            9 to Pt(1, 0),
            4 to Pt(2, 0),
            5 to Pt(0, 1),
            6 to Pt(1, 1),
            1 to Pt(2, 1),
            7 to Pt(0, 2),
            8 to Pt(1, 2),
            3 to Pt(2, 2),
        ),
                     solver.buildCoordinates(MODEL))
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
    @Test
    @AocdConfigured
    fun examples() {
        Examples.of(solver).asTest()
    }
}
