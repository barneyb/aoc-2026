package com.barneyb.aoc2026.day08

import com.barneyb.aoc2026.day08.WordPass.Model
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

//    fun solveB() {
//        assertEquals(4,
//                     solver.solveB("goat"))
//    }

//    @Test
//    @AocdConfigured
//    fun examples() {
//        Examples.of(solver).asTest()
//    }

}
