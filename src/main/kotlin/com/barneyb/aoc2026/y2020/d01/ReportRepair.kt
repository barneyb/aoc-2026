package com.barneyb.aoc2026.y2020.d01

import com.barneyb.aoc2026.DaFuq
import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context

class ReportRepair : Solver<Any, Any>() {

    override fun solveInternal(ctx: Context) = ctx
        .parse {
            it.lines()
                .map { it.toLong() }
                .toList()
                .toSet()
        }
        .solveA(::solveA)

    fun solveA(report: Set<Long>): Long {
        report.forEach { a ->
            if ((2020 - a) in report) {
                return a * (2020 - a)
            }
        }
        throw DaFuq()
    }
}

fun main() {
    ReportRepair().solveAocd()
}
