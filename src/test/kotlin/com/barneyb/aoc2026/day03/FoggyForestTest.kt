package com.barneyb.aoc2026.day03

import com.barneyb.aoc2026.day03.FoggyForest.Model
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

//    fun solveB() {
//        assertEquals(4,
//                     solver.solveB("goat"))
//    }

}
