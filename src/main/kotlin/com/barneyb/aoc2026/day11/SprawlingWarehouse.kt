package com.barneyb.aoc2026.day11

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader
import java.util.function.Predicate

class SprawlingWarehouse : Solver<Any, Any>() {

    data class Op(
        val op: (Long) -> Long,
        val unop: (Long) -> Long,
        val cond: Predicate<Long>?,
    ) {
        fun apply(acc: Long) = if (cond == null || cond.test(acc))
            op(acc) else acc

        fun unapply(acc: Long): Set<Long> {
            if (cond == null) return setOf(unop(acc))
            val result = mutableSetOf<Long>()
            val prev = unop(acc)
            if (cond.test(prev)) result += prev
            if (!cond.test(acc)) result += acc
            return result
        }
    }

    typealias Model = List<Op>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
//        .solveB(::solveB)

    fun parse(reader: BufferedReader) = reader.lineSequence()
        .filter { it.isNotBlank() }
        .map { it.split(" ") }
        .map {
            val cond: Predicate<Long>? = if (it.size > 5) {
                val n = it[8].toLong()
                when (val op = it[7]) {
                    "<"  -> { acc -> acc < n }
                    ">"  -> { acc -> acc > n }
                    else -> daFuq("Unknown '$op' condition")
                }
            } else null
            when (val op = it[3]) {
                "+"  -> {
                    val n = it[4].toLong()
                    Op(n::plus, { it - n }, cond)
                }
                "-"  -> {
                    val n = it[2].toLong()
                    // looks like a bug, but subtraction is tricky!
                    Op(n::minus, n::minus, cond)
                }
                else -> daFuq("Unknown '$op' operator")
            }
        }
        .toList()

    fun solveA(model: Model) = locIdOfItemId(model, 2026)

    fun locIdOfItemId(model: Model, item: Long): Long =
        model.fold(item) { acc, op -> op.apply(acc) }

    fun solveB(model: Model): Long =
        model.asReversed().foldIndexed(setOf(2026L)) { i, vals, op ->
            val r = vals.flatMap { op.unapply(it) }.toSet()
            println("${model.size - i}: ${r.sorted()}")
            if (i > 15) return -1L
            r
        }.size.toLong()

    fun solveExampleBWithScan(model: Model): Long {
        val traces = mutableListOf<List<Long>>()
        for (n in 410L..510) {
            val trace = model.scan(n) { acc, op -> op.apply(acc) }
            if (trace.last() == 2026L)
                traces += trace
        }
        val gens = traces.first().map { mutableSetOf(it) }
        traces.forEach { trace ->
            trace.forEachIndexed { i, it -> gens[i] += it }
        }
        gens.forEach { println("${it.size}: $it") }
        return gens.first().size.toLong()
    }
}

fun main() {
    SprawlingWarehouse().solveAocd()
}
