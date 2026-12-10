package com.barneyb.aoc2026.day08

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import java.io.BufferedReader

class WordPass : Solver<Any, Any>() {

    data class Model(
        val seed: String,
        val start: Int,
        val length: Int,
    ) {
        val end = start + length
    }

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
//        .solveB(::solveB)

    fun parse(reader: BufferedReader): Model {
        val seq = reader.lineSequence()
            .map { it.split(": ")[1] }
            .iterator()
        return Model(seq.next(),
                     seq.next().toInt(),
                     seq.next().toInt())
    }

    fun solveA(model: Model): String {
        val sb = StringBuilder(model.seed)
        var step = 0
        while (sb.length < model.end) {
            step += 1
            val s = step - 1
            val e = step * 2 - 2
            for (i in e downTo s)
                sb.append(sb[i])
        }
        return sb.substring(model.start - 1, model.end - 1)
    }

//    fun solveB(model: Model) = model.length

}

fun main() {
    WordPass().solveAocd()
}
