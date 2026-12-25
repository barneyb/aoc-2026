package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals

class UnfathomableWorkshopTest {

    private val solver = UnfathomableWorkshop()

    @Test
    @AocdConfigured
    fun parsing() {
        val schematic = solver.parse(Examples.of(solver)
                                         .first()
                                         .reader)
        assertEquals(setOf('T', 't', '2', '9'),
                     schematic.keys)
        schematic.forEach { t, room ->
            assertEquals(t, room.name, "Room '$t' has name '${room.name}")
            assertEquals(5, room.width, "Room '$t' is the wrong width")
            assertEquals(25, room.recursive.length, "Room '$t' recursive is the wrong size")
            assertEquals(25, room.mundane.length, "Room '$t' mundane is the wrong size")
        }
    }

    @Test
    @AocdConfigured
    fun withoutExpansion() {
        val schematic = solver.parse(Examples.of(solver)
                                         .first()
                                         .reader)
        assertEquals(40,
                     solver.solveA(schematic, 0))
    }

    @Test
    @AocdConfigured
    fun expandOnce() {
        val schematic = solver.parse(Examples.of(solver)
                                         .first()
                                         .reader)
        assertEquals(222,
                     solver.solveA(schematic, 1))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
