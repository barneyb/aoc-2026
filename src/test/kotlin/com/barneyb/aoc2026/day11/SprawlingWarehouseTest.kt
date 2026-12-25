package com.barneyb.aoc2026.day11

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test

class SprawlingWarehouseTest {

    private val solver = SprawlingWarehouse()

    @Test
    fun locIdOfItemId_forward() {
        assertEquals(3545,
                     solver.locIdOfItemId(
                         solver.parse(Examples.of(solver)
                                          .first()
                                          .reader),
                         2026))
    }

    @Test
    fun locIdOfItemId_backward() {
        assertEquals(2026,
                     solver.locIdOfItemId(
                         solver.parse(Examples.of(solver)
                                          .first()
                                          .reader),
                         412))
    }

    @Test
    fun solveB_ids() {
        assertEquals(40,
                     solver.solveB_ids(
                         solver.parse(Examples.of(solver)
                                          .first()
                                          .reader)))
    }

    @Test
    fun solveB_ranges() {
        assertEquals(40,
                     solver.solveB_ranges(
                         solver.parse(Examples.of(solver)
                                          .first()
                                          .reader)))
    }

    @Test
    fun solveExampleBWithScan() {
        assertEquals(40,
                     solver.solveExampleBWithScan(
                         solver.parse(Examples.of(solver)
                                          .first()
                                          .reader)))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
