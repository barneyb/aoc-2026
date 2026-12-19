package com.barneyb.aoc2026.day09

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import kotlin.test.Test

class PeacefulParlorTest {

    private val solver = PeacefulParlor()

    @Test
    @AocdConfigured
    fun examples() {
        Examples.of(solver).asTest()
    }
}
