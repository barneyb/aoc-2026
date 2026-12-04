package com.barneyb.aoc2026.day04

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.Test
import kotlin.test.assertEquals

class PerilousPierTest {

    private val solver = PerilousPier()

    @ParameterizedTest
    @CsvSource("abcabcabca, 3",
               "o??v???y, 5",
               "r?vb??og, 8",
               "??????????, 1",
               "???r??????, 1")
    fun instructions(code: String, len: Int) {
        assertEquals(len,
                     solver.instructionLen(code))
    }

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
