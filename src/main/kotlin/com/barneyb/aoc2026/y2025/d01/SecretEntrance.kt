package com.barneyb.aoc2026.y2025.d01

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import kotlin.math.abs

class SecretEntrance : Solver<Any, Any>() {

    typealias Model = List<Int>;

    override fun solveInternal(ctx: Context) = ctx
        .parse {
            it.lines()
                .map {
                    val n = it.substring(1).toInt()
                    if (it[0] == 'R') n
                    else -n
                }
                .filter { it != 0 }
                .toList()
        }
        .solveA(::solveA)
        .solveB(::solveB)

    fun solveA(model: Model) = model.fold(50 to 0) { (curr, count), spin ->
        val ptr = (curr + spin + 100) % 100
        ptr to (count + if (ptr == 0) 1 else 0)
    }.second

    fun solveB(model: Model) = model.fold(50 to 0) { (prev, prevZeros), spin ->
        val fullSpins = abs(spin) / 100
        val partialSpin = spin % 100
        val next = (prev + partialSpin + 100) % 100
        var nextZeroes = prevZeros + fullSpins
        if (partialSpin != 0) {
            if (next == 0) nextZeroes += 1 // landed on zero
            if (prev != 0) {
                if (partialSpin + prev !in 0..100) nextZeroes += 1 // past zero
            }
        }
        next to nextZeroes
    }.second
}

fun main() {
    SecretEntrance().solveAocd()
}
