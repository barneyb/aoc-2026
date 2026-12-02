package com.barneyb.aoc2026.day02

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq

private const val r = 0
private const val o = 1
private const val y = 2
private const val g = 3
private const val b = 4
private const val v = 5

class FulminatingFarmland : Solver<Any, Any>() {

    private val distances = arrayOf(
        arrayOf(6, 1, 2, 3, 4, 5),
        arrayOf(5, 6, 1, 2, 3, 4),
        arrayOf(4, 5, 6, 1, 2, 3),
        arrayOf(3, 4, 5, 6, 1, 2),
        arrayOf(2, 3, 4, 5, 6, 1),
        arrayOf(1, 2, 3, 4, 5, 6),
    )

    typealias Model = List<Int>;

    override fun solveInternal(ctx: Context) = ctx
        .parse { parse(it.readText()) }
        .solveA(::solveA)
        .solveB(::solveB)

    fun parse(input: String): List<Int> = input.trim()
        .map {
            when (it) {
                'r'  -> r
                'o'  -> o
                'y'  -> y
                'g'  -> g
                'b'  -> b
                'v'  -> v
                else -> daFuq("unknown '$it'")
            }
        }

    fun solveA(program: Model): Long {
        var curr = r
        var dist = 0L
        for (c in program) {
            dist += distances[curr][c]
            curr = c
        }
        return dist
    }

    fun solveB(program: Model): Long {
        val counts = mutableMapOf<Int, Long>()
        for (c in program) counts.merge(c, 1, Long::plus)
        var curr = r
        var dist = 0L
        for (c in arrayOf(r, v, b, g, y, o)) {
            var cnt = counts[c] ?: continue
            if (curr != c) {
                dist += distances[curr][c]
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
