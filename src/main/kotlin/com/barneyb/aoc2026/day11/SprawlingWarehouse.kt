package com.barneyb.aoc2026.day11

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader
import java.util.function.Predicate

class SprawlingWarehouse : Solver<Any, Any>() {

    sealed interface Cond : Predicate<Long> {
        val lastBefore: Long
        val firstAfter: Long
        override fun negate(): Cond
    }

    data class Gt(val n: Long) : Cond {
        override val lastBefore: Long = n
        override val firstAfter: Long = n + 1
        override fun test(acc: Long) = acc > n
        override fun negate() = Lt(firstAfter)
    }

    data class Lt(val n: Long) : Cond {
        override val lastBefore: Long = n - 1
        override val firstAfter: Long = n
        override fun test(acc: Long) = acc < n
        override fun negate() = Gt(lastBefore)
    }

    data class Op(
        val op: (Long) -> Long,
        val unop: (Long) -> Long,
        val cond: Cond?,
    ) {
        fun apply(acc: Long) = if (cond == null || cond.test(acc))
            op(acc) else acc

        fun unapply(acc: Long): List<Long> {
            val prev = unop(acc)
            if (cond == null) return listOf(prev)
            val result = ArrayList<Long>(2)
            if (cond.test(prev)) result += prev
            if (!cond.test(acc)) result += acc
            return result
        }

        fun unapply(acc: LongRange): List<LongRange> {
            val pf = unop(acc.first)
            val pl = unop(acc.last)
            val prev = if (pf < pl) pf..pl else pl..pf
            if (cond == null) return listOf(prev)

            val result = ArrayList<LongRange>(2)
            fun addPartialRange(prev: LongRange, cond: Cond) {
                when (cond) {
                    is Gt -> {
                        if (cond.test(prev.first)) {
                            // whole range is good
                            result += prev
                        } else if (cond.test(prev.last)) {
                            // part of the range is good
                            result += cond.firstAfter..prev.last
                        } // else whole range is bad
                    }
                    is Lt -> {
                        if (cond.test(prev.last)) {
                            // whole range is good
                            result += prev
                        } else if (cond.test(prev.first)) {
                            // part of the range is good
                            result += prev.first..cond.lastBefore
                        } // else whole range is bad
                    }
                }
            }
            addPartialRange(prev, cond)
            addPartialRange(acc, cond.negate())
            return result
        }
    }

    typealias Model = List<Op>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
        .solveB(::solveB_ranges)

    fun parse(reader: BufferedReader) = reader.lineSequence()
        .filter { it.isNotBlank() }
        .map { it.split(" ") }
        .map {
            val cond = if (it.size > 5) {
                val n = it[8].toLong()
                when (val op = it[7]) {
                    "<"  -> Lt(n)
                    ">"  -> Gt(n)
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

    fun solveB_ranges(model: Model): Long =
        model.asReversed().foldIndexed(listOf(2026L..2026)) { i, ranges, op ->
            val nextGen = coalesceRanges(ranges.flatMap { op.unapply(it) })
//            val count = nextGen.sumOf(::size)
//            if (count < 100) {
//                val r = nextGen.flatten()
//                println("${model.size - i}: $count in ${nextGen.size} : ${r.sorted()}")
//            } else {
//                println("${model.size - i}: $count in ${nextGen.size}")
//            }
            nextGen
        }.sumOf(::size)

    // Iterator.count() returns Int, which overflows
    private fun size(r: LongRange) = r.last - r.first + 1

    private fun coalesceRanges(ranges: Iterable<LongRange>): List<LongRange> {
        val sorted = ranges.sortedBy { it.first }
        val result = mutableListOf<LongRange>()
        var curr = sorted.first()
        for (next in sorted.subList(1, sorted.size)) {
            if (next.first <= curr.last + 1) {
                // overlap
                if (next.last > curr.last) {
                    curr = curr.first..next.last
                    continue
                }
            } else {
                // beyond the end
                result += curr
                curr = next
                continue
            }
            daFuq("Couldn't handle $curr and $next?!")
        }
        result += curr
        return result
    }

    fun solveB_ids(model: Model): Long =
        model.asReversed().foldIndexed(setOf(2026L)) { i, vals, op ->
            val r = vals.flatMap { op.unapply(it) }.toSet()
            println("${model.size - i}: ${r.sorted()}")
            if (r.size > 200) daFuq("Too many values: ${r.size}")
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
