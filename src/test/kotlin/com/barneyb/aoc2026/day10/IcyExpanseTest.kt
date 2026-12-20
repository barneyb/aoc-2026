package com.barneyb.aoc2026.day10

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.day10.IcyExpanse.Pt
import com.barneyb.aoc2026.day10.IcyExpanse.Region
import kotlin.test.Test
import kotlin.test.assertEquals

class IcyExpanseTest {

    private val solver = IcyExpanse()

    @Test
    fun parse() {
        assertEquals(listOf(
            Region("""
                       #########
                       #...#...#
                       ##.####.#
                       #########

                   """.trimIndent(),
                   9, 4,
                   setOf(Pt(1, 1),
                         Pt(5, 1)),
                   setOf(Pt(2, 2),
                         Pt(7, 2))
            ), Region("""
                          #####
                          #...#
                          #...#
                          ###.#
                          #####

                      """.trimIndent(),
                      5, 5,
                      setOf(Pt(1, 1)),
                      setOf(Pt(3, 3))
            )),
                     solver.parse("""
                         #########
                         #@..#@..#
                         ##S####S#
                         #########
                         
                         #####
                         #@..#
                         #...#
                         ###S#
                         #####
                     """.trimIndent().reader().buffered()))
    }

    @Test
    @AocdConfigured
    fun examples() {
        Examples.of(solver).asTest()
    }
}
