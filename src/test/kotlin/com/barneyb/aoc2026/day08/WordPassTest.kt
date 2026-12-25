package com.barneyb.aoc2026.day08

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.day08.WordPass.Model
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.Test
import kotlin.test.assertEquals

class WordPassTest {

    private val solver = WordPass()

    var input = """Seed: abcde
Password start: 60
Password length: 8
"""
    var model = Model("abcde", 60, 8)

    @Test
    fun parse() {
        assertEquals(model,
                     solver.parse(input.reader().buffered()))
    }

    @Test
    fun solveA() {
        assertEquals("dceacbed",
                     solver.solveA(model))
    }

    @Test
    fun solveB() {
        assertEquals("edebcaac",
                     solver.solveB(model))
    }

    @ParameterizedTest
    @CsvSource(
        "1, a",
        "3, c",
        "5, e",
        "5, e",
        "7, c",
        "18, c",
        "64, c",
        "100000000000061, d",
    )
    fun ithChar(i: Long, expected: Char) {
        assertEquals(expected,
                     solver.ithChar("abcde", i))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
