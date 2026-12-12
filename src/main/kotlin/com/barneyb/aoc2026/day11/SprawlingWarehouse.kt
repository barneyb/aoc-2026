package com.barneyb.aoc2026.day11

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq

class SprawlingWarehouse : Solver<Any, Any>() {

    typealias Model = String

    override fun solveInternal(ctx: Context) = ctx
//        .parse { it.lines().toList() }
        .solveA(::solveA)
//        .solveB(::solveB)

    fun solveA(model: Model): Long {
        var acc = 2026L
        model.lines()
            .filter { it.isNotBlank() }
            .map { it.split(" ") }
            .forEach {
                if (it.size > 5) {
                    // conditional
                    val n = it[8].toLong()
                    when (val op = it[7]) {
                        "<"  -> if (acc > n) return@forEach
                        ">"  -> if (acc < n) return@forEach
                        else -> daFuq("Unknown '$op' condition")
                    }
                }
                when (val op = it[3]) {
                    "+"  -> acc += it[4].toLong()
                    "-"  -> acc = it[2].toLong() - acc
                    else -> daFuq("Unknown '$op' condition")
                }
            }
        return acc
    }

//    fun solveB(model: Model) = model.length

}

fun main() {
    SprawlingWarehouse().solveAocd()
}
