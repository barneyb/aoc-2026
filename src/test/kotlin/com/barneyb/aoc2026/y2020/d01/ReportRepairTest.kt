package com.barneyb.aoc2026.y2020.d01

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import kotlin.test.Test

class ReportRepairTest {

    private val solver = ReportRepair()

    @Test
    @AocdConfigured
    fun examples() {
        Examples.of(solver).asTest()
    }
}
