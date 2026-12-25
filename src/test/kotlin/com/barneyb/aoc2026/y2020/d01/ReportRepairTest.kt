package com.barneyb.aoc2026.y2020.d01

import com.barneyb.aoc2026.AocdConfigured
import com.barneyb.aoc2026.Examples
import org.junit.jupiter.api.TestFactory

class ReportRepairTest {

    private val solver = ReportRepair()

    @TestFactory
    @AocdConfigured
    fun examples() = Examples.of(solver).asDynamicTests()
}
