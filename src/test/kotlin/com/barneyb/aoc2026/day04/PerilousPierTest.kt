package com.barneyb.aoc2026.day04

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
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
}
