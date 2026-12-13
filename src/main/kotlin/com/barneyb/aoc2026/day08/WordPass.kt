package com.barneyb.aoc2026.day08

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import java.io.BufferedReader
import kotlin.math.sqrt

private const val PART_B = 100_000_000_000_000

class WordPass : Solver<Any, Any>() {

    data class Model(
        val seed: String,
        val start: Long,
        val length: Int,
    ) {
        val end = start + length
    }

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
        .solveB(::solveB)

    fun parse(reader: BufferedReader): Model {
        val seq = reader.lineSequence()
            .map { it.split(": ")[1] }
            .iterator()
        return Model(seq.next(),
                     seq.next().toLong(),
                     seq.next().toInt())
    }

    fun solveA(model: Model): String {
        // retained for posterity only
        val sb = StringBuilder(model.seed)
        var step = 0
        while (sb.length < model.end) {
            step += 1
            val s = step - 1
            val e = step * 2 - 2
            for (i in e downTo s)
                sb.append(sb[i])
        }
        return sb.substring(Math.toIntExact(model.start) - 1,
                            Math.toIntExact(model.end - 1))
    }

    fun solveB(model: Model) = solveInternal(model.copy(start = model.start + PART_B))

    fun solveInternal(model: Model): String {
        val sb = StringBuilder(model.length)
        // This is a little silly, but the sequence coalesces so quickly that
        // doing it individual characters (to avoid having to deal with split
        // ranges) is fine.
        for (i in model.start..<model.end) sb.append(ithChar(model.seed, i))
        return sb.toString()
    }

    fun ithChar(seed: String, i: Long): Char {
        if (i <= seed.length) {
            val c = seed[i.toInt() - 1]
//            println("\nchar at $i is '$c'")
            return c
        }
//        println("\nchar at $i?")
        val genChar = i - seed.length
//        println("  $genChar generated char")
        val inGen = generationOf(genChar)
        val genStart = tri(inGen - 1)
        val genEnd = inGen * 2
//        println("  generation $inGen -> $inGen..<$genEnd")
        val ofGen = genChar - genStart
        val source = genEnd - ofGen
//        println("  char $ofGen of generation -> $genEnd - $ofGen = $source")
        return ithChar(seed, source)
    }

    private fun generationOf(i: Long): Long {
        // it might be this one or the next
        var g = sqrt(i.toDouble() * 2).toLong()
        while (tri(g) < i) g++
        return g
    }

    private fun tri(n: Long) = n * (n + 1) shr 1
}

fun main() {
    WordPass().solveAocd()
}
