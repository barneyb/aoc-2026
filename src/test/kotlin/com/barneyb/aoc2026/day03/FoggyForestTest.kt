package com.barneyb.aoc2026.day03

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.day03.FoggyForest.Model
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.assertEquals

class FoggyForestTest {

    private val solver = FoggyForest()

    @ParameterizedTest
    @CsvSource("'#.###\n" +
                       ".##.#\n" +
                       "##.##\n" +
                       ".#.#.\n" +
                       ".##.#', 1",
               "'#...#..\n" +
                       ".......\n" +
                       "..#...#\n" +
                       ".......\n" +
                       "#...#..\n" +
                       ".......\n" +
                       "..#...#', 2",
               "'#.#.#\n" +
                       ".....\n" +
                       "#.#.#\n" +
                       ".....\n" +
                       "#.#.#', 5",
               "'#####\n" +
                       "#####\n" +
                       "#####\n" +
                       "#####\n" +
                       "#####', 30")
    fun solveA(str: String, len: Int) {
        assertEquals(len,
                     solver.solveA(Model.from(str.reader().buffered())))
    }

    @ParameterizedTest
    @CsvSource("'.#...\n" +
                       "....#\n" +
                       ".....\n" +
                       "#....\n" +
                       "...#.\n', 1",
               "'#..#..#\n" +
                       ".......\n" +
                       ".......\n" +
                       "#..#..#\n" +
                       ".......\n" +
                       ".......\n" +
                       "#..#..#\n', 6",
               "'..#....\n" +
                       "....#..\n" +
                       ".#....#\n" +
                       "...#...\n" +
                       "#....#.\n" +
                       "..#....\n" +
                       "....#..\n', 6",
               "'#.###\n" +
                       ".##.#\n" +
                       "##.##\n" +
                       ".#.#.\n" +
                       ".##.#\n', 5",
               "'#######\n" +
                       "#######\n" +
                       "#######\n" +
                       "#######\n" +
                       "#######\n" +
                       "#######\n" +
                       "#######\n', 196"
    )
    fun solveB(str: String, len: Int) {
        println(str)
        assertEquals(len,
                     solver.solveB(Model.from(str.reader().buffered())))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
