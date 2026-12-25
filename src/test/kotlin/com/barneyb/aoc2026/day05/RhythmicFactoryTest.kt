package com.barneyb.aoc2026.day05

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import com.barneyb.aoc2026.day05.RhythmicFactory.Bksp
import com.barneyb.aoc2026.day05.RhythmicFactory.Div
import com.barneyb.aoc2026.day05.RhythmicFactory.Mult
import com.barneyb.aoc2026.day05.RhythmicFactory.Num
import com.barneyb.aoc2026.day05.RhythmicFactory.Oct
import com.barneyb.aoc2026.day05.RhythmicFactory.Swap
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals

class RhythmicFactoryTest {

    private val solver = RhythmicFactory()

    private val input = "[9] [*9] [/2] [1->9] [oct] [bksp]"
    private val model = listOf(Num(9), Mult(9), Div(2), Swap(1, 9), Oct, Bksp)

    @Test
    fun num() {
        val btn = Num(3)
        assertEquals(3, btn.press(0))
        assertEquals(33, btn.press(3))
    }

    @Test
    fun mult() {
        val btn = Mult(11)
        assertEquals(0, btn.press(0))
        assertEquals(1353, btn.press(123))
    }

    @Test
    fun div() {
        val btn = Div(7)
        assertEquals(16, btn.press(118))
        assertEquals(2, btn.press(16))
    }

    @Test
    fun swap() {
        assertEquals(808, Swap(1, 8).press(101))
        assertEquals(8, Swap(0, 8).press(0))
    }

    @Test
    fun oct() {
        assertEquals(173, Oct.press(123))
        assertEquals(255, Oct.press(173))
    }

    @Test
    fun bksp() {
        assertEquals(2, Bksp.press(26))
        assertEquals(0, Bksp.press(2))
        assertEquals(0, Bksp.press(0))
    }

    @Test
    fun parse() {
        assertEquals(model,
                     solver.parse(input))
    }

    @Test
    fun solveA() {
        assertEquals(4268,
                     solver.solveA(model))
    }

    @Test
    fun solveB() {
        assertEquals(35332647,
                     solver.solveB(model))
    }

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
