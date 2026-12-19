package com.barneyb.aoc2026.y2020.d01

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq

private const val YEAR = 2020L

class ReportRepair : Solver<Any, Any>() {

    override fun solveInternal(ctx: Context) = ctx
        .parse {
            it.lines()
                .map { it.toLong() }
                .toList()
                .toSet()
        }
        .solveA(::solveA)
        .solveB(::solveB)

    fun solveA(report: Set<Long>) = solve(report, YEAR) ?: daFuq("Unsolvable?!")

    fun solveB(report: Set<Long>): Long {
        report.forEach { a ->
            val left = YEAR - a
            solve(report, left).also { if (it != null) return it * a }
        }
        daFuq("Unsolvable?!")
    }

    private fun solve(
        report: Set<Long>,
        left: Long,
    ): Long? {
        report.forEach { a ->
            if ((left - a) in report) {
                return a * (left - a)
            }
        }
        return null
    }
}

fun main() {
    ReportRepair().solveAocd()
}
