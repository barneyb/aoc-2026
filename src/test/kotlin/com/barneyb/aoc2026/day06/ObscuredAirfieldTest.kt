package com.barneyb.aoc2026.day06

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

//    fun solveB() {
//        assertEquals(4,
//                     solver.solveB("goat"))
//    }

//    @Test
//    @AocdConfigured
//    fun examples() {
//        Examples.of(solver).asTest()
//    }

}
