package com.barneyb.aoc2026.day04

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq

class PerilousPier : Solver<Any, Any>() {

    typealias Model = List<String>;

    override fun solveInternal(ctx: Context) = ctx
        .parse {
            it.lines()
                .filter { it.isNotBlank() }
                .map { it.trim() }
                .toList()
        }
        .solveA(::solveA)
        .solveB(::solveB)

    fun solveA(model: Model) = model.map(::instructionLen).sum()

    fun instructionLen(code: String): Int {
        lengths@ for (len in 1..code.length) {
            val positions = mutableMapOf<Int, Char>()
            code.forEachIndexed { i, c ->
                if (c == '?') return@forEachIndexed
                val inSlot = positions.computeIfAbsent(i % len, { c })
                if (inSlot != c) {
//                    println("at len $len, the '$c' at $i conflicts with a '$inSlot'")
                    continue@lengths
                }
            }
            return len
        }
        daFuq("no length worked for '$code'?!")
    }

    fun solveB(model: Model) = instructionLen(model.joinToString(""))
}

fun main() {
    PerilousPier().solveAocd()
}
