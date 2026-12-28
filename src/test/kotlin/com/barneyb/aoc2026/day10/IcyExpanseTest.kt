package com.barneyb.aoc2026.day10

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals

class IcyExpanseTest {

    private val solver = IcyExpanse()

    @Test
    fun parse() {
        val regions = solver.parse("""
                #########
                #@..#@..#
                ##S####S#
                #########
                
                #####
                #@..#
                #...#
                ###S#
                #####
            """.trimIndent().reader().buffered())
        assertEquals(2, regions.size)
        regions[0].let { r ->
            assertEquals("##########...#...###.####.##########",
                         r.grid)
            assertEquals(9, r.width)
            assertEquals(listOf(1 * 9 + 1, 1 * 9 + 5),
                         r.subregions.map { it.robot })
            assertEquals(listOf(2 * 9 + 2, 2 * 9 + 7),
                         r.subregions.map { it.shelter })
        }
        regions[1].let { r ->
            assertEquals("######...##...####.######",
                         r.grid)
            assertEquals(5, r.width)
            assertEquals(listOf(1 * 5 + 1),
                         r.subregions.map { it.robot })
            assertEquals(listOf(3 * 5 + 3),
                         r.subregions.map { it.shelter })
        }
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
