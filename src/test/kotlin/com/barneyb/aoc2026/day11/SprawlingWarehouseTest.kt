package com.barneyb.aoc2026.day11

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import kotlin.test.Test

class SprawlingWarehouseTest {

    private val solver = SprawlingWarehouse()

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
