package com.barneyb.aoc2026.day02

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context

class FulminatingFarmland : Solver<Any, Any>() {

    private val distances = mapOf(
        'r' to mapOf('r' to 6,
                     'o' to 1,
                     'y' to 2,
                     'g' to 3,
                     'b' to 4,
                     'v' to 5),
        'o' to mapOf('r' to 5,
                     'o' to 6,
                     'y' to 1,
                     'g' to 2,
                     'b' to 3,
                     'v' to 4),
        'y' to mapOf('r' to 4,
                     'o' to 5,
                     'y' to 6,
                     'g' to 1,
                     'b' to 2,
                     'v' to 3),
        'g' to mapOf('r' to 3,
                     'o' to 4,
                     'y' to 5,
                     'g' to 6,
                     'b' to 1,
                     'v' to 2),
        'b' to mapOf('r' to 2,
                     'o' to 3,
                     'y' to 4,
                     'g' to 5,
                     'b' to 6,
                     'v' to 1),
        'v' to mapOf('r' to 1,
                     'o' to 2,
                     'y' to 3,
                     'g' to 4,
                     'b' to 5,
                     'v' to 6),
    )

    override fun solveInternal(ctx: Context) = ctx
        .parse { it.readText().trim() }
        .solveA(::solveA)
        .solveB(::solveB)

    fun solveA(program: String): Long {
        var curr = 'r'
        var dist = 0L
        for (c in program) {
            dist += distances[curr]!![c]!!
            curr = c
        }
        return dist
    }

    fun solveB(program: String): Long {
        val counts = mutableMapOf<Char, Long>()
        for (c in program) counts.merge(c, 1, Long::plus)
        var curr = 'r'
        var dist = 0L
        for (c in "rvbgyo") {
            var cnt = counts[c] ?: continue
            if (curr != c) {
                dist += distances[curr]!![c]!!
                cnt -= 1
                curr = c
            }
            dist += cnt * 6
        }
        return dist
    }
}

fun main() {
    FulminatingFarmland().solveAocd()
}
