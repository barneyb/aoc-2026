package com.barneyb.aoc2026.day09

import com.barneyb.aoc2026.FilteringIterable
import com.barneyb.aoc2026.MutableGraph
import com.barneyb.aoc2026.daFuq
import kotlin.math.max
import kotlin.math.min

data class Pos(
    val row: Int,
    val col: Int,
)

class Mainboard(
    private val board: MutableGraph<Int, PeacefulParlor.Dir>,
    val width: Int,
    val height: Int,
) {
    fun isDamaged(trace: Int) = board.outdegree(trace) > 2
    fun damagedTraces(): Iterable<Int> = FilteringIterable(board.nodes(), this::isDamaged)

    fun isKnown(trace: Int) = board.outdegree(trace) == 2
    fun knownTraces(): Iterable<Int> = FilteringIterable(board.nodes(), this::isKnown)

    fun neighbors(trace: Int) = board.adjacent(trace)

    fun position(trace: Int) = Pos(trace / width, trace % width)

    fun block(u: Int, v: Int) {
        board.removeEdge(u, v)
        board.removeEdge(v, u)
    }

    private var cache = mutableMapOf<Int, Pair<Int, Int>>()

    /** From damaged `at`, what damaged trace does `of` reach? */
    fun otherEnd(at: Int, of: Int): Int {
        var (prev, curr) = ((cache[of] ?: (at to of)))
        walk@ while (true) {
            for (n in neighbors(curr)) {
                if (n == prev) continue
                if (isDamaged(n)) {
                    cache[of] = prev to curr
                    return n
                }
                prev = curr
                curr = n
                continue@walk
            }
            daFuq("Found nowhere to go from ${position(curr)}")
        }
    }

    fun printCost(): Long {
        var cost = 0L
        for (u in board.nodes()) {
            if (board.outdegree(u) != 2) continue
            val base = basePrintTime(getTrace(getDirs(u)))
            if (base == 0L) continue
            val factor = positionFactor(u)
            cost += base * factor
        }
        return cost
    }

    fun toString(rows: IntRange, cols: IntRange): String {
        val sb = StringBuilder()
        for (r in rows) {
            for (c in cols) {
                val u = r * width + c
                if (u !in board) {
                    sb.append('#')
                } else if (board.outdegree(u) > 2) {
                    sb.append('.')
                } else {
                    sb.append(getTrace(getDirs(u)))
                }
            }
            sb.append('\n')
        }
        return sb.toString()
    }

    fun toString(u: Int, radius: Int): String {
        val p = position(u)
        return toString(max(0, p.row - radius)..min(height - 1, p.row + radius),
                        max(0, p.col - radius)..min(width - 1, p.col + radius))
    }

    override fun toString() = toString(0..<height, 0..<width)

    private fun getDirs(u: Int): Pair<PeacefulParlor.Dir, PeacefulParlor.Dir> {
        val adj = board.adjacent(u)
        if (adj.count() != 2) daFuq("Node $u isn't a trace: $adj")
        val (a, b) = adj
            .map { v -> board.weight(u, v) }
        return a to b
    }

    private fun positionFactor(u: Int): Long {
        val p = position(u)
        return 1L + p.row + 1000 * p.col
    }

    private fun getTrace(dirs: Pair<PeacefulParlor.Dir, PeacefulParlor.Dir>): Char {
        val (a, b) = dirs
        return when (a) {
            PeacefulParlor.Dir.ABOVE -> when (b) {
                PeacefulParlor.Dir.ABOVE -> daFuq("single ended $b trace?!")
                PeacefulParlor.Dir.BELOW -> '|'
                PeacefulParlor.Dir.LEFT  -> 'J'
                PeacefulParlor.Dir.RIGHT -> 'L'
            }
            PeacefulParlor.Dir.BELOW -> when (b) {
                PeacefulParlor.Dir.ABOVE -> '|'
                PeacefulParlor.Dir.BELOW -> daFuq("single ended $b trace?!")
                PeacefulParlor.Dir.LEFT  -> '7'
                PeacefulParlor.Dir.RIGHT -> 'F'
            }
            PeacefulParlor.Dir.LEFT  -> when (b) {
                PeacefulParlor.Dir.ABOVE -> 'J'
                PeacefulParlor.Dir.BELOW -> '7'
                PeacefulParlor.Dir.LEFT  -> daFuq("single ended $b trace?!")
                PeacefulParlor.Dir.RIGHT -> '-'
            }
            PeacefulParlor.Dir.RIGHT -> when (b) {
                PeacefulParlor.Dir.ABOVE -> 'L'
                PeacefulParlor.Dir.BELOW -> 'F'
                PeacefulParlor.Dir.LEFT  -> '-'
                PeacefulParlor.Dir.RIGHT -> daFuq("single ended $b trace?!")
            }
        }
    }

    private fun basePrintTime(t: Char): Long = when (t) {
        '|'  -> 2
        '-'  -> 3
        'F'  -> 5
        '7'  -> 7
        'L'  -> 11
        'J'  -> 13
        else -> 0
    }
}
